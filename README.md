# Terrain Rental API

Spring Boot REST API for renting football fields (terrains), with MySQL persistence.

## Requirements

- Java 21+
- Gradle 8+ (wrapper included)
- MySQL 8+

## Database setup

1. Make sure **MySQL is running** on port `3306`.
2. Copy the example local config and set your MySQL password:

```bash
cp application-local.properties.example src/main/resources/application-local.properties
```

Edit `src/main/resources/application-local.properties`:

```properties
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

This file is **gitignored**, so your password will not be pushed to GitHub.

Alternatively, pass credentials when starting the app:

```bash
export DB_PASSWORD=your_mysql_password
./gradlew bootRun
```

## Raw SQL files

The project uses explicit SQL scripts instead of Hibernate auto-creating tables:

| File | Purpose |
|------|---------|
| `src/main/resources/db/schema.sql` | `CREATE TABLE` for all models |
| `src/main/resources/db/data.sql` | Sample `INSERT` seed data |
| `sql/terrain_rental.sql` | Full script for manual MySQL setup |

Run manually in MySQL:

```bash
mysql -u root -p < sql/terrain_rental.sql
```

On app startup, Spring Boot runs `schema.sql` and `data.sql` automatically.

## Run locally

```bash
./gradlew bootRun
```

## Run tests

Tests use an in-memory H2 database:

```bash
./gradlew test
```

## API endpoints

- `GET/POST/PUT/DELETE /api/terrains`
- `GET/POST/DELETE /api/terrain-images`
- `GET/POST/PUT/DELETE /api/bookings`
- `GET/POST/PUT/DELETE /api/payments`
- `GET/POST/PUT/DELETE /api/reviews`
- `GET/POST/DELETE /api/favorites`

## Models

- Terrain
- TerrainImage
- Booking
- Payment
- Review
- Favorite

Each model includes Spring Data JPA repositories, REST controllers, and sample seed data on startup.
