using System.ComponentModel.DataAnnotations;

namespace BackToU.Api.Models
{
    public class User
    {
        [Key]
        public int Id { get; set; }

        [Required, MaxLength(128)]
        public string FirebaseUid { get; set; } = string.Empty;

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