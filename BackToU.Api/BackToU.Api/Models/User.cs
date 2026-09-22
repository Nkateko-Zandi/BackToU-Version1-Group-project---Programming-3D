using System.ComponentModel.DataAnnotations;

namespace BackToU.Api.Models
{
    //Method adopted from Microsoft (2026)
    public class User
    {
        [Key]
        public int Id { get; set; }

        [MaxLength(128)]
        public string? FirebaseUid { get; set; }

        [MaxLength(255)]
        public string? PasswordHash { get; set; }

        [Required, MaxLength(200)]
        public string FullName { get; set; } = string.Empty;

        [Required, MaxLength(320)]
        public string Email { get; set; } = string.Empty;

        public bool BiometricEnabled { get; set; }

        public int? CampusId { get; set; }
        public Campus? Campus { get; set; }

        [MaxLength(500)]
        public string? ProfileImageUrl { get; set; }

        [MaxLength(30)]
        public string? PhoneNumber { get; set; }

        public DateTime CreatedAt { get; set; } = DateTime.UtcNow;
        public DateTime UpdatedAt { get; set; } = DateTime.UtcNow;
    }
}

//c Entity Framework Core — Creating and configuring a model. Available at: https://learn.microsoft.com/en-us/ef/core/modeling/ (Accessed: 20 September 2026).