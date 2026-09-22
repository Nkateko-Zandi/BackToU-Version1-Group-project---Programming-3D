using Microsoft.EntityFrameworkCore;
using BackToU.Api.Models;

namespace BackToU.Api.Data
{
    //Class adopted from Microsoft (2026)
    public class AppDbContext : DbContext
    {
        public AppDbContext(DbContextOptions<AppDbContext> options) : base(options) { }

        public DbSet<Item> Items => Set<Item>();
        public DbSet<ItemImage> ItemImages => Set<ItemImage>();
        public DbSet<Category> Categories => Set<Category>();
        public DbSet<Campus> Campuses => Set<Campus>();
        public DbSet<Location> Locations => Set<Location>();
        public DbSet<User> Users => Set<User>();
        public DbSet<UserSettings> UserSettings => Set<UserSettings>();

        protected override void OnModelCreating(ModelBuilder builder)
        {
            base.OnModelCreating(builder);

            builder.Entity<Item>()
                .HasOne(i => i.Category)
                .WithMany()
                .HasForeignKey(i => i.CategoryId)
                .OnDelete(DeleteBehavior.SetNull);

            builder.Entity<Item>()
                .HasOne(i => i.Location)
                .WithMany()
                .HasForeignKey(i => i.LocationId)
                .OnDelete(DeleteBehavior.SetNull);

            builder.Entity<ItemImage>()
                .HasOne(img => img.Item)
                .WithMany(i => i.Images)
                .HasForeignKey(img => img.ItemId)
                .OnDelete(DeleteBehavior.Cascade);

            builder.Entity<Location>()
                .HasOne(l => l.Campus)
                .WithMany()
                .HasForeignKey(l => l.CampusId)
                .OnDelete(DeleteBehavior.Cascade);

            builder.Entity<Item>().HasIndex(i => i.Type);
            builder.Entity<Item>().HasIndex(i => i.Status);
            builder.Entity<Item>().HasIndex(i => i.CategoryId);
            builder.Entity<Item>().HasIndex(i => i.LocationId);
            builder.Entity<Item>().HasIndex(i => i.CreatedBy);
            builder.Entity<Item>().HasIndex(i => i.DateReported);

            builder.Entity<User>()
                .HasOne(u => u.Campus)
                .WithMany()
                .HasForeignKey(u => u.CampusId)
                .OnDelete(DeleteBehavior.SetNull);

            builder.Entity<User>()
                .HasIndex(u => u.FirebaseUid)
                .IsUnique();

            builder.Entity<User>()
                .HasIndex(u => u.Email)
                .IsUnique();

            builder.Entity<UserSettings>()
                .HasOne(s => s.User)
                .WithMany()
                .HasForeignKey(s => s.UserId)
                .OnDelete(DeleteBehavior.Cascade);

            builder.Entity<UserSettings>()
                .HasIndex(s => s.UserId)
                .IsUnique();
        }
    }
}

//Microsoft., 2026. Entity Framework Core. Available at: https://learn.microsoft.com/en-us/ef/core/ (Accessed: 20 September 2026).