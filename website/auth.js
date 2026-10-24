(function () {
  const USER_KEY = 'ecotech-signed-in-user';
  function readUser() {
    try { return JSON.parse(localStorage.getItem(USER_KEY)); } catch (error) { return null; }
  }
  function updateHeader() {
    if (!readUser()) return;
    document.querySelectorAll('.header-actions').forEach(function (actions) {
      const loginLink = actions.querySelector('a[href="login.html"]');
      const signupLink = actions.querySelector('a[href="signup.html"]');
      if (!loginLink && !signupLink) return;
      const accountLink = document.createElement('a');
      accountLink.className = 'account-icon'; accountLink.href = 'account.html';
      accountLink.setAttribute('aria-label', 'Account'); accountLink.title = 'Account';
      accountLink.innerHTML = '<span aria-hidden="true"></span>';
      actions.insertBefore(accountLink, loginLink || signupLink);
      if (loginLink) loginLink.remove(); if (signupLink) signupLink.remove();
    });
  }
  const logoutButton = document.getElementById('logout-button');
  if (logoutButton) logoutButton.addEventListener('click', function () {
    localStorage.removeItem(USER_KEY); window.location.href = 'index.html';
  });
  document.querySelectorAll('.auth-layout form').forEach(function (form) {
    form.addEventListener('submit', async function (event) {
      event.preventDefault();
      const emailInput = form.querySelector('input[name="email"]');
      const passwordInput = form.querySelector('input[name="password"]');
      const nameInput = form.querySelector('input[name="name"]');
      const confirmation = form.querySelector('input[name="confirm-password"]');
      const email = emailInput.value.trim().toLowerCase();
      const password = passwordInput.value;
      let message = form.querySelector('.auth-error');
      if (message) message.remove();
      function showError(text) {
        message = document.createElement('p'); message.className = 'form-note auth-error';
        message.setAttribute('role', 'alert'); message.textContent = text; form.prepend(message);
      }
      if (confirmation && password !== confirmation.value) { showError('Passwords do not match.'); return; }
      const endpoint = confirmation ? '/api/auth/signup' : '/api/auth/login';
      const payload = { email: email, password: password };
      if (confirmation) payload.name = nameInput.value.trim();
      const submit = form.querySelector('button[type="submit"]');
      if (submit) submit.disabled = true;
      try {
        const response = await fetch(endpoint, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(payload) });
        const data = await response.json();
        if (!response.ok) throw new Error(data.error || 'Could not sign in.');
        localStorage.setItem(USER_KEY, JSON.stringify(data.user));
        window.location.href = 'index.html';
      } catch (error) { showError(error.message || 'Could not connect to the server. Make sure the website server is running.'); }
      finally { if (submit) submit.disabled = false; }
    });
  });
  updateHeader();
})();
