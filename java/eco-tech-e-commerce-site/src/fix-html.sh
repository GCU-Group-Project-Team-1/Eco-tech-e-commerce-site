#!/bin/sh
# Fixes every mechanical thing in the teammates' HTML in one go.
# Run INSIDE src/main/resources/templates:
#     cd src/main/resources/templates
#     sh /path/to/fix-html.sh
# Safe to run more than once.
for f in *.html; do
  # 1. delete the stray ">" lines left behind by hand-editing the CSS link
  sed -i '/^[[:space:]]*>[[:space:]]*$/d' "$f"

  # 2. CSS link: works in a browser preview AND when Spring runs
  sed -i 's#<link rel="stylesheet" href="style.css">#<link rel="stylesheet" href="../static/css/style.css" th:href="@{/css/style.css}">#' "$f"

  # 3. let the IDE understand th: attributes (only if not already there)
  grep -q 'xmlns:th' "$f" || sed -i '0,/<html lang="en">/s##<html lang="en" xmlns:th="http://www.thymeleaf.org">#' "$f"

  # 4. page links -> Spring routes
  sed -i \
    -e 's#href="index.html"#href="/"#g' \
    -e 's#href="browse.html"#href="/listings"#g' \
    -e 's#href="product.html"#href="/listings"#g' \
    -e 's#href="sell.html"#href="/listings/new"#g' \
    -e 's#href="checkout.html"#href="/checkout"#g' \
    -e 's#href="account.html#href="/account#g' \
    -e 's#href="impact.html"#href="/impact"#g' \
    -e 's#href="about.html"#href="/about"#g' \
    -e 's#href="help.html"#href="/help"#g' \
    -e 's#href="login.html"#href="/login"#g' \
    -e 's#href="signup.html"#href="/signup"#g' \
    "$f"

  # 5. links written inside the account page's JavaScript
  sed -i \
    -e 's#"sell.html?edit="#"/listings/new?edit="#' \
    -e 's#link.href = "login.html"#link.href = "/login"#' \
    "$f"
done
echo "Done. Now check with: git diff"
