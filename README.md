# Eco tech-e-commerce-site
GCU Group1 Project web app

# By Himmat, Abdul, Ashton, Narcisse, Hamilton ,Jack, Yusra




##Running backend:
WHAT YOU NEED
- Java 21 or newer (check with: java -version)
- XAMPP with MySQL/MariaDB running
- The phone_data database imported from src/main/resources/sql/phone_data.sql
- Already imported an older copy? Also run src/main/resources/sql/migrations/001_cleanup_and_images.sql once
  (removes the old website's leftover columns/tables and adds phone_model.image_url)

RUN IT
1. git checkout Java-Backend   (then git pull)
2. Start MySQL in XAMPP
3. In a terminal, in the project folder (where pom.xml is):
     .\mvnw.cmd spring-boot:run
4. Open http://localhost:8080
   Stop it with Ctrl+C.



TESTING
1. Browse and search. I  Opened `/listings` and searched by brand and by max price. Only the matching phones showed up.
2. Product page. I Opened a phone from the browse page. It showed the price, condition score, sustainability score (with how it adds up) and the phone's specs.
3. Sign up. I Created a new account. It took me to my account page, and the header showed my initial and a Log out link.
4. Selling. I Listed a phone using the sell form. It took me to the new listing, and it appeared on the browse page.
5. Second user. I In a private window, signed up as a different user to get a separate login.
6. Buying. I As the second user, opened the listing, clicked Buy now and confirmed. I got an order confirmed page with a reference number.
7. Sold status. I Reloaded the listing and checked the seller's account page. The phone showed as sold.
8. Log out and back in. I Logged out, then logged back in with the same details. A wrong password gave "Wrong email or password".
9. Login protection. While logged out, tried `/account` and `/listings/new`. Both sent me to the login page.
10. Removing a listing. I Clicked Remove on one of my listings, and it disappeared from my account page.
11. Checking DB: I added a listing and checked it saved to the database

- Use a private window for a second user.

WHAT WORKS
Browse and search, product page, sign up / log in / log out, selling a phone,
buy now (marks the phone as sold, no payment or order saved), account page.
Bidding is removed.

EDITING THE HTML
- Pages are in src/main/resources/templates, css in src/main/resources/static/CSS
- The header and footer live in templates/fragments. Change them there, not per page.
- don't rename form input names, the Java reads them:
    login: email, password
    signup: displayName, email, password, confirmPassword
    sell: modelId, storageGb, colour, gradeId, battery, price, notes
    checkout: listingId, firstName, lastName, address, town, postcode, email
    browse search: keyword, brand, maxPrice
- If you add a column or table, tell me so I can update the Java.

PHONE IMAGES
  The files are in src/main/resources/static/CSS/phone_images/ (WebConfig maps /images/phones/ to that folder).Browse and product pages show it,
and fall back to the placeholder photo when it's empty.

CODE LAYOUT (src/main/java/.../eco_tech_e_commerce_site)
controller/ = the URLs, service/ = the logic and SQL, model/ = data classes,
database/DBManager = database access.
Don't run DBManager's main(), it adds and deletes test rows.
