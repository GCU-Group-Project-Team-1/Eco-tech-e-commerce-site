# Eco tech-e-commerce-site
GCU Group1 Project web app

# By Himmat, Abdul, Ashton, Narcisse, Hamilton ,Jack, Yusra
# By Himmat, Abdul, Ashton, Narcisse, Hamilton ,Jack, Yusra




##Running backend:
WHAT YOU NEED
- Java 21 or newer (check with: java -version)
- XAMPP with MySQL/MariaDB running
- The phone_data database imported (the .sql files are in the repo's sql folder) [say which file]

RUN IT
1. git checkout Java-Backend   (then git pull)
2. Start MySQL in XAMPP
3. In a terminal, in java/eco-tech-e-commerce-site:
     .\mvnw.cmd spring-boot:run
4. Open http://localhost:8080
   Stop it with Ctrl+C.

DATABASE SETTINGS
It connects to jdbc:mariadb://localhost:3306/phone_data as root with no password.
If yours is different, set these in the terminal before running:
     $env:ECOTECH_DB_URL = "jdbc:mariadb://localhost:3306/yourdbname"
     $env:ECOTECH_DB_USER = "root"
     $env:ECOTECH_DB_PASSWORD = "yourpassword"

TESTING
- Users already in the sql file can't log in (their passwords aren't hashed the same way).
  Sign up for a new account instead.
- Use a private window for a second user.

WHAT WORKS
Browse and search, product page, sign up / log in / log out, selling a phone,
buy now (marks the phone as sold, no payment or order saved), account page.
Bidding is removed.

EDITING THE HTML
- Pages are in src/main/resources/templates, css in src/main/resources/static/css
- The header and footer live in templates/fragments. Change them there, not per page.
- don't rename form input names, the Java reads them:
    login: email, password
    signup: displayName, email, password, confirmPassword
    sell: modelId, storageGb, colour, gradeId, battery, price, notes
    checkout: listingId, firstName, lastName, address, town, postcode, email
    browse search: keyword, brand, maxPrice
- If you add a column or table, tell me so I can update the Java.

CODE LAYOUT (src/main/java/.../eco_tech_e_commerce_site)
controller/ = the URLs, service/ = the logic and SQL, model/ = data classes,
database/DBManager = database access.
Don't run DBManager's main(), it adds and deletes test rows.
