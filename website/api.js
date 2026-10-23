// Front-end data layer. It uses localStorage for now.
// When the Java backend is ready, replace the inside of each function with a fetch()
// call to the endpoint named in the comment above it. The pages don't need to change.

const KEYS = {
  account: "ecotech-account",
  listings: "ecotech-listings",
  bids: "ecotech-bids",
  orders: "ecotech-orders"
};

// Reads saved data. If nothing is saved yet, saves the sample data and returns that.
function readStore(key, fallback) {
  try {
    const saved = JSON.parse(localStorage.getItem(key));
    if (saved !== null) return saved;
  } catch (e) {}
  localStorage.setItem(key, JSON.stringify(fallback));
  return fallback;
}

function writeStore(key, value) {
  localStorage.setItem(key, JSON.stringify(value));
}

function hoursFromNow(hours) {
  return new Date(Date.now() + hours * 3600000).toISOString();
}

// GET /api/account
async function getAccount() {
  return readStore(KEYS.account, { name: "Alex Morgan", email: "alex@example.com", memberSince: "July 2026" });
}

// PUT /api/account
async function updateAccount(details) {
  const account = await getAccount();
  const updated = Object.assign({}, account, { name: details.name, email: details.email });
  writeStore(KEYS.account, updated);
  return updated;
}

// GET /api/listings
async function getListings() {
  return readStore(KEYS.listings, [
    { id: 1, phone: "iPhone 12 · 64GB", status: "Live", views: 38, price: 198 },
    { id: 2, phone: "Pixel 6a · 128GB", status: "Draft", views: 0, price: 145 }
  ]);
}

// DELETE /api/listings/{id}
async function deleteListing(id) {
  const left = (await getListings()).filter(function (l) { return l.id !== Number(id); });
  writeStore(KEYS.listings, left);
}

// PATCH /api/listings/{id}
async function setListingStatus(id, status) {
  const listings = await getListings();
  listings.forEach(function (l) { if (l.id === Number(id)) l.status = status; });
  writeStore(KEYS.listings, listings);
}

// GET /api/bids
async function getBids() {
  return readStore(KEYS.bids, [
    { id: 1, phone: "Google Pixel 7", yourBid: 252, currentBid: 245, endsAt: hoursFromNow(30) },
    { id: 2, phone: "iPhone 12 mini", yourBid: 171, currentBid: 178, endsAt: hoursFromNow(4) }
  ]);
}

// GET /api/orders
async function getOrders() {
  return readStore(KEYS.orders, [
    { id: "#SS-1048", item: "iPhone SE · 2022", date: "2026-09-12", total: 184.95 },
    { id: "#SS-0973", item: "USB-C cable", date: "2026-07-28", total: 8.5 }
  ]);
}

// POST /api/orders
async function addOrder(order) {
  const orders = await getOrders();
  orders.unshift(order);
  writeStore(KEYS.orders, orders);
}
