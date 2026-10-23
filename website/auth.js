(function () {
  const USER_KEY = "ecotech-signed-in-user";
  const ACCOUNT_KEY = "ecotech-account";
  const ACCOUNTS_KEY = "ecotech-registered-users";

  function readAccounts() {
    try {
      const accounts = JSON.parse(localStorage.getItem(ACCOUNTS_KEY));
      return Array.isArray(accounts) ? accounts : [];
    } catch (error) {
      return [];
    }
  }

  function readUser() {
    try {
      return JSON.parse(localStorage.getItem(USER_KEY));
    } catch (error) {
      return null;
    }
  }

  function updateHeader() {
    if (!readUser()) return;

    document.querySelectorAll(".header-actions").forEach(function (actions) {
      const loginLink = actions.querySelector('a[href="login.html"]');
      const signupLink = actions.querySelector('a[href="signup.html"]');
      if (!loginLink && !signupLink) return;

      const accountLink = document.createElement("a");
      accountLink.className = "account-icon";
      accountLink.href = "account.html";
      accountLink.setAttribute("aria-label", "Account");
      accountLink.title = "Account";
      accountLink.innerHTML = '<span aria-hidden="true"></span>';

      const firstLink = loginLink || signupLink;
      actions.insertBefore(accountLink, firstLink);
      if (loginLink) loginLink.remove();
      if (signupLink) signupLink.remove();
    });
  }

  function saveSignedInUser(name, email) {
    const user = { name: name, email: email };
    localStorage.setItem(USER_KEY, JSON.stringify(user));

    let account = {};
    try {
      account = JSON.parse(localStorage.getItem(ACCOUNT_KEY)) || {};
    } catch (error) {}
    account.name = name;
    account.email = email;
    account.memberSince = account.memberSince || new Date().toLocaleDateString("en-GB", { month: "long", year: "numeric" });
    localStorage.setItem(ACCOUNT_KEY, JSON.stringify(account));
  }

  function showFormError(form, text) {
    let message = form.querySelector(".auth-error");
    if (!message) {
      message = document.createElement("p");
      message.className = "form-note auth-error";
      message.setAttribute("role", "alert");
      form.prepend(message);
    }
    message.textContent = text;
  }

  const logoutButton = document.getElementById("logout-button");
  if (logoutButton) {
    logoutButton.addEventListener("click", function () {
      localStorage.removeItem(USER_KEY);
      window.location.href = "index.html";
    });
  }

  document.querySelectorAll(".auth-layout form").forEach(function (form) {
    form.querySelectorAll('input[name="email"], input[name="password"], input[name="confirm-password"]').forEach(function (input) {
      input.addEventListener("input", function () {
        input.setCustomValidity("");
      });
    });

    form.addEventListener("submit", function (event) {
      event.preventDefault();
      const emailInput = form.querySelector('input[name="email"]');
      const email = emailInput.value.trim();
      const normalizedEmail = email.toLowerCase();
      const nameInput = form.querySelector('input[name="name"]');
      const name = nameInput ? nameInput.value.trim() : email.split("@")[0];
      const password = form.querySelector('input[name="password"]');
      const confirmation = form.querySelector('input[name="confirm-password"]');
      const errorMessage = form.querySelector(".auth-error");

      emailInput.setCustomValidity("");
      password.setCustomValidity("");
      if (errorMessage) errorMessage.remove();

      if (confirmation) {
        if (password.value !== confirmation.value) {
          confirmation.setCustomValidity("Passwords do not match.");
          confirmation.reportValidity();
          return;
        }

        const accounts = readAccounts();
        if (accounts.some(function (account) { return account.email === normalizedEmail; })) {
          emailInput.setCustomValidity("An account with this email already exists.");
          emailInput.reportValidity();
          return;
        }

        const account = {
          name: name,
          email: normalizedEmail,
          password: password.value,
          memberSince: new Date().toLocaleDateString("en-GB", { month: "long", year: "numeric" })
        };
        accounts.push(account);
        localStorage.setItem(ACCOUNTS_KEY, JSON.stringify(accounts));
        saveSignedInUser(account.name, account.email);
      } else {
        const account = readAccounts().find(function (savedAccount) {
          return savedAccount.email === normalizedEmail && savedAccount.password === password.value;
        });

        if (!account) {
          showFormError(form, "No matching account found. Check your details or create an account.");
          return;
        }
        saveSignedInUser(account.name, account.email);
      }

      window.location.href = "index.html";
    });
  });

  updateHeader();
})();
