using Microsoft.EntityFrameworkCore;
using BackToU.Api.Data;
using BackToU.Api.Models;
using FirebaseAdmin;
using Google.Apis.Auth.OAuth2;

var builder = WebApplication.CreateBuilder(args);

builder.Services.AddControllers();
builder.Services.AddOpenApi();

// Database
builder.Services.AddDbContext<AppDbContext>(options =>
    options.UseSqlServer(builder.Configuration.GetConnectionString("DefaultConnection")));

// Firebase Admin SDK - verifies ID tokens issued to the Android client by
// the same Firebase project (see google-services.json on the client side).
if (FirebaseApp.DefaultInstance is null)
{
    var credentialsPath = builder.Configuration["Firebase:CredentialsPath"]
        ?? throw new InvalidOperationException("Firebase:CredentialsPath is not configured.");

    FirebaseApp.Create(new AppOptions
    {
        Credential = GoogleCredential.FromFile(credentialsPath)
    });
}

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

if (app.Environment.IsDevelopment())
{
    app.MapOpenApi();
}

app.UseCors("AllowAll");
app.UseHttpsRedirection();
app.UseAuthorization();
app.MapControllers();

app.Run();

public static partial class Program { }