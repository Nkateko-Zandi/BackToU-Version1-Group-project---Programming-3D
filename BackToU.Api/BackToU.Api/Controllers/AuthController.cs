using Microsoft.AspNetCore.Mvc;

namespace BackToU.Api.Controllers
{
    [ApiController]
    [Route("api/[controller]")]
    public class AuthController : ControllerBase
    {
        private readonly ILogger<AuthController> _logger;
        public AuthController(ILogger<AuthController> logger) => _logger = logger;

        public sealed record LoginRequest(string IdToken, string? FullName, string? Email);

        [HttpPost("login")]
        public IActionResult Login([FromBody] LoginRequest request)
        {
            _logger.LogInformation("POST /api/auth/login email={Email}", request.Email);

            if (string.IsNullOrWhiteSpace(request.IdToken))
                return BadRequest(new { message = "idToken required." });

            // Prototype stub: no Firebase Admin verification yet (Member 1).
            // Return a stable user so the Android flow can complete end-to-end.
            var user = new
            {
                id = 1,
                firebaseUid = "stub-" + (request.Email ?? "unknown"),
                fullName = string.IsNullOrWhiteSpace(request.FullName) ? (request.Email ?? "BackToU User") : request.FullName,
                email = request.Email ?? "user@example.com",
                biometricEnabled = false,
                campusId = (int?)1,
                campusName = "Pretoria Campus",
                profileImageUrl = (string?)null,
                phoneNumber = (string?)null,
                createdAt = DateTime.UtcNow.ToString("o"),
                updatedAt = DateTime.UtcNow.ToString("o")
            };

            return Ok(new
            {
                sessionToken = "stub-session-" + Guid.NewGuid(),
                user,
                isNewUser = false
            });
        }
    }
}
