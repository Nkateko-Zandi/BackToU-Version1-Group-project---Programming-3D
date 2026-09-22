using System.ComponentModel.DataAnnotations;

namespace BackToU.Api.Models
{
    //Class adoted from Microsoft (2026)
    public class UserSettings
    {
        [Key]
        public int Id { get; set; }

        [Required]
        public int UserId { get; set; }
        public User? User { get; set; }

        public bool NotificationsEnabled { get; set; } = true;
        public bool LostItemAlerts { get; set; } = true;
        public bool MatchAlerts { get; set; } = true;

        [MaxLength(10)]
        public string PreferredLanguage { get; set; } = "en";

        [MaxLength(10)]
        public string Theme { get; set; } = "system";
    }
}

//Microsoft., 2026. Entity Framework Core — Creating and configuring a model. Available at: https://learn.microsoft.com/en-us/ef/core/modeling/ (Accessed: 20 September 2026).