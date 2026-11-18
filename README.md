# Eco-Tech

A marketplace for second-hand phones that shows how sustainable each one is.
Buyers can browse, filter and buy; sellers can list a phone and see its condition and eco score.

GCU Group 1 Project, by Himmat, Abdul, Ashton, Narcisse, Hamilton, Jack and Yusra.

**Built with:** Java 21, Spring Boot, Thymeleaf (HTML pages rendered by the server), MariaDB (through XAMPP), plain JDBC, BCrypt for passwords, JUnit and Mockito for tests, GitHub Actions for CI.

---

## Getting it running

### What you need
- Java 21 or newer (check with `java -version`)
- XAMPP with MySQL/MariaDB
- Git

### First time
1. Clone the repo and open the folder that has `pom.xml` in it.
2. Start **MySQL** in XAMPP and open http://localhost/phpmyadmin
3. Create a database called `phone_data`, open its **Import** tab and import `src/main/resources/sql/phone_data.sql`.
4. Run the app:
   - Windows (PowerShell / cmd): `.\mvnw.cmd spring-boot:run`
   - Git Bash / Mac / Linux: `./mvnw spring-boot:run`
5. Open http://localhost:8080 and stop it with Ctrl+C.

### Already have the database from before?
Run the migrations below once each, **in order**, in phpMyAdmin's SQL tab on the `phone_data` database.
They're safe to run more than once, so if you're not sure, run them.

| File (in `src/main/resources/sql/migrations/`) | What it does |
|---|---|
| `001_cleanup_and_images.sql` | Removes the old website's leftover columns and tables, and adds `phone_model.image_url` |
| `002_phone_images.sql` | Removes empty seed phone models and fills in a photo for every model |

**Every phone shows the same picture?** You haven't run `002`.
**Error "Unknown column pm.image_url"?** You haven't run `001`.

### Using a different database login
The connection details aren't in `application.properties`. `DBManager` reads them from environment variables, and the defaults match XAMPP:

| Variable | Default |
|---|---|
| `ECOTECH_DB_URL` | `jdbc:mariadb://localhost:3306/phone_data` |
| `ECOTECH_DB_USER` | `root` |
| `ECOTECH_DB_PASSWORD` | *(empty)* |

---

## What works
- **Browse** at `/listings`: search, brand, max price, sort (newest, price, eco score), and the **Refine results** filters (condition, minimum eco score, minimum battery health, storage)
- **Product page**: price, condition, the eco score and how it adds up, and the phone's specs
- **Accounts**: sign up, log in, log out, and an account page with your listings
- **Selling**: list a phone, remove your own listing
- **Buying**: Buy now, then a checkout form and an order confirmation. The phone is marked as sold; no payment is taken and no order is saved.
- **Validation**: bad form input shows a message next to the field; bad URLs give a "bad request" page
- Bidding has been removed.

---

## Testing

### Unit tests
```
./mvnw test
```
They're in `src/test/java/...` and cover the controllers and services. They use `FakeDb` in place of the real database, so they run in seconds without XAMPP.

### CI (GitHub Actions)
`.github/workflows/ci.yml` runs on every pull request and every push to `main`. It:
1. Starts a fresh MariaDB, imports `phone_data.sql` and runs every migration
2. Builds the project and runs all the unit tests
3. Starts the site against that database and checks the main pages load, including browse with search, sort and filters, and a product page

A red cross on a PR means something broke. Click **Details** to see which step failed.

### Manual test checklist
1. **Browse and search:** open `/listings`, search by brand and max price, and only matching phones show.
2. **Filters:** tick a condition, set eco, battery and storage, then **Apply filters**. Results match, and the choices stay selected. **Clear all** resets them.
3. **Product page:** open a phone. Price, condition, eco score breakdown and specs are shown.
4. **Sign up:** create an account. You land on the account page, and the header shows your initial and Log out.
5. **Selling:** list a phone. You're taken to it, and it appears on the browse page.
6. **Second user:** in a private window, sign up as someone else.
7. **Buying:** as the second user, Buy now, then fill in checkout. An order confirmed page shows with a reference.
8. **Sold status:** reload the listing and the seller's account page. It shows as sold.
9. **Log in and out:** log out and back in. A wrong password shows "Wrong email or password".
10. **Login protection:** while logged out, `/account` and `/listings/new` send you to the login page.
11. **Removing a listing:** click Remove, and it disappears from your account page.
12. **Database:** after adding a listing, check it's in `phone_listing` in phpMyAdmin.

---

## How we work (please read before pushing)

1. **Start from the latest main:** `git checkout main`, then `git pull origin main`
2. **Make a branch for each feature or fix:** `git checkout -b short-name`
3. **Commit in small steps** with messages that say what changed
4. **Push and open a pull request** into `main` (`git push -u origin short-name`). Fill in the PR template.
5. **Get it reviewed:** at least **one other team member must approve** it. Don't merge your own PR without a review.
6. **Merge when CI is green.** Then delete the branch.

`main` is protected, so you can't push to it directly. That's on purpose.

If you're changing the database, add a new numbered file in `sql/migrations/` (e.g. `003_...sql`), make it safe to run twice (`IF EXISTS` / `IF NOT EXISTS`), add it to the table above, and tell the group.

---

## Code layout

```
src/main/java/com/eco_tech/eco_tech_e_commerce_site/
  controller/   the URLs: what each page receives and which template it shows
  service/      the logic and the SQL
  model/        plain data classes (Listing, PhoneModel, User, ...)
  database/     DBManager: opens connections and runs queries
src/main/resources/
  templates/    the HTML pages (Thymeleaf); header and footer are in templates/fragments
  static/css/   style.css (lower-case "css": Linux and CI are case-sensitive)
  static/images/phones/   phone photos
  sql/          phone_data.sql and migrations/
src/test/java/  unit tests
```

### Editing the HTML
- Change the header and footer in `templates/fragments`, not on each page.
- **Don't rename form input names.** The Java reads them:

| Form | Input names |
|---|---|
| login | `email`, `password` |
| signup | `displayName`, `email`, `password`, `confirmPassword` |
| sell | `modelId`, `storageGb`, `colour`, `gradeId`, `battery`, `price`, `notes` |
| checkout | `listingId`, `firstName`, `lastName`, `address`, `town`, `postcode`, `email` |
| browse | `keyword`, `brand`, `maxPrice`, `sort`, `grade`, `minEco`, `minBattery`, `storage` |

- If you add a column or table, tell the group so the Java can be updated, and add a migration.
- Don't run `DBManager`'s `main()`: it adds and deletes test rows.

### Phone images
The photos are in `src/main/resources/static/images/phones/` (source: GSMArena). Each phone model's `image_url` points at one of them.
