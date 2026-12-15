# Petsy: Pet Shop Management (Android, Java, SQLite)

Mobile Application Development Lab project (TE7863). Phase 1 covers splash, login, pet inventory and pet detail. Phase 2 adds customers, sales and billing, PDF receipts and notifications. Phase 3 adds the dashboard, reports and backup.

## Design
Palette A, "Teal and coral": teal header, light aqua background, coral-orange accents. The UI is static; there are no custom animations.

## Phase 1 features
- Splash screen, then login (SQLite `users` table, admin and staff roles)
- Pet inventory: add, edit, delete, search by name, filter by category (SQLite `pets` table)
- Pet detail screen; only admins can delete
- Screens connected with explicit Intents that pass the pet id, username and role

## Phase 2 features
- Customers: add, edit, delete (admin only) and a purchase history per customer
- Sales and billing: pick a customer and pets, set discount % and GST %, choose Cash, UPI or Card; sold pets are marked Sold
- Invoice screen and a one-page PDF receipt that can be shared (PdfDocument and FileProvider)
- Notifications: low stock (2 or fewer unsold pets in a category) and pets that are not vaccinated; Android 13+ asks for permission
- Shared bottom bar: Pets, Sales, Customers (Dashboard is Phase 3)

## Phase 3 features
- Dashboard: sales today, this month, total revenue and pets in stock; a sales bar chart (daily, weekly, monthly), top categories by revenue and stock by category. The charts are drawn with Canvas, with no chart library and no animation.
- Reports: sales as CSV, sales as a multi-page PDF, and inventory as CSV, for today, the last 7 days, this month or all time. Files go to the share sheet, so you choose where to save them.
- Backup and restore (admin only): save the database file to any location you pick, and restore it later. Restoring replaces all data and closes the app.
- Database version 3 stores the pet category on each sold item, which powers the category chart. Older databases upgrade automatically.

## Lab syllabus mapping
| Exp | Topic | Where |
|---|---|---|
| 3 | Android Studio setup | this project |
| 5 | Form input and greeting | `LoginActivity`, `AddEditPetActivity` (greeting in `MainActivity`) |
| 6 | Passing values between activities | `Keys` and Intent extras |
| 7 | Intents and layouts | all `activity_*.xml` and `item_pet.xml` |
| 8 | Notifications | `NotificationHelper` |
| 9 | SQLite (v2: customers, sales, sale items) | `PetDBHelper` |

## Run it
1. Open this folder in Android Studio (Hedgehog or newer) and let Gradle sync. If asked, accept Gradle 8.2.
2. Run on an emulator or device with Android 7.0 (API 24) or newer.
3. Demo logins: `admin` / `admin123` (can delete pets) and `staff` / `staff123`.

## Roadmap
- Ideas for later: customer photos, barcode scan, appointments, wishlist
