# Hexagonal Architecture Refactoring

## Goal

The goal of the refactoring was to separate the application logic from technical details such as HTTP, CSV parsing, JDBC and Spring Data repositories.

## Inbound Ports

The application exposes its use cases through inbound ports:

- `ImportUseCase`
- `BuildingAddressImportUseCase`
- `DownloadUseCase`
- `AddressSearchUseCase`

These ports are used by the web controller instead of directly depending on concrete service classes.

## Outbound Ports

The application accesses external systems through outbound ports:

- `TownDirectoryPersistencePort`
- `BuildingAddressPersistencePort`
- `BuildingAddressBatchPersistencePort`
- `HttpDownloader`

These ports hide technical details like JPA repositories, JDBC batch inserts and HTTP downloads.

## Adapters

The adapters contain technical implementations:

- Web adapter: `ImportController`
- Persistence adapters: repository and JDBC based adapters
- HTTP adapter: `RestTemplateDownloader`
- File adapter: `CsvParserService`

## Dependency Inversion

Before the refactoring, services depended directly on repositories or JDBC classes.

After the refactoring, services depend on interfaces. The concrete implementations are provided by adapters.

Example:

```text
BuildingAddressImportService
    -> BuildingAddressBatchPersistencePort
    -> BuildingAddressBatchPersistenceAdapter
    -> JdbcTemplate

ImportController
    -> BuildingAddressImportUseCase
    -> BuildingAddressImportService
    -> BuildingAddressBatchPersistencePort
    -> BuildingAddressBatchPersistenceAdapter
    -> JdbcTemplate