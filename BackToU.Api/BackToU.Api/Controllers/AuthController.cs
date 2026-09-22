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
        //Method adopted from Google (2026)
        private readonly AppDbContext _db;
        private readonly IConfiguration _config;
        private readonly ILogger<AuthController> _logger;

        public AuthController(AppDbContext db, IConfiguration config, ILogger<AuthController> logger)
        {
            _db = db;
            _config = config;
            _logger = logger;
        }
        //Method adopted from Google (2026)
        public sealed record LoginRequest(string IdToken, string? FullName, string? Email);
        public sealed record RegisterRequest(string FullName, string Email, string Password);
        public sealed record PasswordLoginRequest(string Email, string Password);

        //Method adopted from Google (2026)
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

            var user = await _db.Users.Include(u => u.Campus).FirstOrDefaultAsync(u => u.FirebaseUid == uid);
            bool isNewUser = user is null;

            if (user is null)
            {
                // A password account may already exist for this email - link the
                // Google identity to it instead of creating a duplicate row.
                user = await _db.Users.Include(u => u.Campus)
                    .FirstOrDefaultAsync(u => u.Email.ToLower() == email.ToLower());

                if (user is not null)
                {
                    user.FirebaseUid = uid;
                    isNewUser = false;
                }
                else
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

            return Ok(BuildLoginResponse(user, isNewUser));
        }
        //Microsoft (2026)
        [HttpPost("register")]
        public async Task<IActionResult> Register([FromBody] RegisterRequest request)
        {
            if (string.IsNullOrWhiteSpace(request.FullName) ||
                string.IsNullOrWhiteSpace(request.Email) ||
                string.IsNullOrWhiteSpace(request.Password))
                return BadRequest(new { message = "fullName, email and password are all required." });

            if (request.Password.Length < 8)
                return BadRequest(new { message = "Password must be at least 8 characters." });

            var emailLower = request.Email.Trim().ToLower();
            var exists = await _db.Users.AnyAsync(u => u.Email.ToLower() == emailLower);
            if (exists)
                return Conflict(new { message = "An account with this email already exists." });

            var defaultCampusId = await _db.Campuses.Select(c => (int?)c.Id).FirstOrDefaultAsync();

            var user = new User
            {
                FullName = request.FullName.Trim(),
                Email = request.Email.Trim(),
                PasswordHash = BCrypt.Net.BCrypt.HashPassword(request.Password),
                CampusId = defaultCampusId
            };
            _db.Users.Add(user);
            await _db.SaveChangesAsync();

            if (user.CampusId is not null)
                await _db.Entry(user).Reference(u => u.Campus).LoadAsync();

            _logger.LogInformation("POST /api/auth/register email={Email}", user.Email);
            return Ok(BuildLoginResponse(user, isNewUser: true));
        }

        //Microsoft (2026)
        [HttpPost("login-password")]
        public async Task<IActionResult> LoginWithPassword([FromBody] PasswordLoginRequest request)
        {
            if (string.IsNullOrWhiteSpace(request.Email) || string.IsNullOrWhiteSpace(request.Password))
                return BadRequest(new { message = "email and password are required." });

            var emailLower = request.Email.Trim().ToLower();
            var user = await _db.Users.Include(u => u.Campus)
                .FirstOrDefaultAsync(u => u.Email.ToLower() == emailLower);

            if (user is null || user.PasswordHash is null ||
                !BCrypt.Net.BCrypt.Verify(request.Password, user.PasswordHash))
            {
                _logger.LogWarning("POST /api/auth/login-password failed for email={Email}", request.Email);
                return Unauthorized(new { message = "Incorrect email or password." });
            }

            _logger.LogInformation("POST /api/auth/login-password email={Email}", user.Email);
            return Ok(BuildLoginResponse(user, isNewUser: false));
        }
        //Microsoft (2026)
        private object BuildLoginResponse(User user, bool isNewUser) => new
        {
            sessionToken = IssueSessionToken(user),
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
        };
        //Microsoft (2026)
        private string IssueSessionToken(User user)
        {
            var key = _config["Jwt:Key"] ?? throw new InvalidOperationException("Jwt:Key is not configured.");
            var issuer = _config["Jwt:Issuer"] ?? "BackToU.Api";
            var audience = _config["Jwt:Audience"] ?? "BackToU.Client";
            var expiryMinutes = int.TryParse(_config["Jwt:ExpiryMinutes"], out var m) ? m : 43200;

            var signingKey = new SymmetricSecurityKey(Encoding.UTF8.GetBytes(key));
            var credentials = new SigningCredentials(signingKey, SecurityAlgorithms.HmacSha256);

            var claims = new[]
            {
                new Claim(JwtRegisteredClaimNames.Sub, user.Id.ToString()),
                new Claim(JwtRegisteredClaimNames.Email, user.Email),
                new Claim(JwtRegisteredClaimNames.Jti, Guid.NewGuid().ToString())
            };

            var token = new JwtSecurityToken(
                issuer: issuer, audience: audience, claims: claims,
                expires: DateTime.UtcNow.AddMinutes(expiryMinutes),
                signingCredentials: credentials);

            return new JwtSecurityTokenHandler().WriteToken(token);
        }
    }
}
//references
//Google., 2026. Verify ID Tokens using the Firebase Admin SDK. Available at: https://firebase.google.com/docs/auth/admin/verify-id-tokens (Accessed: 20 September 2026).
//Microsoft., 2026. JWT bearer authentication in ASP.NET Core. Available at: https://learn.microsoft.com/en-us/aspnet/core/security/authentication/jwt-authn (Accessed: 20 September 2026).