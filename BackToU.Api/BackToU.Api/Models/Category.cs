using System.ComponentModel.DataAnnotations;

namespace BackToU.Api.Models
{
    public class Category
    {
        [Key]
        public int Id { get; set; }

        [Required, MaxLength(100)]
        public string Name { get; set; } = string.Empty;

        [MaxLength(50)]
        public string? IconKey { get; set; }
    }
}
