using System.ComponentModel.DataAnnotations;

namespace BackToU.Api.Models
{
    public class ItemImage
    {
        [Key]
        public int Id { get; set; }

        [Required]
        public int ItemId { get; set; }
        public Item Item { get; set; } = null!;

        [Required, MaxLength(500)]
        public string ImageUrl { get; set; } = string.Empty;

        public DateTime UploadedAt { get; set; } = DateTime.UtcNow;
    }
}
