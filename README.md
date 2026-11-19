Eco tech-e-commerce-site

GCU Group1 Project web app

By Himmat, Abdul, Ashton, Narcisse, Hamilton ,Jack, Yusra

##Running backend: WHAT YOU NEED

Java 21 or newer (check with: java -version)
XAMPP with MySQL/MariaDB running
The phone_data database imported from src/main/resources/sql/phone_data.sql
Already imported an older copy? Also run src/main/resources/sql/migrations/001_cleanup_and_images.sql once (removes the old website's leftover columns/tables and adds phone_model.image_url)

RUN IT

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

PHONE IMAGES The files are in src/main/resources/static/images/phones Browse and product pages show it.

CODE LAYOUT (src/main/java/.../eco_tech_e_commerce_site) controller/ = the URLs, service/ = the logic and SQL, model/ = data classes, database/DBManager = database access. Don't run DBManager's main(), it adds and deletes test rows.

PAYMENTS (STRIPE TEST MODE)

One-off: run src/main/resources/sql/migrations/003_orders.sql on phone_data (adds the orders table).
Get a free test key at stripe.com (Developers > API keys, test mode / sandbox, starts sk_test_).
Set it in the SAME terminal you start the site from, never in a file: PowerShell: $env:STRIPE_SECRET_KEY="sk_test_..." then: .\mvnw.cmd spring-boot:run
Test card: 4242 4242 4242 4242, any future expiry, any 3 digits.
Flow: Buy now > checkout form (POST /checkout/stripe) > Stripe's page > /checkout/success. The phone is only marked sold once Stripe confirms the payment, and an order row is saved.
Webhook (optional backup if the buyer closes the page): install the Stripe CLI, run stripe listen --forward-to localhost:8080/stripe/webhook then set the whsec_... it prints as STRIPE_WEBHOOK_SECRET and restart the site.
Fees (buyer protection, delivery) are defined once, in PaymentService.
Checkout form boxes have maxlength matching the orders table columns, and the server checks them too.