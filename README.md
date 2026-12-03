
# Eco-Tech E-Commerce Site

**GCU Group 1 Project Web Application**

Developed by: Himmat, Abdul, Ashton, Narcisse, Hamilton, Jack and Yusra.

## Project Overview

Eco-Tech is an e-commerce website designed for buying and selling second-hand and refurbished smartphones. The project aims to promote sustainability by encouraging users to reuse electronic devices rather than purchasing new ones.

The website allows users to browse available phones, search and filter listings, view product information, create accounts, sell phones and complete purchases.

## Main Features

- Browse available second-hand and refurbished smartphones.
- Search for phones using keywords.
- Filter listings by brand and maximum price.
- Sort listings by price and other available options.
- View phone specifications, condition and sustainability information.
- Register, log in and manage user accounts.
- Create phone listings and remove unwanted listings.
- Purchase phones using Stripe in test mode.
- View order confirmations and sold listings.

## Technologies Used

- **Java 21 or newer** – Backend development.
- **Spring Boot** – Web application framework.
- **HTML and CSS** – Website structure and styling.
- **Thymeleaf** – Dynamic HTML templates.
- **MySQL/MariaDB** – Database management.
- **XAMPP** – Running the local database.
- **Flyway** – Managing database migrations.
- **Maven** – Building and running the application.
- **Stripe** – Payment processing in test mode.
- **GitHub** – Version control and collaboration.

## Requirements

- Java JDK 21 or newer
- XAMPP 8.2.x (includes MariaDB 10.4)
- web browser
- internet connection (first run for maven dependencies)

## Running the Application

1. Clone or download the repository (see **Submitted Version** above).
2. Open the XAMPP Control Panel and click **Start** next to **MySQL**.
3. For payments, put the `.env` file supplied with our submission in the project folder (next to `pom.xml`). See **Stripe Payments** below. Everything else works without it.
4. Open a terminal in the project folder (the one containing `pom.xml`) and run:

   Windows (PowerShell or Command Prompt):
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
   macOS / Linux:
   ```bash
   chmod +x mvnw
   ./mvnw spring-boot:run
   ```
   The first run takes a few minutes while libraries download. The site is ready when the terminal shows `Started EcoTechECommerceSiteApplication`.
   
6. Open http://localhost:8080 in your browser.
7. To stop the site, press `Ctrl + C` in the terminal.

To run the automated tests instead: `.\mvnw.cmd test` (Windows) or `./mvnw test` (macOS/Linux). The tests don't need the database or the internet once the libraries are downloaded.

## Test Login Details

These accounts are created automatically with the sample data. They all use the password **`Password123!`**

- `alex.morgan@example.com`, Alex Morgan, Personal, listings: 2, 6 (draft)
- `jamie.reid@example.com`, Jamie Reid, Personal, listings: 1, 7, 8 (sold)
- `shop@example.com`, Green Phones Ltd, Business, listings: 3, 4, 5
- `admin@example.com`, Eco-Tech Admin, Personal, listings: none

You can't buy your own listing, so to test buying, log in as Alex Morgan and buy listing 1 (iPhone, £329), for example. You can also sign up for a new account.

## Database Setup

The application uses MySQL/MariaDB and Flyway for database migrations.

Flyway manages database changes and records completed migrations in the `flyway_schema_history` table. This prevents the same migration from being applied repeatedly.

If the site fails to start with "column count of mysql.proc is wrong" run the following:
- Windows: `C:\xampp\mysql\bin\mysql_upgrade.exe -u root`
- Linux: `sudo /opt/lampp/bin/mysql_upgrade -u root`
- macOS: `sudo /Applications/XAMPP/xamppfiles/bin/mysql_upgrade -u root`

### Important Database Notes

- Start MySQL/MariaDB through XAMPP before running the application.
- Flyway handles database migrations automatically when enabled.
- Initial migrations may affect existing local test accounts and listings. Back up any important local data first.
- New database changes should be added as numbered migration files instead of modifying migrations that have already been applied.
- Flyway is disabled during tests so that running Maven tests does not modify the database.
- Flyway can be disabled by setting `spring.flyway.enabled=false` in `application.properties`.
- If the application reports that the column count of `mysql.proc` is incorrect, the XAMPP MariaDB installation may need updating.

Older versions of the project used a manual database import from `src/main/resources/sql/phone_data.sql` and a cleanup migration. Check the current Flyway configuration before using those older instructions.

## Website Testing

The following areas should be tested to check that the website functions correctly.

### Browsing and Searching

Open `/listings` and check that searching, brand filtering, maximum-price filtering and sorting return the expected phones.

### Product Details

Open a phone listing and check that its price, condition, specifications and sustainability information are displayed correctly.

### User Registration and Login

Create a user account, log in and log out. Check that invalid login details produce an appropriate error message.

### Selling a Phone

Use the selling form to create a phone listing. Confirm that the listing appears on the browse page and is saved in the database.

### Buying a Phone

Log in as a test account that doesn't own the phone (see Test Login Details), buy it and pay with the Stripe test card below. Check that the order confirmation appears and the listing is shown as sold.

### Account Protection

While logged out, try accessing `/account` and `/listings/new`. These pages should redirect unauthenticated users to the login page.

### Removing Listings

Remove one of your own listings and check that it no longer appears among your active listings.

These are testing procedures, not a claim that every test has been completed successfully.

## Stripe Payments (Test Mode)

The website integrates Stripe for testing payment functionality.

The orders table is managed through the Flyway migration:

`src/main/resources/db/migration/V4__orders.sql`

### Stripe Setup

**For markers:** a `.env` file containing our Stripe test key shall be supplied with the submission. Copy it into the project folder next to `pom.xml`, named exactly `.env`. If it was downloaded as `stripe.env` or `.env.txt`, rename it. Then start the site as normal.

**For the team:** the same `.env` file you should already have. `.env` is in `.gitignore`, so it is never committed.

Without a `.env`, the whole site still works except paying, which shows "Payments aren't set up on this computer yet".

The key is a Stripe sandbox (test mode) key, so no real money can be taken. Setting `STRIPE_SECRET_KEY` as an environment variable also works, and takes priority over `.env`.

### Payment Process

1. The buyer selects **Buy now**.
2. The buyer completes the checkout form.
3. The application redirects the buyer to Stripe's payment page.
4. Stripe processes the test payment.
5. After successful confirmation, an order is recorded and the phone is marked as sold.

A Stripe test card can be used during development:

- Card number: `4242 4242 4242 4242`
- Expiry: Any valid future date.
- CVC: Any three digits.

### Optional Stripe Webhook

For webhook testing, the Stripe CLI can forward events to the application:

```bash
stripe listen --forward-to localhost:8080/stripe/webhook
```

The webhook signing secret printed by the CLI can be configured as `STRIPE_WEBHOOK_SECRET`.

The webhook provides an additional way to confirm payments if a buyer closes the payment page before returning to the website.

## Project Structure

### Backend

The Java application code is located under:

`src/main/java/`

Important packages include:

- `controller/` – Handles requests and application routes.
- `service/` – Contains application logic and database queries.
- `model/` – Contains data classes.
- `database/` – Handles database access.

**Important:** Do not run `DBManager`'s `main()` method unnecessarily because it may add or delete test database records.

### Frontend

HTML templates are stored in:

`src/main/resources/templates/`

CSS files are stored in:

`src/main/resources/static/CSS/`

Phone images are stored in:

`src/main/resources/static/images/phones/`

Shared elements such as the header and footer are stored in the templates' `fragments/` directory.

When editing forms, avoid changing input field names without updating the corresponding Java code.

## Selling Form and Reference Prices

The selling form uses information from the Kaggle **Phones 2024** dataset, including `processed_data2.csv`.

- Phone models and storage sizes are based on the dataset.
- Some storage options may be missing, so an Other option is provided.
- Reference prices are based on available retailer information.
- Amazon UK prices are used where available, with alternative retailer prices used when necessary.
- For storage sizes not included in the dataset, the nearest listed storage size may be used as a reference.

The dataset's prices are in US dollars. The project's reference conversion uses:

`price_gbp = price_usd × 0.783`

This is based on the 2024 annual average exchange rate used by the project.

Reference: https://www.irs.gov/individuals/international-taxpayers/yearly-average-currency-exchange-rates

Sellers entering a price above 90% of the reference price receive a warning. This is not a strict price limit.

## Notes for Contributors

- Work on a separate GitHub branch when making changes.
- Keep your branch updated with `main`.
- Use clear commit messages.
- Create pull requests for team review.
- Test changes before merging whenever possible.
- Do not commit passwords, API keys or other sensitive information.
- Communicate database changes to teammates so migrations and backend code remain consistent.

## Project Purpose

Eco-Tech combines online shopping with sustainability awareness. By making second-hand and refurbished phones easier to buy and sell, the website aims to encourage device reuse and help reduce electronic waste.
