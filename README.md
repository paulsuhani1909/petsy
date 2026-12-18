# Petsy: Pet Shop Management (Android, Java, SQLite)

Mobile Application Development Lab project (TE7863). Phase 1 covers splash, login, pet inventory and pet detail. Phase 2 adds customers, sales and billing, PDF receipts and notifications. Phase 3 adds the dashboard, reports and backup. Phase 4 adds a customer version, appointments, wishlist, reservations and QR tags. Phase 5 adds stock, suppliers, health records, photos and staff management.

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

## Phase 4 features (customer version and extras)
- Three roles in one app: admin, staff and customer. Customers sign up themselves (Create an account on the login screen) and see their own screens: Browse, Wishlist, Bookings and Account.
- Customers browse available pets, save a wishlist, request a reservation, book grooming, vet check-up or boarding appointments, and see their order history and invoices.
- Staff get a Requests tab: approve or reject reservations (an approved reservation holds the pet for that customer) and confirm, complete or cancel appointments.
- Appointment reminders: a notification one hour before the appointment (or in about a minute if it is sooner, which makes it easy to test).
- QR pet tags: every pet has a QR code on its detail screen (staff view). The Scan button on the staff and customer screens opens the pet from its tag.
- Database version 4 adds wishlist, reservations and appointments tables; older databases upgrade automatically.
- Everything is stored in the same on-phone SQLite database. A customer on a different phone would need an online backend, which is not part of this project.

## Phase 5 features
- Pet photos: choose a picture when adding or editing a pet. It is shrunk and stored inside the database, so backups include it. Photos show on the pet list and detail screens.
- Sort pets by newest, price, age or name, and filter the staff list by available, sold or reserved. Customers can sort too.
- Accessories and food stock (Dashboard, then Accessories and food stock): add, edit and delete products, add stock, and a low-stock alert. Products can be sold in the New sale screen with a quantity stepper; stock goes down automatically and they appear on the invoice and in the category chart as Accessories.
- Suppliers and purchases: keep supplier details and record purchases; a purchase adds to the product's stock.
- Pet health records: a vaccination, medication and check-up timeline for each pet (staff view). A follow-up date triggers a Health follow-ups notification a week ahead, and a vaccination record marks the pet as vaccinated.
- Staff accounts (admin only): add staff or admin accounts, reset passwords, delete accounts (never the one you are signed in with, and always at least one admin).
- Daily sales summary notification at 8 pm, scheduled whenever staff open the app.
- Approved reservations are held for 3 days, then released automatically.
- Accessories stock can be exported as CSV from Reports and backup.
- Database version 5 adds photos, products, suppliers, purchases and health records; older databases upgrade automatically.

## Demo logins
`admin` / `admin123`, `staff` / `staff123`, `customer` / `customer123`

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
