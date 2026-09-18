using System.ComponentModel.DataAnnotations;

namespace BackToU.Api.Models
{
    public class Campus
    {
        [Key]
        public int Id { get; set; }

        [Required, MaxLength(200)]
        public string Name { get; set; } = string.Empty;

        [Required, MaxLength(100)]
        public string City { get; set; } = string.Empty;
    }
}
