using BackToU.Api.Data;
using BackToU.Api.Models;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;

namespace BackToU.Api.Controllers
{
    [ApiController]
    [Route("api/[controller]")]
    public class ItemsController : ControllerBase
    {
        private readonly AppDbContext _db;
        private readonly ILogger<ItemsController> _logger;
        private readonly IWebHostEnvironment _env;

        public ItemsController(AppDbContext db, ILogger<ItemsController> logger, IWebHostEnvironment env)
        {
            _db = db;
            _logger = logger;
            _env = env;
        }

        [HttpGet]
        public async Task<IActionResult> GetAll()
        {
            _logger.LogInformation("GET /api/items");
            var items = await _db.Items
                .Include(i => i.Category)
                .Include(i => i.Location)
                    .ThenInclude(l => l!.Campus)
                .Include(i => i.Images)
                .OrderByDescending(i => i.DateReported)
                .ToListAsync();

            return Ok(items.Select(MapToDto));
        }

        [HttpGet("{id:int}")]
        public async Task<IActionResult> GetById(int id)
        {
            _logger.LogInformation("GET /api/items/{Id}", id);
            var item = await _db.Items
                .Include(i => i.Category)
                .Include(i => i.Location)
                    .ThenInclude(l => l!.Campus)
                .Include(i => i.Images)
                .FirstOrDefaultAsync(i => i.Id == id);

            if (item == null)
                return NotFound(new { message = $"Item {id} not found." });

            return Ok(MapToDto(item));
        }

        [HttpPost]
        public async Task<IActionResult> Create([FromBody] CreateItemRequest request)
        {
            _logger.LogInformation("POST /api/items - Type: {Type}, Name: {Name}", request.Type, request.Name);

            if (string.IsNullOrWhiteSpace(request.Name))
            {
                _logger.LogWarning("POST /api/items validation failed: Name missing");
                return BadRequest(new { message = "Item name is required." });
            }

            if (string.IsNullOrWhiteSpace(request.Type) || (request.Type != "LOST" && request.Type != "FOUND"))
            {
                _logger.LogWarning("POST /api/items validation failed: Type invalid {Type}", request.Type);
                return BadRequest(new { message = "Type must be 'LOST' or 'FOUND'." });
            }

            if (request.CategoryId.HasValue)
            {
                var catExists = await _db.Categories.AnyAsync(c => c.Id == request.CategoryId.Value);
                if (!catExists)
                {
                    _logger.LogWarning("POST /api/items validation failed: Category {Cat} not found", request.CategoryId);
                    return BadRequest(new { message = $"Category {request.CategoryId} not found." });
                }
            }

            if (request.LocationId.HasValue)
            {
                var locExists = await _db.Locations.AnyAsync(l => l.Id == request.LocationId.Value);
                if (!locExists)
                {
                    _logger.LogWarning("POST /api/items validation failed: Location {Loc} not found", request.LocationId);
                    return BadRequest(new { message = $"Location {request.LocationId} not found." });
                }
            }

            var item = new Item
            {
                Type = request.Type,
                Name = request.Name.Trim(),
                Description = request.Description?.Trim() ?? string.Empty,
                CategoryId = request.CategoryId,
                LocationId = request.LocationId,
                DateReported = request.DateReported == default ? DateTime.UtcNow : request.DateReported,
                TimeReported = request.TimeReported,
                Status = "ACTIVE",
                CreatedBy = 1,
                SafeCollectionLocation = request.SafeCollectionLocation,
                CreatedAt = DateTime.UtcNow,
                UpdatedAt = DateTime.UtcNow
            };

            _db.Items.Add(item);
            await _db.SaveChangesAsync();

            _logger.LogInformation("Item created with Id={Id}", item.Id);

            var created = await _db.Items
                .Include(i => i.Category)
                .Include(i => i.Location)
                    .ThenInclude(l => l!.Campus)
                .Include(i => i.Images)
                .FirstAsync(i => i.Id == item.Id);

            return CreatedAtAction(nameof(GetById), new { id = created.Id }, MapToDto(created));
        }

        [HttpPut("{id:int}")]
        public async Task<IActionResult> Update(int id, [FromBody] CreateItemRequest request)
        {
            _logger.LogInformation("PUT /api/items/{Id}", id);
            var item = await _db.Items.FindAsync(id);
            if (item == null)
                return NotFound(new { message = $"Item {id} not found." });

            if (request.CategoryId.HasValue)
            {
                var catExists = await _db.Categories.AnyAsync(c => c.Id == request.CategoryId.Value);
                if (!catExists)
                    return BadRequest(new { message = $"Category {request.CategoryId} not found." });
            }

            if (request.LocationId.HasValue)
            {
                var locExists = await _db.Locations.AnyAsync(l => l.Id == request.LocationId.Value);
                if (!locExists)
                    return BadRequest(new { message = $"Location {request.LocationId} not found." });
            }

            item.Name = request.Name?.Trim() ?? item.Name;
            item.Description = request.Description?.Trim() ?? item.Description;
            item.CategoryId = request.CategoryId;
            item.LocationId = request.LocationId;
            item.DateReported = request.DateReported != default ? request.DateReported : item.DateReported;
            item.SafeCollectionLocation = request.SafeCollectionLocation ?? item.SafeCollectionLocation;
            item.UpdatedAt = DateTime.UtcNow;

            await _db.SaveChangesAsync();

            _logger.LogInformation("Item {Id} updated", id);

            var updated = await _db.Items
                .Include(i => i.Category)
                .Include(i => i.Location)
                    .ThenInclude(l => l!.Campus)
                .Include(i => i.Images)
                .FirstAsync(i => i.Id == id);

            return Ok(MapToDto(updated));
        }

        [HttpDelete("{id:int}")]
        public async Task<IActionResult> Delete(int id)
        {
            _logger.LogInformation("DELETE /api/items/{Id}", id);
            var item = await _db.Items.FindAsync(id);
            if (item == null)
                return NotFound(new { message = $"Item {id} not found." });

            _db.Items.Remove(item);
            await _db.SaveChangesAsync();

            _logger.LogInformation("Item {Id} deleted", id);
            return NoContent();
        }

        [HttpGet("search")]
        public async Task<IActionResult> Search(
            [FromQuery] string? keyword,
            [FromQuery] int? category,
            [FromQuery] int? campus,
            [FromQuery] string? type,
            [FromQuery] string? date)
        {
            _logger.LogInformation("GET /api/items/search - keyword={Keyword}, category={Category}, campus={Campus}, type={Type}, date={Date}",
                keyword, category, campus, type, date);

            var query = _db.Items
                .Include(i => i.Category)
                .Include(i => i.Location)
                    .ThenInclude(l => l!.Campus)
                .Include(i => i.Images)
                .AsQueryable();

            if (!string.IsNullOrWhiteSpace(keyword))
                query = query.Where(i => i.Name.Contains(keyword) || i.Description.Contains(keyword));

            if (!string.IsNullOrWhiteSpace(type))
                query = query.Where(i => i.Type == type.ToUpper());

            if (category.HasValue)
                query = query.Where(i => i.CategoryId == category.Value);

            if (campus.HasValue)
                query = query.Where(i => i.Location != null && i.Location.CampusId == campus.Value);

            if (DateTime.TryParse(date, out var dateVal))
                query = query.Where(i => i.DateReported.Date == dateVal.Date);

            var items = await query.OrderByDescending(i => i.DateReported).ToListAsync();
            return Ok(items.Select(MapToDto));
        }

        [HttpGet("categories")]
        public async Task<IActionResult> GetCategories()
        {
            _logger.LogInformation("GET /api/items/categories");
            var cats = await _db.Categories.OrderBy(c => c.Name).ToListAsync();
            return Ok(cats);
        }

        [HttpGet("locations")]
        public async Task<IActionResult> GetLocations()
        {
            _logger.LogInformation("GET /api/items/locations");
            var locs = await _db.Locations
                .Include(l => l.Campus)
                .OrderBy(l => l.Building)
                .ToListAsync();
            return Ok(locs);
        }

        [HttpGet("campuses")]
        public async Task<IActionResult> GetCampuses()
        {
            _logger.LogInformation("GET /api/items/campuses");
            var campuses = await _db.Campuses.OrderBy(c => c.Name).ToListAsync();
            return Ok(campuses);
        }

        [HttpPost("{id:int}/images")]
        [RequestSizeLimit(10_000_000)] // 10 MB per image
        public async Task<IActionResult> UploadImage(int id, IFormFile file)
        {
            _logger.LogInformation("POST /api/items/{Id}/images - {FileName} ({Size} bytes)", id, file?.FileName, file?.Length);

            var item = await _db.Items.FindAsync(id);
            if (item == null)
                return NotFound(new { message = $"Item {id} not found." });

            if (file == null || file.Length == 0)
                return BadRequest(new { message = "An image file is required." });

            var allowedExtensions = new[] { ".jpg", ".jpeg", ".png", ".webp" };
            var extension = Path.GetExtension(file.FileName).ToLowerInvariant();
            if (string.IsNullOrEmpty(extension) || !allowedExtensions.Contains(extension))
                extension = ".jpg";

            var fileName = $"{Guid.NewGuid()}{extension}";
            var uploadsFolder = Path.Combine(_env.ContentRootPath, "wwwroot", "uploads", "items");
            Directory.CreateDirectory(uploadsFolder);

            var filePath = Path.Combine(uploadsFolder, fileName);
            using (var stream = new FileStream(filePath, FileMode.Create))
            {
                await file.CopyToAsync(stream);
            }

            var relativeUrl = $"/uploads/items/{fileName}";

            var image = new ItemImage
            {
                ItemId = id,
                ImageUrl = relativeUrl,
                UploadedAt = DateTime.UtcNow
            };

            _db.ItemImages.Add(image);
            await _db.SaveChangesAsync();

            _logger.LogInformation("Image saved for item {Id}: {Url}", id, relativeUrl);
            return Ok(new { id = image.Id, imageUrl = image.ImageUrl, uploadedAt = image.UploadedAt });
        }

        private object MapToDto(Item item)
        {
            var baseUrl = $"{Request.Scheme}://{Request.Host}";

            return new
            {
                id = item.Id,
                type = item.Type,
                name = item.Name,
                description = item.Description,
                categoryId = item.CategoryId,
                locationId = item.LocationId,
                locationName = item.Location?.Building,
                dateReported = item.DateReported.ToString("yyyy-MM-dd"),
                timeReported = item.TimeReported,
                status = item.Status,
                createdBy = item.CreatedBy,
                safeCollectionLocation = item.SafeCollectionLocation,
                images = item.Images.Select(img =>
                    img.ImageUrl.StartsWith("http") ? img.ImageUrl : $"{baseUrl}{img.ImageUrl}"
                ).ToList()
            };
        }
    }

    public sealed record CreateItemRequest(
        string Type,
        string Name,
        string? Description,
        int? CategoryId,
        int? LocationId,
        DateTime DateReported,
        string? TimeReported,
        string? SafeCollectionLocation
    );

    public sealed record UploadImageRequest(string ImageUrl);
}
