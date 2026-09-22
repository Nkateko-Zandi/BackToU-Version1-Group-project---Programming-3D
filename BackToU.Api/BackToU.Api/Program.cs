using Microsoft.EntityFrameworkCore;
using BackToU.Api.Data;
using BackToU.Api.Models;
using FirebaseAdmin;
using Google.Apis.Auth.OAuth2;
using Microsoft.AspNetCore.Authentication.JwtBearer;
using Microsoft.IdentityModel.Tokens;
using System.Text;

var builder = WebApplication.CreateBuilder(args);

builder.Services.AddControllers();
builder.Services.AddOpenApi();
builder.Services.AddSwaggerGen();



// Database
builder.Services.AddDbContext<AppDbContext>(options =>
    options.UseSqlServer(
        builder.Configuration.GetConnectionString("DefaultConnection"),
        sqlOptions => sqlOptions.EnableRetryOnFailure()));

// Firebase Admin SDK - verifies ID tokens issued to the Android client by
// the same Firebase project (see google-services.json on the client side).
if (FirebaseApp.DefaultInstance is null)
{
    var credentialsJson = builder.Configuration["Firebase:CredentialsJson"];
    GoogleCredential credential;

    if (!string.IsNullOrWhiteSpace(credentialsJson))
    {
        // Production (Azure): credentials come from an App Setting, no file on disk.
        credential = GoogleCredential.FromJson(credentialsJson);
    }
    else
    {
        // Local dev: falls back to the file path from appsettings.Development.json.
        var credentialsPath = builder.Configuration["Firebase:CredentialsPath"]
            ?? throw new InvalidOperationException("Firebase:CredentialsPath or Firebase:CredentialsJson must be configured.");
        credential = GoogleCredential.FromFile(credentialsPath);
    }

    FirebaseApp.Create(new AppOptions { Credential = credential });
}

// JWT Bearer authentication - validates the session tokens AuthController issues
var jwtKey = builder.Configuration["Jwt:Key"]
    ?? throw new InvalidOperationException("Jwt:Key is not configured.");

builder.Services.AddAuthentication(JwtBearerDefaults.AuthenticationScheme)
    .AddJwtBearer(options =>
    {
        options.MapInboundClaims = false; // keep "sub"/"email" claim names as issued
        options.TokenValidationParameters = new TokenValidationParameters
        {
            ValidateIssuer = true,
            ValidIssuer = builder.Configuration["Jwt:Issuer"] ?? "BackToU.Api",
            ValidateAudience = true,
            ValidAudience = builder.Configuration["Jwt:Audience"] ?? "BackToU.Client",
            ValidateLifetime = true,
            ValidateIssuerSigningKey = true,
            IssuerSigningKey = new SymmetricSecurityKey(Encoding.UTF8.GetBytes(jwtKey))
        };
    });

builder.Services.AddAuthorization();

// CORS for Android app
builder.Services.AddCors(options =>
{
    options.AddPolicy("AllowAll", policy =>
    {
        policy.AllowAnyOrigin()
              .AllowAnyMethod()
              .AllowAnyHeader();
    });
});

var app = builder.Build();

// Auto-create database and seed dropdown data
using (var scope = app.Services.CreateScope())
{
    var db = scope.ServiceProvider.GetRequiredService<AppDbContext>();
    db.Database.EnsureCreated();
    SeedData.Seed(db);
}

app.MapOpenApi();

Directory.CreateDirectory(Path.Combine(app.Environment.ContentRootPath, "wwwroot"));

app.UseStaticFiles(new StaticFileOptions
{
<<<<<<< Updated upstream
    app.UseSwagger();
    app.UseSwaggerUI();
}
=======
    FileProvider = new Microsoft.Extensions.FileProviders.PhysicalFileProvider(
        Path.Combine(app.Environment.ContentRootPath, "wwwroot"))
});
>>>>>>> Stashed changes

Directory.CreateDirectory(Path.Combine(app.Environment.ContentRootPath, "wwwroot"));

app.UseStaticFiles(new StaticFileOptions
{
    FileProvider = new Microsoft.Extensions.FileProviders.PhysicalFileProvider(
        Path.Combine(app.Environment.ContentRootPath, "wwwroot"))
});

app.UseCors("AllowAll");
app.UseHttpsRedirection();
app.UseAuthentication();
app.UseAuthorization();
app.MapControllers();

app.Run();

public static partial class Program { }