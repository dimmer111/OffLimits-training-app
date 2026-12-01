# Off Limits – backend (Spring Boot + MySQL)

Java 17+, Maven, MySQL 5.7+ / MariaDB. A frontend a `src/main/resources/static` mappában van,
a backend ugyanazon a porton szolgálja ki, ezért nincs CORS-gond.

## Projektstruktúra

```
src/main/java/hu/offlimits
├── config        SecurityConfig (CORS, BCrypt, interceptor), DataSeeder
├── controller    Auth / Exercise / Workout / SharedPlan / Admin / Contact
├── dto
│   ├── request   RegisterRequest, LoginRequest, FinishWorkoutRequest, ...
│   └── response  UserResponse, WorkoutDataResponse, SharedPlanResponse, ErrorResponse, ...
├── exception     ApiException (+ BadRequest/Unauthorized/Forbidden/ResourceNotFound/EmailAlreadyExists), GlobalExceptionHandler
├── model         User, Admin, Exercise, WorkoutLog, SharedPlan, ... + enumok (Role, Level, Goal, Category, WeekDay)
├── repository    JdbcTemplate-es repository-k (User, Admin, Exercise, Plan, WorkoutLog, SharedPlan, ContactMessage)
├── security      TokenService, AuthInterceptor, CurrentUser, SecurityUtils
├── service       AuthService, UserService, ExerciseService, WorkoutService, SharedPlanService, ContactService
└── Application
```

Réteg-sorrend: controller -> service -> repository -> MySQL.

## Indítás (IntelliJ)

1. **Adatbázis**: phpMyAdmin -> Importálás -> `database/fitness.sql`, utána az `fitness` adatbázison
   futtasd le egyszer a `database/migration.sql` fájlt (SQL fül).
2. **IntelliJ**: File -> Open -> a projekt mappa (pom.xml) -> "Trust project". Várd meg a Maven letöltést.
   A Project SDK legyen Java 17 vagy újabb (File -> Project Structure).
3. **Beállítás**: `src/main/resources/application.properties` – ha nem root/jelszó nélküli a MySQL-ed,
   írd át a `spring.datasource.username/password` sorokat.
4. **Futtatás**: nyisd meg az `OffLimitsApplication` osztályt és nyomd meg a zöld Run gombot.
5. Böngésző: <http://localhost:8080>

Első indításkor a Seeder létrehozza:
- admin: `admin@offlimits.hu` / `Admin123!`  (jelszót érdemes cserélni a Profil oldalon)
- demo felhasználó: `csanad@example.com` / `Csanad123!`

(`app.seed=false`-sal kikapcsolható.)

Ha a frontendet az IntelliJ beépített szerveréről (localhost:63342) nyitod meg, az is működik:
az `api.js` ilyenkor a `http://localhost:8080` backendet hívja.

## API

Minden végpont `/api/...`, a bejelentkezés után kapott tokent `Authorization: Bearer <token>` fejlécben kell küldeni.
Hiba esetén: `{"error": "üzenet"}`.

| Végpont | Leírás |
|---|---|
| POST /api/auth/register, /login | regisztráció / belépés -> `{token, user}` |
| GET /api/auth/me | aktuális felhasználó |
| PUT /api/auth/profile | név, cél, szint |
| POST /api/auth/change-password | jelszócsere |
| GET /api/exercises | gyakorlattár (150 gyakorlat + saját egyéni) |
| GET /api/data | heti terv + napló + rekordok |
| POST/PUT/DELETE /api/plan/exercises[/{id}] | heti terv szerkesztése |
| POST /api/workouts/finish, DELETE /api/workouts/{id}, POST /api/workouts/demo | napló |
| GET/POST /api/shared, PUT .../{id}/rating, POST .../{id}/comments, DELETE | közösség |
| POST /api/messages | kapcsolat űrlap |
| GET/PUT/DELETE /api/admin/users, /api/admin/messages | admin panel |

## Mit módosít a migration.sql

- `users`: `is_active` (admin letiltás), `last_login_at`
- `exercises`: `created_by` (egyéni gyakorlatok)
- `workout_plan_exercises`: `day_of_week`, `weight`
- `workout_logs`: `day_of_week`
- új táblák: `shared_plans`, `shared_plan_exercises`, `shared_plan_ratings`, `shared_plan_comments`, `contact_messages`

## Tudnivalók

- Az admin az `admins` táblából jön, a belépő űrlap közös. Az admin nem tud edzést naplózni, tervet megosztani,
  értékelni vagy kommentelni (csak moderálni: törölhet tervet/kommentet).
- Admin által törölt felhasználó véglegesen törlődik (a terve, naplója CASCADE-del).
- A felhasználónév (`users.username`) az e-mail első feléből generálódik, mert a frontend nem kér ilyet.
- A `progress` tábla és a `user_fitness` magasság/testsúly mezői nincsenek használatban, mert a frontendnek nincs hozzájuk felülete.
- A gyakorlatok magyar nevűek (az adatbázisból jönnek), a "How to" ablakban a DB leírása látszik, "Common mistakes" nincs.
