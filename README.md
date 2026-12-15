# Paw Haven: Pet Shop Management (Android, Java, SQLite)

Mobile Application Development Lab project (TE7863). Phase 1 covers the splash, login, pet inventory and pet detail screens.

## Design
Palette A, "Teal and coral": teal header, light aqua background, coral-orange accents. The UI is static; there are no custom animations.

## Phase 1 features
- Splash screen, then login (SQLite `users` table, admin and staff roles)
- Pet inventory: add, edit, delete, search by name, filter by category (SQLite `pets` table)
- Pet detail screen; only admins can delete
- Screens connected with explicit Intents that pass the pet id, username and role

## Lab syllabus mapping
| Exp | Topic | Where |
|---|---|---|
| 3 | Android Studio setup | this project |
| 5 | Form input and greeting | `LoginActivity`, `AddEditPetActivity` (greeting in `MainActivity`) |
| 6 | Passing values between activities | `Keys` and Intent extras |
| 7 | Intents and layouts | all `activity_*.xml` and `item_pet.xml` |
| 9 | SQLite | `PetDBHelper` |
| 8 | Notifications | planned for Phase 2 |

## Run it
1. Open this folder in Android Studio (Hedgehog or newer) and let Gradle sync. If asked, accept Gradle 8.2.
2. Run on an emulator or device with Android 7.0 (API 24) or newer.
3. Demo logins: `admin` / `admin123` (can delete pets) and `staff` / `staff123`.

## Roadmap
- Phase 2: customers, billing, low-stock and vaccination notifications
- Phase 3: dashboard charts, reports, backup and restore
