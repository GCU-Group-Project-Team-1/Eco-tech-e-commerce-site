Eco tech-e-commerce-site

GCU Group1 Project web app

By Himmat, Abdul, Ashton, Narcisse, Hamilton ,Jack, Yusra

##Running backend: WHAT YOU NEED

HEAD


##Running backend:
WHAT YOU NEED
- Java 21 or newer (check with: java -version)
- XAMPP with MySQL/MariaDB running
- Flyway creates the database and runs the migrations

DATABASE (Flyway)
- Flyway records what it has run in the flyway_schema_history table, so everything only runs once
- on first migration of flyway, local test accounts and listings might be deleted
- to change the database add a new file with the next corresponding number (eg V4__orders.sql)
- test dont run flyway, so running mvn test doesnt change the database
- To turn it off: spring.flyway.enabled=false in application.properties.
- if the app stops with "column count of mysql.proc is wrong, XAMPPs mariaDB needs to be updated.

Java 21 or newer (check with: java -version)
XAMPP with MySQL/MariaDB running
The phone_data database imported from src/main/resources/sql/phone_data.sql
Already imported an older copy? Also run src/main/resources/sql/migrations/001_cleanup_and_images.sql once (removes the old website's leftover columns/tables and adds phone_model.image_url)
44e98cae14e9f390f1221e40a202ec89ee6ef836

RUN IT
1. git checkout main (then git pull)
2. Start MySQL in XAMPP
3. In a terminal, in the project folder (where pom.xml is):
     .\mvnw.cmd spring-boot:run
4. Open http://localhost:8080
   Stop it with Ctrl+C.


git checkout Java-Backend (then git pull)
Start MySQL in XAMPP
In a terminal, in the project folder (where pom.xml is): .\mvnw.cmd spring-boot:run
Open http://localhost:8080 Stop it with Ctrl+C.

TESTING

Browse and search. I Opened /listings and searched by brand and by max price. Only the matching phones showed up.
Product page. I Opened a phone from the browse page. It showed the price, condition score, sustainability score (with how it adds up) and the phone's specs.
Sign up. I Created a new account. It took me to my account page, and the header showed my initial and a Log out link.
Selling. I Listed a phone using the sell form. It took me to the new listing, and it appeared on the browse page.
Second user. I In a private window, signed up as a different user to get a separate login.
Buying. I As the second user, opened the listing, clicked Buy now and confirmed. I got an order confirmed page with a reference number.
Sold status. I Reloaded the listing and checked the seller's account page. The phone showed as sold.
Log out and back in. I Logged out, then logged back in with the same details. A wrong password gave "Wrong email or password".
Login protection. While logged out, tried /account and /listings/new. Both sent me to the login page.
Removing a listing. I Clicked Remove on one of my listings, and it disappeared from my account page.
Checking DB: I added a listing and checked it saved to the database
Use a private window for a second user.

WHAT WORKS Browse and search, product page, sign up / log in / log out, selling a phone, buy now with Stripe (test mode): pays on Stripe's page, saves an order, then marks the phone as sold. Account page. Bidding is removed.

EDITING THE HTML

Pages are in src/main/resources/templates, css in src/main/resources/static/CSS
The header and footer live in templates/fragments. Change them there, not per page.
don't rename form input names, the Java reads them: login: email, password signup: displayName, email, password, confirmPassword sell: modelId, storageGb, colour, gradeId, battery, price, notes checkout: listingId, firstName, lastName, address, town, postcode, email browse search: keyword, brand, maxPrice
If you add a column or table, tell me so I can update the Java.

HEAD
CODE LAYOUT (src/main/java/.../eco_tech_e_commerce_site)
controller/ = the URLs, service/ = the logic and SQL, model/ = data classes,
database/DBManager = database access.
Don't run DBManager's main(), it adds and deletes test rows.

SELL FORM DATA
- storage sizes and referance prices: Kaggle's "Phones 2024" dataset (processed_data2.csv), the same dataset as the phone specs
- storage sizes are the ones each phone appears with in the dataset (as a 2024 dataset, some storage options may be missing, hence the other option)
- referance price: is the lowest amazon uk price for that phone and storage size in the dataset
- where amazonUK doesnt have a price, a median is taken of other shops prices
- a storage size that isnt in the dataset (other option) uses the phones nearest listed size as referance for max price
- The dataset's prices are in US dollars. price_gbp is derived: price_usd x 0.783, the IRS 2024 yearly average
  exchange rate (pounds per US dollar): https://www.irs.gov/individuals/international-taxpayers/yearly-average-currency-exchange-rates
- Sellers who ask more than 90% of the reference price get a warning they can tick past. It isn't a hard limit.

PHONE IMAGES The files are in src/main/resources/static/images/phones Browse and product pages show it.

CODE LAYOUT (src/main/java/.../eco_tech_e_commerce_site) controller/ = the URLs, service/ = the logic and SQL, model/ = data classes, database/DBManager = database access. Don't run DBManager's main(), it adds and deletes test rows.

PAYMENTS (STRIPE TEST MODE)

The orders table is created automatically by Flyway (src/main/resources/db/migration/V4__orders.sql).
Get a free test key at stripe.com (Developers > API keys, test mode / sandbox, starts sk_test_).
Set it in the SAME terminal you start the site from, never in a file: PowerShell: $env:STRIPE_SECRET_KEY="sk_test_..." then: .\mvnw.cmd spring-boot:run
Test card: 4242 4242 4242 4242, any future expiry, any 3 digits.
Flow: Buy now > checkout form (POST /checkout/stripe) > Stripe's page > /checkout/success. The phone is only marked sold once Stripe confirms the payment, and an order row is saved.
Webhook (optional backup if the buyer closes the page): install the Stripe CLI, run stripe listen --forward-to localhost:8080/stripe/webhook then set the whsec_... it prints as STRIPE_WEBHOOK_SECRET and restart the site.
Fees (buyer protection, delivery) are defined once, in PaymentService.
Checkout form boxes have maxlength matching the orders table columns, and the server checks them too.
