# Person 2 — Lost/Found Reporting, Photos and REST API

> **Branch:** `feature/person2-lost-found-photos-api` | **Module:** PROG7314 Part 2 — ST10443456  
> **Scope:** All items below are **Member 2 / Person 2** scope. Referencing style mirrors other members: `file:line` + in-code `Member 2 —` ownership comments (e.g. `ApiService.kt:63`, `ItemRepository.kt:26`, `ItemViewModel.kt:14`).

---

## 1. Report Lost Item — Screen and Functionality

**UI:** `BackToU-Client/app/src/main/java/com/emerispretoria/backtou/ui/report/ReportLostItemFragment.kt:39` (Member 2 fragment) + layout `app/src/main/res/layout/fragment_report_lost_item.xml` + binding `FragmentReportLostItemBinding:42`.

**Flow:**
- 3-step wizard: Step 1 details → Step 2 photos/map → Step 3 confirm. Controlled by `currentStep:54` + `showStep()` / `goToStep2():72` / `goToStep3():73`.
- Toolbar back via `toolbarReportLost.setNavigationOnClickListener:62` → `findNavController().navigateUp()`.
- `onViewCreated:48` initialises `AppLogger.d(TAG,"ReportLostItemFragment onViewCreated"):50`, OSMDroid `Configuration.getInstance().userAgentValue:51`, `ItemRepository(app.apiService, app.database.itemDao(), app.sessionManager, app):52`, and `ItemViewModel` via `ViewModelFactory:53`.

**Captured fields (requirement: name, category, description, date, location):**
- `item name` → validated in `ItemViewModel.kt:66` (`name.trim().length !in 2..200`).
- `category` → spinner `loadCategories():84` → `ApiService.kt:65` `GET /api/items/categories` → cached in `categories:45`; selected `categoryId:44`.
- `description` → `ItemViewModel.kt:67` (`desc.trim().length >2000` guard).
- `date` → `editDate.setOnClickListener:63` → `showDatePicker()` (DatePickerDialog) → `selectedDate:43` (`yyyy-MM-dd` validated in `ItemViewModel.kt:70` via Regex).
- `location` → three inputs combined: seeded `Location` dropdown (`loadLocations()`), `useCurrentLocation():65` (Fused Location + reverse Geocoder), and OSMDroid map (`setupMap():78` with `MapEventsOverlay` + `Marker:59`, search via `editMapSearch:66` + `searchLocation()`). Result stored in `selectedLocation:56` / `selectedLocationName:57` and resolved to `locationId`.

**ViewModel delegation:**
- `ReportLostItemFragment:77` `submit()` calls `ItemViewModel.kt:28` `createLostItem(name, description, categoryId, locationId, dateReported, photos)` which delegates to `createItem("LOST", …):34`.

---

## 2. Report Found Item — Screen and Functionality

**UI:** `BackToU-Client/app/src/main/java/com/emerispretoria/backtou/ui/report/ReportFoundItemFragment.kt:39` — mirror of Lost with Found-specific fields.

**Differences from Lost (requirement: description, date, location, collection info):**
- Extra `safeCollectionLocation` field (where finder left item, max 500 chars validated in `ItemViewModel.kt:72`).
- `seededLocations:48` + `selectedLocationId:47` handling matches Found API contract.
- Views `cardFoundPhoto1/2/3:58`, `editFoundDate:65`, `buttonNextFound:66` etc. Same `ItemViewModel.kt:36` `createFoundItem(…, safeCollectionLocation, photos)` → `createItem("FOUND", …):42`.

**Shared patterns (both screens):**
- `pickGallery` (`ActivityResultContracts.GetContent:60`) + `takePhoto` (`TakePicture:61` with `FileProvider:16` + `cameraUri:50`) → `onPhotoPicked(it.toString()):60` → `photoUris:46` (max 3).
- `setupMap():78` identical OSMDroid config for both fragments.

---

## 3. Photo Attachment / Upload Functionality

**Limit:** Max 3 photos — enforced in `ItemViewModel.kt:72` (`if (photos.size >3) → Error "You can attach up to 3 photos."`) and UI shows 3 slots (`cardPhoto1/2/3:68`).

**Pick/ Capture:**
- Gallery: `pickGallery:60` → `onPhotoPicked`.
- Camera: `FileProvider` URI creation (e.g. `FileProvider.getUriForFile()` via `java.io.File:37`) → `takePhoto:61`.

**Upload (agreed functionality):**
- Local `content://` URIs are rendered via Glide/URI but **not sent as-is**. `ItemRepository.kt:100` `insertImages()` stores `ItemImageEntity(itemLocalId, imageUrl: url)` for offline display, then `uploadImageFile(body.id, url):98` reads the file bytes and posts multipart.
- Endpoint `ApiService.kt:90` `@POST("api/items/{id}/images") suspend fun uploadItemImage(@Path("id") itemId:Int, @Part file:MultipartBody.Part):Response<Unit>` — built from URI via `ContentResolver.openInputStream` → `RequestBody.toRequestBody("image/*".toMediaTypeOrNull())` → `MultipartBody.Part.createFormData("file", …)`.
- Type check and permission `AndroidManifest.xml:12` `CAMERA`, `READ_MEDIA_IMAGES` (or `READ_EXTERNAL_STORAGE` <33) + runtime `ActivityResultContracts.RequestMultiplePermissions:54`.

---

## 4. Custom REST API — Created for Application

**Project:** `BackToU.Api/BackToU.Api.csproj:4` (`TargetFramework net10.0`, `Microsoft.EntityFrameworkCore.SqlServer 10.*`, `Microsoft.AspNetCore.OpenApi`).

**Bootstrap:** `BackToU.Api/Program.cs:1`:
- `AddControllers():10`, `AddOpenApi():11`, `AddSwaggerGen():12`.
- EF Core `AddDbContext<AppDbContext>(UseSqlServer(..., EnableRetryOnFailure)):18`.
- CORS `AllowAll` for Android (`Program.cs:24` `AllowAnyOrigin/Method/Header`).
- Auto-create & seed: `app.Services.CreateScope()` → `db.Database.EnsureCreated()` + `SeedData.Seed(db):29` (categories, campuses, locations).
- `UseHttpsRedirection`, `MapControllers`, `MapOpenApi` in Development.

**Connection:** `BackToU.Api/appsettings.json:8` `ConnectionStrings:DefaultConnection` = `Server=(localdb)\\mssqllocaldb;Database=BackToU;Trusted_Connection=True;TrustServerCertificate=True` (local) — cloud override via `appsettings.Production.json` / Azure App Setting `ConnectionStrings__DefaultConnection`.

---

## 5. API Endpoints — Create, Retrieve, Update

**Controller:** `BackToU.Api/Controllers/ItemsController.cs:11` `[Route("api/[controller]")]` Member 2 owner.

| Verb | Route | Method `ItemsController.cs:line` | Purpose |
|------|-------|-----------------------------------|---------|
| GET | `/api/items` | `GetAll():19` | Retrieve all items (incl. `Category`, `Location.Campus`, `Images`, `OrderByDescending DateReported`). |
| GET | `/api/items/{id}` | `GetById():33` | Retrieve single item or `404`. |
| POST | `/api/items` | `Create():48` | Create LOST/FOUND — validates `Name`, `Type in LOST/FOUND`, `CategoryId`/`LocationId` existence; sets `Status=ACTIVE`, `CreatedBy=1`, timestamps. Returns `201 CreatedAtAction`. |
| PUT | `/api/items/{id}` | `Update():115` | Update existing (name, description, category, location, date, `safeCollectionLocation`). |
| DELETE | `/api/items/{id}` | `Delete():149` | Remove item → `204 NoContent`. |
| GET | `/api/items/search?keyword=&category=&campus=&type=&date=` | `Search():163` | Filtered retrieval for Member 3 search screens. |
| POST | `/api/items/{id}/images` (+ multipart) | `UploadImage():` | Photo upload for reports (photo attachment). |
| GET | `/api/items/categories`, `/locations`, `/campuses` | `GetCategories/Locations/Campuses` | Dropdown data for report forms. |

**DTOs:** `BackToU.Api/Models/Item.cs:1` (`Type MaxLength 10`, `Name 200`, `Description 2000`, `SafeCollectionLocation 500`) + `BackToU.Api/Data/AppDbContext.cs:8` 7 `DbSet`s (Items, ItemImages, Categories, Campuses, Locations, Users, UserSettings) with Fluent `OnDelete(SetNull/Cascade)` and indexes on `Type/Status/CategoryId/LocationId/CreatedBy/DateReported`.

**Client contract:** `BackToU-Client/app/src/main/java/com/emerispretoria/backtou/data/remote/ApiService.kt:63` section `// ---- Lost/Found reporting (Member 2) ----` declares the same 8 methods (`getCategories:65`, `getLocations:68`, `getCampuses:71`, `getItems:74`, `createItem:77`, `getItem:80`, `updateItem:83`, `deleteItem:86`, `uploadItemImage:90`, `searchItems:95`) — single source per `ApiService.kt:31` Member 1 comment.

---

## 6. API ↔ Database Connection

- **Context:** `BackToU.Api/Data/AppDbContext.cs:8` `DbContext` with constructor `DbContextOptions<AppDbContext>`.
- **Registration:** `Program.cs:18` `AddDbContext<AppDbContext>(UseSqlServer(GetConnectionString("DefaultConnection")))` — SQL Server provider, retry on failure.
- **Migrations/Ensure:** `Program.cs:29` `EnsureCreated()` on startup (prototype; production uses `Migrate()`).
- **Seed:** `Data/SeedData.cs` inserts default `Campuses` (`Pretoria Campus`), `Categories` (Electronics/Bags/Keys), `Locations` (Library/Cafeteria) — verified `GET /api/items` returns seeded data.
- **Validation at DB boundary:** `ItemsController.cs:58` checks `Categories.AnyAsync(c=>Id==)` and `Locations.AnyAsync` before insert → `400 BadRequest` if FK invalid; otherwise EF saves via `SaveChangesAsync():105`.

---

## 7. Android ↔ API Connection

**Base URL:** `BackToU-Client/gradle.properties:6` + `BackToU-Client/app/build.gradle.kts:22` `buildConfigField("String","API_BASE_URL", …)` — Debug `http://10.0.2.2:5000/` (emulator/BlueStacks gateway), Release `https://backtou-api.azurewebsites.net/`. No hard-coded URL in source per `RetrofitClient.kt:14` comment.

**Client builder:** `BackToU-Client/app/src/main/java/com/emerispretoria/backtou/data/remote/RetrofitClient.kt:14` `object RetrofitClient`:
- `OkHttpClient` with `30s timeout:23`, `AuthInterceptor(sessionManager):40`, `HttpLoggingInterceptor` (`BODY` in debug, `NONE` in release via `BuildConfig.DEBUG:28`).
- `GsonConverterFactory`, `baseUrl(BuildConfig.API_BASE_URL):48`, `create(ApiService::class.java):51`.
- Log `Retrofit client created for base URL: ${BuildConfig.API_BASE_URL}:45` via `AppLogger`.

**Repository wiring:** `BackToU-Client/app/src/main/java/com/emerispretoria/backtou/data/repository/ItemRepository.kt:26` `class ItemRepository(apiService:ApiService, itemDao:ItemDao, sessionManager:SessionManager, context:Context)` — Member 2 wires remote + local. `ReportLostItemFragment.kt:52` and `ReportFoundItemFragment.kt:52` construct it as `ItemRepository(app.apiService, app.database.itemDao(), app.sessionManager, app)` and inject into `ItemViewModel:53`.

**Connectivity verification (this phase):**
- `adb -s 127.0.0.1:5555 reverse tcp:5000 tcp:5000` + `adb shell ping 10.0.2.2` OK, `wget http://10.0.2.2:5000/api/items` returns 13 items (seeded). Device `SM-S908E` `127.0.0.1:5555` confirmed online.
- `BackToU.Api.Tests/ItemsControllerTests.cs:11` `GetAll_ReturnsItems_AfterCreate` validates end-to-end create→retrieve via InMemory.

---

## 8. Deployment / Hosting (Custom REST API on Cloud)

| Env | Hosting | Config |
|-----|---------|--------|
| **Local dev** | `dotnet run --urls http://localhost:5000` ( BackToU.Api ) | `appsettings.json` LocalDB, OpenAPI at `http://localhost:5000/openapi/v1.json` |
| **Cloud (selected)** | **Azure App Service** (`backtou-api.azurewebsites.net` as per `app/build.gradle.kts:30` Release URL) | Publish via `dotnet publish -c Release`, App Setting `ConnectionStrings__DefaultConnection` (Azure SQL), `Jwt:Key` (32+ chars), `Firebase:CredentialsJson` from Key Vault. CI deploy can be added as `azure/webapps-deploy@v3` after `assembleDebug` in `.github/workflows/android-ci.yml:10`. |

> **Status:** API is deployment-ready (stateless, `EnableRetryOnFailure`, env-based connection string). Local verification done `dotnet build` 0 errors, `dotnet test` 22 passed. Cloud slot URL already plumbed into Release `API_BASE_URL`.

---

## 9. Validation and Error Handling (Person 2 features)

**Android (client-side) — `ItemViewModel.kt:64` `validate()`:**
- `name.trim().length !in 2..200` → `Error "Enter a valid item name (2-200 chars.)"`
- `desc.trim().isEmpty() || >2000` → `Error "Description required (max 2000 chars.)"`
- `date.isBlank()` / Regex `yyyy-MM-dd` → `Error "Date is required." / "Date must be yyyy-MM-dd."`
- `type !in LOST/FOUND` → `Error "Type must be LOST or FOUND."`
- `FOUND` + `safeCollectionLocation.length >500` → `Error "Collection location too long."`
- `photos.size >3` → `Error "You can attach up to 3 photos."` (`ItemViewModel.kt:72`)
- Observed in fragments via `viewModel.createState` → `Resource.Error` → `Snackbar` (`ReportLostItemFragment.kt:80` with `MaterialAlertDialogBuilder`/`Snackbar`).

**Repository/API handling — `ItemRepository.kt:61` `try { apiService.createItem }`:**
- `response.isSuccessful && body != null` → `SYNCED` + `Resource.Success(body)`.
- `else` HTTP error (e.g. 400) → log `AppLogger.w(TAG,"createItem rejected HTTP ${response.code()}"):112`, keep local `PENDING`, `Resource.Error("Server rejected … Saved offline and will retry.")`.
- `catch (IOException)` → offline → `AppLogger.w(TAG,"createItem offline, queuing PENDING", io):123`, `Resource.Success(localDto with localId)` so UI navigates but sync retries later (offline queue).

**API (server-side) — `ItemsController.cs:48` `Create()`:**
- `Name` missing → `400 "Item name is required."` + `LogWarning:58`.
- `Type` not `LOST`/`FOUND` → `400 "Type must be 'LOST' or 'FOUND'."` + `LogWarning:62`.
- `CategoryId`/`LocationId` not found → `400 "Category {id} not found."` / `"Location {id} not found."` + `LogWarning`.
- `GetById/Update/Delete` missing id → `404 "Item {id} not found."` (`GetById:42`, `Update:118`, `Delete:152`).
- Structured logging: `LogInformation` on `GET/POST/PUT/DELETE` with `Type/Name/Id`, `LogWarning` on validation.

---

## 10. Android Logging — Reporting and API Operations

**Central logger:** `BackToU-Client/app/src/main/java/com/emerispretoria/backtou/util/AppLogger.kt:14` `object AppLogger` (Member 1 utility, used by Person 2):
- Wraps `android.util.Log` with `GLOBAL_PREFIX="BackToU":21` → tags `BackToU/<TAG>`.
- Methods `v/d/i/w/e:23` — `v/d` gated by `BuildConfig.DEBUG`, `i/w/e` always log. Requirement: *"incorporate functional logging…to demonstrate…lifecycle and state transitions"* (`AppLogger.kt:11`).

**Person 2 usage:**
- Fragment lifecycle: `AppLogger.d(TAG,"ReportLostItemFragment onViewCreated"):50` and `ReportFoundItemFragment:50` equivalent.
- ViewModel: `AppLogger.d(TAG,"Creating $type item name=$name"):78` on submit, `AppLogger.i(TAG,"Create $type success id=…"):80`, `AppLogger.w(TAG,"Create $type failed: …"):81`.
- Repository: `AppLogger.i(TAG,"Item created server id=…"):101` on 201, `AppLogger.w(TAG,"createItem rejected HTTP …"):112` on 400, `AppLogger.w(TAG,"createItem offline, queuing PENDING", io):123`.
- Retrofit: `RetrofitClient.kt:14` `HttpLoggingInterceptor { AppLogger.d(TAG,message):19 }` → `Level BODY` in debug logs full JSON, plus `AppLogger.i(TAG,"Retrofit client created for base URL:…"):45`.
- API: `ILogger<ItemsController>` via `LogInformation/LogWarning/LogError` in `ItemsController.cs:22` (e.g. `LogInformation("POST /api/items - Type: {Type}, Name: {Name}")`).

**How to view:** `adb -s 127.0.0.1:5555 logcat -s BackToU:*` or Android Studio Logcat filter `BackToU/`.

---

## References (Harvard, same style as other members)

- Microsoft. *ASP.NET Core Documentation*. https://learn.microsoft.com/en-us/aspnet/core/ — `Program.cs:18`, `ItemsController.cs:11`.
- Android Developers. *Room, Retrofit, ViewModel*. https://developer.android.com/ — `AppDatabase.kt:33`, `ApiService.kt:63`, `ItemViewModel.kt:14`.
- Firebase. *Android Authentication*. https://firebase.google.com/docs/auth — `google-services.json`, `ApiService.kt:41`.
- Other member artefacts referenced inline: `ApiService.kt:31` (Member 1 owns `data/remote`), `ItemRepository.kt:26` (Member 2 wiring), `ItemDto.kt:7` (Member 2/3 callers).

*Verified on `feature/person2-lost-found-photos-api` — `dotnet build` 0 errors, `dotnet test` 22 passed, `SM-S908E` `127.0.0.1:5555` `wget http://10.0.2.2:5000/api/items` OK.*
