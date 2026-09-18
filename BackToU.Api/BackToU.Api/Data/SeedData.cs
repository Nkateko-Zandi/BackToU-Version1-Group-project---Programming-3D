using BackToU.Api.Data;
using BackToU.Api.Models;

namespace BackToU.Api.Data;

public static class SeedData
{
    public static void Seed(AppDbContext db)
    {
        if (db.Categories.Any()) return;

        var campus = new Campus { Name = "Pretoria Campus", City = "Pretoria" };
        db.Campuses.Add(campus);
        db.SaveChanges();

        db.Categories.AddRange(
            new Category { Name = "Electronics", IconKey = "electronics" },
            new Category { Name = "Clothing", IconKey = "clothing" },
            new Category { Name = "Bags", IconKey = "bags" },
            new Category { Name = "Documents", IconKey = "documents" },
            new Category { Name = "Keys", IconKey = "keys" },
            new Category { Name = "Accessories", IconKey = "accessories" },
            new Category { Name = "Medical", IconKey = "medical" },
            new Category { Name = "Other", IconKey = "other" }
        );

        db.Locations.AddRange(
            new Location { CampusId = campus.Id, Building = "Main Building" },
            new Location { CampusId = campus.Id, Building = "Library" },
            new Location { CampusId = campus.Id, Building = "IT Building" },
            new Location { CampusId = campus.Id, Building = "Student Centre" },
            new Location { CampusId = campus.Id, Building = "Cafeteria" },
            new Location { CampusId = campus.Id, Building = "Parking Area" }
        );

        db.SaveChanges();
    }
}
