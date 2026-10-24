const message = document.getElementById("account-message");
let account = null;

// Stops text from being read as HTML
function esc(text) {
  return String(text).replace(/[&<>"']/g, function (c) {
    return { "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c];
  });
}

function say(text, type) {
  message.textContent = text;
  message.className = "form-note " + type;
}

function formatDate(iso) {
  return new Date(iso).toLocaleDateString("en-GB", { day: "numeric", month: "short", year: "numeric" });
}

function timeLeft(iso) {
  const ms = new Date(iso) - Date.now();
  if (ms <= 0) return "Ended";
  const d = Math.floor(ms / 86400000);
  const h = Math.floor((ms % 86400000) / 3600000);
  const m = Math.floor((ms % 3600000) / 60000);
  if (d > 0) return d + "d " + h + "h";
  if (h > 0) return h + "h " + m + "m";
  return m + "m";
}

/* ---------- Account details ---------- */
function renderDetails() {
  document.getElementById("detail-name").textContent = account.name;
  document.getElementById("detail-email").textContent = account.email;
  document.getElementById("detail-since").textContent = account.memberSince;
  document.getElementById("account-initials").textContent = account.name
    .split(" ").filter(Boolean).map(function (w) { return w[0]; }).slice(0, 2).join("").toUpperCase();
}

const view = document.getElementById("details-view");
const form = document.getElementById("details-form");

document.getElementById("edit-details").addEventListener("click", function () {
  document.getElementById("edit-name").value = account.name;
  document.getElementById("edit-email").value = account.email;
  document.getElementById("name-error").textContent = "";
  document.getElementById("email-error").textContent = "";
  view.classList.add("hidden");
  form.classList.remove("hidden");
});

document.getElementById("cancel-edit").addEventListener("click", function () {
  form.classList.add("hidden");
  view.classList.remove("hidden");
});

form.addEventListener("submit", async function (event) {
  event.preventDefault();
  const name = document.getElementById("edit-name").value.trim();
  const email = document.getElementById("edit-email").value.trim();
  const nameError = name ? "" : "Enter your name.";
  const emailError = /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email) ? "" : "Enter a valid email address.";
  document.getElementById("name-error").textContent = nameError;
  document.getElementById("email-error").textContent = emailError;
  if (nameError || emailError) return;

  try {
    account = await updateAccount({ name: name, email: email });
    try {
      const signedIn = JSON.parse(localStorage.getItem("ecotech-signed-in-user")) || {};
      signedIn.name = account.name;
      signedIn.email = account.email;
      localStorage.setItem("ecotech-signed-in-user", JSON.stringify(signedIn));
    } catch (e) {}
    renderDetails();
    form.classList.add("hidden");
    view.classList.remove("hidden");
    say("Your details have been saved.", "success");
  } catch (e) {
    say("We could not save your details. Please try again.", "error");
  }
});

/* ---------- Listings ---------- */
async function renderListings() {
  const listings = await getListings();
  const body = document.getElementById("listings-body");

  if (!listings.length) {
    body.innerHTML = '<tr><td colspan="5">You have no listings yet. <a class="quiet-link" href="sell.html">List a phone</a></td></tr>';
    return;
  }

  body.innerHTML = listings.map(function (l) {
    const live = l.status === "Live";
    return "<tr>" +
      "<td>" + esc(l.phone) + "</td>" +
      '<td><span class="' + (live ? "status-live" : "") + '">' + esc(l.status) + "</span></td>" +
      "<td>" + (l.views || "—") + "</td>" +
      "<td>" + money(l.price) + "</td>" +
      '<td><div class="table-actions">' +
      '<button class="button button-small toggle" type="button" data-id="' + l.id + '" data-live="' + live + '">' + (live ? "Unpublish" : "Publish") + "</button>" +
      '<button class="button button-small remove" type="button" data-id="' + l.id + '">Remove</button>' +
      "</div></td></tr>";
  }).join("");

  body.querySelectorAll(".toggle").forEach(function (btn) {
    btn.addEventListener("click", async function () {
      const goingLive = btn.dataset.live !== "true";
      await setListingStatus(btn.dataset.id, goingLive ? "Live" : "Draft");
      say(goingLive ? "Listing published." : "Listing unpublished.", "success");
      renderListings();
    });
  });

  body.querySelectorAll(".remove").forEach(function (btn) {
    btn.addEventListener("click", async function () {
      await deleteListing(btn.dataset.id);
      say("Listing removed.", "success");
      renderListings();
    });
  });
}

/* ---------- Bids ---------- */
async function renderBids() {
  const bids = await getBids();
  const body = document.getElementById("bids-body");

  if (!bids.length) {
    body.innerHTML = '<tr><td colspan="5">You have not placed any bids yet. <a class="quiet-link" href="browse.html">Browse phones</a></td></tr>';
    return;
  }

  body.innerHTML = bids.map(function (b) {
    const left = timeLeft(b.endsAt);
    let status;
    if (left === "Ended") {
      status = b.yourBid >= b.currentBid ? "Won" : "Lost";
    } else {
      status = b.yourBid >= b.currentBid ? "Winning" : "Outbid";
    }
    const good = status === "Winning" || status === "Won";
    return "<tr>" +
      "<td>" + esc(b.phone) + "</td>" +
      "<td>" + money(b.yourBid) + "</td>" +
      "<td>" + money(b.currentBid) + "</td>" +
      '<td><span class="' + (good ? "status-live" : "status-out") + '">' + status + "</span></td>" +
      "<td>" + left + "</td></tr>";
  }).join("");
}

/* ---------- Orders ---------- */
async function renderOrders() {
  const orders = await getOrders();
  const body = document.getElementById("orders-body");

  if (!orders.length) {
    body.innerHTML = '<tr><td colspan="4">You have no orders yet. <a class="quiet-link" href="browse.html">Browse phones</a></td></tr>';
    return;
  }

  body.innerHTML = orders.map(function (o) {
    return "<tr>" +
      "<td>" + esc(o.id) + "</td>" +
      "<td>" + esc(o.item) + "</td>" +
      "<td>" + formatDate(o.date) + "</td>" +
      "<td>" + money(o.total) + "</td></tr>";
  }).join("");
}

/* ---------- Highlight the section you are looking at ---------- */
const navLinks = document.querySelectorAll(".account-nav a");

function setActive(id) {
  navLinks.forEach(function (link) {
    link.classList.toggle("active", link.getAttribute("href") === "#" + id);
  });
}

navLinks.forEach(function (link) {
  link.addEventListener("click", function () {
    setActive(link.getAttribute("href").slice(1));
  });
});

const observer = new IntersectionObserver(function (entries) {
  entries.forEach(function (entry) {
    if (entry.isIntersecting) setActive(entry.target.id);
  });
}, { rootMargin: "-20% 0px -70% 0px" });

document.querySelectorAll("#listings, #bids, #orders, #details").forEach(function (section) {
  observer.observe(section);
});

/* ---------- Start ---------- */
async function init() {
  try {
    account = await getAccount();
    renderDetails();
    await Promise.all([renderListings(), renderBids(), renderOrders()]);
  } catch (e) {
    say("Something went wrong loading your account. Please refresh the page.", "error");
  }
}

init();
setInterval(renderBids, 60000);   // keeps the "ends in" times up to date
