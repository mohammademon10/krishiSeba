# Changelog

All notable changes to the KrishiSheba project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - 2026-03-17

### Added
- **Complete Feature Ecosystem**: Implemented End-to-end Equipment Rental workflows between Farmers and Retailers.
- **Security implementation**: Fully stateless JWT authentication integrated with robust Spring Security contexts and BCrypt password encryption.
- **Global Error Handling**: Standardized all API HTTP outputs using uniform `ApiResponse` class wrappers with explicit exception traps for 400, 401, 403, 404, and 500s.
- **Flyway Migrations**: Added robust Postgres/H2 schema migrations.
- **Docker Deployment**: Complete container orchestration via `docker-compose.yml` and unified `Dockerfile`.
- **Swagger Documentation**: Bound Springdoc OpenAPI generating interactive endpoints over `/swagger-ui.html`.
- **Bucket4j**: Configured Rate-limiting against public endpoint DDOS vulnerability patterns.
- **Admin Endpoints**: Introduced `/api/admin/stats` querying real-time system metrics mapping total users, equipment logs, and active rentals.

### Changed
- Standardized CORS structures globally ensuring endpoints successfully bridge Frontend integration without HTTP 500 crashes.
- Tuned `application.yml` segregating implicit `prod` and `dev` environments scaling Hikari connection pools for PostgreSQL.

### Fixed
- Fixed critical `LazyInitializationException` causing 500 crashes during Jackson Entity -> DTO mapping operations across `imageUrls`.
- Fixed multiple Controller conflicts caused by mismatched `@CrossOrigin` annotations.
