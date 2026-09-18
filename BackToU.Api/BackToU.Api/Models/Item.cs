using System.ComponentModel.DataAnnotations;

namespace BackToU.Api.Models
{
    public class Item
    {
        [Key]
        public int Id { get; set; }

        [Required, MaxLength(10)]
        public string Type { get; set; } = string.Empty;

        [Required, MaxLength(200)]
        public string Name { get; set; } = string.Empty;

        [Required, MaxLength(2000)]
        public string Description { get; set; } = string.Empty;

        public int? CategoryId { get; set; }
        public Category? Category { get; set; }

        public int? LocationId { get; set; }
        public Location? Location { get; set; }

        [Required]
        public DateTime DateReported { get; set; }

        [MaxLength(10)]
        public string? TimeReported { get; set; }

        [Required, MaxLength(20)]
        public string Status { get; set; } = "ACTIVE";

        [Required]
        public int CreatedBy { get; set; }

        [MaxLength(500)]
        public string? SafeCollectionLocation { get; set; }

        public DateTime CreatedAt { get; set; } = DateTime.UtcNow;
        public DateTime UpdatedAt { get; set; } = DateTime.UtcNow;

        public ICollection<ItemImage> Images { get; set; } = new List<ItemImage>();
    }
}
