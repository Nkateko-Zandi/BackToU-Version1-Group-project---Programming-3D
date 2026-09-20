using System.IdentityModel.Tokens.Jwt;
using System.Security.Claims;
using System.Text;
using FirebaseAdmin.Auth;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using Microsoft.IdentityModel.Tokens;
using BackToU.Api.Data;
using BackToU.Api.Models;

namespace BackToU.Api.Controllers
{
    [ApiController]
    [Route("api/[controller]")]
    public class AuthController : ControllerBase
    {
        private readonly AppDbContext _db;
        private readonly IConfiguration _config;
        private readonly ILogger<AuthController> _logger;

        public AuthController(AppDbContext db, IConfiguration config, ILogger<AuthController> logger)
        {
            _db = db;
            _config = config;
            _logger = logger;
        }

        public sealed record LoginRequest(string IdToken, string? FullName, string? Email);

        [HttpPost("login")]
        public async Task<IActionResult> Login([FromBody] LoginRequest request)
        {
            if (string.IsNullOrWhiteSpace(request.IdToken))
                return BadRequest(new { message = "idToken required." });

            FirebaseToken decodedToken;
            try
            {
                decodedToken = await FirebaseAuth.DefaultInstance.VerifyIdTokenAsync(request.IdToken);
            }
            catch (FirebaseAuthException ex)
            {
                _logger.LogWarning(ex, "Firebase ID token verification failed");
                return Unauthorized(new { message = "Invalid or expired sign-in token." });
            }

            var uid = decodedToken.Uid;
            var email = decodedToken.Claims.TryGetValue("email", out var emailClaim)
                ? emailClaim?.ToString() ?? request.Email ?? "user@example.com"
                : request.Email ?? "user@example.com";
            var fullName = decodedToken.Claims.TryGetValue("name", out var nameClaim)
                ? nameClaim?.ToString() ?? request.FullName ?? email
                : request.FullName ?? email;
            var pictureUrl = decodedToken.Claims.TryGetValue("picture", out var pictureClaim)
                ? pictureClaim?.ToString()
                : null;

            _logger.LogInformation("POST /api/auth/login uid={Uid} email={Email}", uid, email);

            var user = await _db.Users
                .Include(u => u.Campus)
                .FirstOrDefaultAsync(u => u.FirebaseUid == uid);

            bool isNewUser = user is null;

            if (user is null)
            {
                var defaultCampusId = await _db.Campuses.Select(c => (int?)c.Id).FirstOrDefaultAsync();

                user = new User
                {
                    FirebaseUid = uid,
                    FullName = fullName,
                    Email = email,
                    ProfileImageUrl = pictureUrl,
                    CampusId = defaultCampusId
                };
                _db.Users.Add(user);
            }
            else
            {
                user.FullName = fullName;
                user.Email = email;
                user.ProfileImageUrl = pictureUrl ?? user.ProfileImageUrl;
                user.UpdatedAt = DateTime.UtcNow;
            }

            await _db.SaveChangesAsync();

            if (user.Campus is null && user.CampusId is not null)
                await _db.Entry(user).Reference(u => u.Campus).LoadAsync();

            var sessionToken = IssueSessionToken(user);

            return Ok(new
            {
                sessionToken,
                user = new
                {
                    id = user.Id,
                    firebaseUid = user.FirebaseUid,
                    fullName = user.FullName,
                    email = user.Email,
                    biometricEnabled = user.BiometricEnabled,
                    campusId = user.CampusId,
                    campusName = user.Campus?.Name,
                    profileImageUrl = user.ProfileImageUrl,
                    phoneNumber = user.PhoneNumber,
                    createdAt = user.CreatedAt.ToString("o"),
                    updatedAt = user.UpdatedAt.ToString("o")
                },
                isNewUser
            });
        }

        private string IssueSessionToken(User user)
        {
            var key = _config["Jwt:Key"]
                ?? throw new InvalidOperationException("Jwt:Key is not configured.");
            var issuer = _config["Jwt:Issuer"] ?? "BackToU.Api";
            var audience = _config["Jwt:Audience"] ?? "BackToU.Client";
            var expiryMinutes = int.TryParse(_config["Jwt:ExpiryMinutes"], out var m) ? m : 43200;

            var signingKey = new SymmetricSecurityKey(Encoding.UTF8.GetBytes(key));
            var credentials = new SigningCredentials(signingKey, SecurityAlgorithms.HmacSha256);

            var claims = new[]
            {
                new Claim(JwtRegisteredClaimNames.Sub, user.Id.ToString()),
                new Claim("firebase_uid", user.FirebaseUid),
                new Claim(JwtRegisteredClaimNames.Email, user.Email),
                new Claim(JwtRegisteredClaimNames.Jti, Guid.NewGuid().ToString())
            };

            var token = new JwtSecurityToken(
                issuer: issuer,
                audience: audience,
                claims: claims,
                expires: DateTime.UtcNow.AddMinutes(expiryMinutes),
                signingCredentials: credentials);

            return new JwtSecurityTokenHandler().WriteToken(token);
        }
    }
}