using System.ComponentModel.DataAnnotations;

namespace BackToU.Api.Models
{
    public class Location
    {
        [Key]
        public int Id { get; set; }

        [Required]
        public int CampusId { get; set; }
        public Campus Campus { get; set; } = null!;

        [Required, MaxLength(200)]
        public string Building { get; set; } = string.Empty;

        public double? Latitude { get; set; }
        public double? Longitude { get; set; }
    }
}
