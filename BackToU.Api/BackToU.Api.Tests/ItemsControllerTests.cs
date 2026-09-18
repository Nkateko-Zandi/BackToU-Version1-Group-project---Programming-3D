using BackToU.Api.Controllers;
using BackToU.Api.Data;
using BackToU.Api.Models;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using Microsoft.Extensions.Logging;
using Moq;
using Xunit;

namespace BackToU.Api.Tests;

public class ItemsControllerTests : IDisposable
{
    private readonly AppDbContext _db;
    private readonly ItemsController _controller;

    public ItemsControllerTests()
    {
        var options = new DbContextOptionsBuilder<AppDbContext>()
            .UseInMemoryDatabase(databaseName: Guid.NewGuid().ToString())
            .Options;

        _db = new AppDbContext(options);
        SeedTestDb(_db);

        var logger = new Mock<ILogger<ItemsController>>();
        _controller = new ItemsController(_db, logger.Object);
    }

    public void Dispose() => _db.Dispose();

    private static void SeedTestDb(AppDbContext db)
    {
        var campus = new Campus { Name = "Pretoria Campus", City = "Pretoria" };
        db.Campuses.Add(campus);
        db.SaveChanges();

        db.Categories.AddRange(
            new Category { Name = "Electronics", IconKey = "electronics" },
            new Category { Name = "Bags", IconKey = "bags" },
            new Category { Name = "Keys", IconKey = "keys" }
        );

        db.Locations.AddRange(
            new Location { CampusId = campus.Id, Building = "Library" },
            new Location { CampusId = campus.Id, Building = "Cafeteria" }
        );

        db.SaveChanges();
    }

    // --- GET ALL ---
    [Fact]
    public async Task GetAll_ReturnsEmptyList_WhenNoItems()
    {
        var result = await _controller.GetAll();
        var ok = Assert.IsType<OkObjectResult>(result);
        var items = ok.Value as IEnumerable<object>;
        Assert.Empty(items!);
    }

    [Fact]
    public async Task GetAll_ReturnsItems_AfterCreate()
    {
        await CreateTestItem("LOST", "Test Phone");
        var result = await _controller.GetAll();
        var ok = Assert.IsType<OkObjectResult>(result);
        Assert.NotNull(ok.Value);
    }

    // --- GET BY ID ---
    [Fact]
    public async Task GetById_ReturnsNotFound_WhenNotExist()
    {
        var result = await _controller.GetById(9999);
        Assert.IsType<NotFoundObjectResult>(result);
    }

    [Fact]
    public async Task GetById_ReturnsItem_WhenExists()
    {
        var created = await CreateTestItem("FOUND", "Laptop");
        var result = await _controller.GetById(created.Id);
        var ok = Assert.IsType<OkObjectResult>(result);
        Assert.NotNull(ok.Value);
    }

    // --- CREATE LOST ITEM ---
    [Fact]
    public async Task Create_ReturnsCreated_WithValidLostItem()
    {
        var request = new CreateItemRequest("LOST", "Wallet", "Brown leather", 1, 1, DateTime.UtcNow, null, null);
        var result = await _controller.Create(request);
        Assert.IsType<CreatedAtActionResult>(result);
    }

    // --- CREATE FOUND ITEM ---
    [Fact]
    public async Task Create_ReturnsCreated_WithValidFoundItem()
    {
        var request = new CreateItemRequest("FOUND", "Keys", "Car keys", 3, 1, DateTime.UtcNow, null, "Security Office");
        var result = await _controller.Create(request);
        Assert.IsType<CreatedAtActionResult>(result);
    }

    // --- VALIDATION ---
    [Fact]
    public async Task Create_ReturnsBadRequest_WhenNameEmpty()
    {
        var request = new CreateItemRequest("LOST", "", "desc", null, null, DateTime.UtcNow, null, null);
        var result = await _controller.Create(request);
        Assert.IsType<BadRequestObjectResult>(result);
    }

    [Fact]
    public async Task Create_ReturnsBadRequest_WhenTypeInvalid()
    {
        var request = new CreateItemRequest("INVALID", "Item", "desc", null, null, DateTime.UtcNow, null, null);
        var result = await _controller.Create(request);
        Assert.IsType<BadRequestObjectResult>(result);
    }

    [Fact]
    public async Task Create_ReturnsBadRequest_WhenCategoryNotExist()
    {
        var request = new CreateItemRequest("LOST", "Item", "desc", 9999, null, DateTime.UtcNow, null, null);
        var result = await _controller.Create(request);
        Assert.IsType<BadRequestObjectResult>(result);
    }

    [Fact]
    public async Task Create_ReturnsBadRequest_WhenLocationNotExist()
    {
        var request = new CreateItemRequest("LOST", "Item", "desc", null, 9999, DateTime.UtcNow, null, null);
        var result = await _controller.Create(request);
        Assert.IsType<BadRequestObjectResult>(result);
    }

    // --- UPDATE ---
    [Fact]
    public async Task Update_ReturnsNotFound_WhenNotExist()
    {
        var request = new CreateItemRequest("LOST", "Item", "desc", null, null, DateTime.UtcNow, null, null);
        var result = await _controller.Update(9999, request);
        Assert.IsType<NotFoundObjectResult>(result);
    }

    [Fact]
    public async Task Update_ReturnsOk_WhenExists()
    {
        var created = await CreateTestItem("LOST", "Old Name");
        var request = new CreateItemRequest("LOST", "New Name", "Updated", 1, 1, DateTime.UtcNow, null, null);
        var result = await _controller.Update(created.Id, request);
        Assert.IsType<OkObjectResult>(result);
    }

    // --- DELETE ---
    [Fact]
    public async Task Delete_ReturnsNotFound_WhenNotExist()
    {
        var result = await _controller.Delete(9999);
        Assert.IsType<NotFoundObjectResult>(result);
    }

    [Fact]
    public async Task Delete_ReturnsNoContent_WhenExists()
    {
        var created = await CreateTestItem("LOST", "Delete Me");
        var result = await _controller.Delete(created.Id);
        Assert.IsType<NoContentResult>(result);

        var getResult = await _controller.GetById(created.Id);
        Assert.IsType<NotFoundObjectResult>(getResult);
    }

    // --- SEARCH ---
    [Fact]
    public async Task Search_ReturnsFiltered_ByKeyWord()
    {
        await CreateTestItem("LOST", "MacBook Pro");
        await CreateTestItem("FOUND", "Samsung Phone");

        var result = await _controller.Search("MacBook", null, null, null, null);
        var ok = Assert.IsType<OkObjectResult>(result);
        Assert.NotNull(ok.Value);
    }

    [Fact]
    public async Task Search_ReturnsFiltered_ByType()
    {
        await CreateTestItem("LOST", "Lost Item");
        await CreateTestItem("FOUND", "Found Item");

        var result = await _controller.Search(null, null, null, "LOST", null);
        var ok = Assert.IsType<OkObjectResult>(result);
        Assert.NotNull(ok.Value);
    }

    // --- DROPDOWNS ---
    [Fact]
    public async Task GetCategories_ReturnsSeededData()
    {
        var result = await _controller.GetCategories();
        var ok = Assert.IsType<OkObjectResult>(result);
        Assert.NotNull(ok.Value);
    }

    [Fact]
    public async Task GetLocations_ReturnsSeededData()
    {
        var result = await _controller.GetLocations();
        var ok = Assert.IsType<OkObjectResult>(result);
        Assert.NotNull(ok.Value);
    }

    [Fact]
    public async Task GetCampuses_ReturnsSeededData()
    {
        var result = await _controller.GetCampuses();
        var ok = Assert.IsType<OkObjectResult>(result);
        Assert.NotNull(ok.Value);
    }

    // --- IMAGE UPLOAD ---
    [Fact]
    public async Task UploadImage_ReturnsOk_WhenValid()
    {
        var created = await CreateTestItem("FOUND", "Phone");
        var request = new UploadImageRequest("https://example.com/photo.jpg");
        var result = await _controller.UploadImage(created.Id, request);
        Assert.IsType<OkObjectResult>(result);
    }

    [Fact]
    public async Task UploadImage_ReturnsNotFound_WhenItemNotExist()
    {
        var request = new UploadImageRequest("https://example.com/photo.jpg");
        var result = await _controller.UploadImage(9999, request);
        Assert.IsType<NotFoundObjectResult>(result);
    }

    [Fact]
    public async Task UploadImage_ReturnsBadRequest_WhenUrlEmpty()
    {
        var created = await CreateTestItem("LOST", "Item");
        var request = new UploadImageRequest("");
        var result = await _controller.UploadImage(created.Id, request);
        Assert.IsType<BadRequestObjectResult>(result);
    }

    // Helper
    private async Task<Item> CreateTestItem(string type, string name)
    {
        var request = new CreateItemRequest(type, name, "Test description", 1, 1, DateTime.UtcNow, null, null);
        await _controller.Create(request);
        return await _db.Items.OrderByDescending(i => i.Id).FirstAsync(i => i.Name == name);
    }
}
