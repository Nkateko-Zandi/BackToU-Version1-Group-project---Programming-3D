using System.IdentityModel.Tokens.Jwt;
using System.Security.Claims;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using BackToU.Api.Data;
using BackToU.Api.Models;

namespace BackToU.Api.Controllers
{
    [ApiController]
    [Route("api/[controller]")]
    [Authorize]
    public class UsersController : ControllerBase
    {
        //Microsoft (2026)
        private readonly AppDbContext _db;
        private readonly ILogger<UsersController> _logger;

        public UsersController(AppDbContext db, ILogger<UsersController> logger)
        {
            _db = db;
            _logger = logger;
        }
        //Microsoft (2026)
        public sealed record UpdateProfileRequest(string FullName, string? PhoneNumber, int? CampusId);
        public sealed record UpdateSettingsRequest(
            bool NotificationsEnabled, bool LostItemAlerts, bool MatchAlerts,
            string PreferredLanguage, string Theme);

        private int CurrentUserId =>
            int.Parse(User.FindFirstValue(JwtRegisteredClaimNames.Sub)
                ?? throw new UnauthorizedAccessException("Token has no sub claim."));

        //Method adopted from Google (2026)
        [HttpGet("me")]
        public async Task<IActionResult> GetMe()
        {
            var user = await _db.Users.Include(u => u.Campus).FirstOrDefaultAsync(u => u.Id == CurrentUserId);
            if (user is null) return NotFound();
            return Ok(ToUserDto(user));
        }

        [HttpPut("me")]
        public async Task<IActionResult> UpdateMe([FromBody] UpdateProfileRequest request)
        {
            var user = await _db.Users.Include(u => u.Campus).FirstOrDefaultAsync(u => u.Id == CurrentUserId);
            if (user is null) return NotFound();

            user.FullName = request.FullName.Trim();
            user.PhoneNumber = request.PhoneNumber;
            user.CampusId = request.CampusId;
            user.UpdatedAt = DateTime.UtcNow;
            await _db.SaveChangesAsync();

            if (user.Campus is null && user.CampusId is not null)
                await _db.Entry(user).Reference(u => u.Campus).LoadAsync();

            return Ok(ToUserDto(user));
        }
        //Method adopted from Google (2026)
        [HttpGet("settings")]
        public async Task<IActionResult> GetSettings()
        {
            var userExists = await _db.Users.AnyAsync(u => u.Id == CurrentUserId);
            if (!userExists) return Unauthorized(new { message = "Session no longer valid. Please sign in again." });

            var settings = await _db.UserSettings.FirstOrDefaultAsync(s => s.UserId == CurrentUserId);
            if (settings is null)
            {
                settings = new UserSettings { UserId = CurrentUserId };
                _db.UserSettings.Add(settings);
                await _db.SaveChangesAsync();
            }

            var biometricEnabled = await _db.Users.Where(u => u.Id == CurrentUserId)
                .Select(u => u.BiometricEnabled).FirstOrDefaultAsync();

            return Ok(ToSettingsDto(settings, biometricEnabled));
        }
        //Method adopted from Google (2026)
        [HttpPut("settings")]
        public async Task<IActionResult> UpdateSettings([FromBody] UpdateSettingsRequest request)
        {
            var userExists = await _db.Users.AnyAsync(u => u.Id == CurrentUserId);
            if (!userExists) return Unauthorized(new { message = "Session no longer valid. Please sign in again." });

            var settings = await _db.UserSettings.FirstOrDefaultAsync(s => s.UserId == CurrentUserId);
            if (settings is null)
            {
                settings = new UserSettings { UserId = CurrentUserId };
                _db.UserSettings.Add(settings);
            }

            settings.NotificationsEnabled = request.NotificationsEnabled;
            settings.LostItemAlerts = request.LostItemAlerts;
            settings.MatchAlerts = request.MatchAlerts;
            settings.PreferredLanguage = request.PreferredLanguage;
            settings.Theme = request.Theme;
            await _db.SaveChangesAsync();

            var biometricEnabled = await _db.Users.Where(u => u.Id == CurrentUserId)
                .Select(u => u.BiometricEnabled).FirstOrDefaultAsync();

            _logger.LogInformation("PUT /api/users/settings userId={UserId}", CurrentUserId);
            return Ok(ToSettingsDto(settings, biometricEnabled));
        }

        //Microsoft (2026)
        private static object ToUserDto(User user) => new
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
        };
        //Microsoft (2026)
        private static object ToSettingsDto(UserSettings settings, bool biometricEnabled) => new
        {
            biometricEnabled,
            notificationsEnabled = settings.NotificationsEnabled,
            lostItemAlerts = settings.LostItemAlerts,
            matchAlerts = settings.MatchAlerts,
            preferredLanguage = settings.PreferredLanguage,
            theme = settings.Theme
        };
    }
}

//references
//Google., 2026. Verify ID Tokens using the Firebase Admin SDK. Available at: https://firebase.google.com/docs/auth/admin/verify-id-tokens (Accessed: 20 September 2026).
//Microsoft., 2026. JWT bearer authentication in ASP.NET Core. Available at: https://learn.microsoft.com/en-us/aspnet/core/security/authentication/jwt-authn (Accessed: 20 September 2026).