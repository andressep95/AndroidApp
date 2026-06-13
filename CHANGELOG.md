# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/).

## [Unreleased]

### [15cfee2] — 2026-06-12

**feat(printer): print compact entry ticket on vehicle registration**

> what: Builds a formatted receipt via TuuHaulmerPrinterImpl using SDK native API with reduced font and line spacing
> why: Operators need a physical proof-of-entry with vehicle, operator, org, and pricing data
> breaking: false

#### Added

- `app/src/main/java/com/example/androidapp/data/printer/EntryReceiptBuilder.kt`

#### Changed

- `app/src/main/java/com/example/androidapp/data/printer/EscPosBuilder.kt`
- `app/src/main/java/com/example/androidapp/data/printer/TuuHaulmerPrinterImpl.kt`
- `app/src/main/java/com/example/androidapp/presentation/operation/OperationViewModel.kt`

---

### [ed72a5e] — 2026-06-12

**feat(data): add Organization/Branch hierarchy and DB migration 4→5**

> what: Adds Organization and Branch entities, DAOs, and Room migration; wires branchId into Session, UserEntity, and auth layer
> why: Entry tickets need company name, RUT, address, and branch info; supports multi-branch org structure
> breaking: false

#### Added

- `app/schemas/com.example.androidapp.data.local.db.AppDatabase/5.json`
- `app/src/main/java/com/example/androidapp/data/local/dao/BranchDao.kt`
- `app/src/main/java/com/example/androidapp/data/local/dao/OrganizationDao.kt`
- `app/src/main/java/com/example/androidapp/data/local/entity/BranchEntity.kt`
- `app/src/main/java/com/example/androidapp/data/local/entity/OrganizationEntity.kt`
- `app/src/main/java/com/example/androidapp/data/repository/OrganizationRepositoryImpl.kt`
- `app/src/main/java/com/example/androidapp/domain/model/Branch.kt`
- `app/src/main/java/com/example/androidapp/domain/model/Organization.kt`
- `app/src/main/java/com/example/androidapp/domain/repository/OrganizationRepository.kt`
- `images/beda-ticket.jpeg`
- `images/ticket.jpeg`
- `images/ticket2.jpeg`

#### Changed

- `app/src/main/java/com/example/androidapp/App.kt`
- `app/src/main/java/com/example/androidapp/MainActivity.kt`
- `app/src/main/java/com/example/androidapp/data/auth/LocalAuthRepositoryImpl.kt`
- `app/src/main/java/com/example/androidapp/data/auth/SessionStore.kt`
- `app/src/main/java/com/example/androidapp/data/local/db/AppDatabase.kt`
- `app/src/main/java/com/example/androidapp/data/local/entity/UserEntity.kt`
- `app/src/main/java/com/example/androidapp/domain/model/Session.kt`
- `app/src/main/java/com/example/androidapp/presentation/navigation/AppNavigation.kt`

---
