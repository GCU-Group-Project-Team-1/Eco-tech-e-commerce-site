const BASKET_KEY = "ecotech-basket";
const DELIVERY_KEY = "ecotech-delivery";
const BUYER_PROTECTION = 4.95;
const DELIVERY = {
  standard: { label: "Standard delivery", price: 3.5 },
  eco: { label: "Low-carbon delivery", price: 4.5 }
};

function money(n) {
  return "£" + n.toFixed(2);
}

function getBasket() {
  try {
    const saved = JSON.parse(localStorage.getItem(BASKET_KEY));
    return Array.isArray(saved) ? saved.map(Number) : [];
  } catch (e) {
    return [];
  }
}

function removeFromBasket(id) {
  const target = Number(id);
  saveBasket(getBasket().filter(function (x) { return x !== target; }));
}

function saveBasket(ids) {
  localStorage.setItem(BASKET_KEY, JSON.stringify(ids));
  updateBasketCount();
}

function findPhone(id) {
  return PHONES.find(function (p) { return p.id === Number(id); });
}

function addToBasket(id) {
  const basket = getBasket();
  if (basket.includes(id)) return false;   // each phone is one-off stock
  basket.push(id);
  saveBasket(basket);
  return true;
}

function removeFromBasket(id) {
  saveBasket(getBasket().filter(function (x) { return x !== id; }));
}

function clearBasket() {
  saveBasket([]);
}

function getBasketPhones() {
  return getBasket().map(findPhone).filter(Boolean);
}

function getDelivery() {
  const key = localStorage.getItem(DELIVERY_KEY);
  return DELIVERY[key] ? key : "standard";
}

function setDelivery(key) {
  localStorage.setItem(DELIVERY_KEY, key);
}

function calcTotals() {
  const phones = getBasketPhones();
  const subtotal = phones.reduce(function (sum, p) { return sum + p.price; }, 0);
  const protection = phones.length ? BUYER_PROTECTION : 0;
  const delivery = phones.length ? DELIVERY[getDelivery()].price : 0;
  return { subtotal: subtotal, protection: protection, delivery: delivery, total: subtotal + protection + delivery };
}

function updateBasketCount() {
  document.querySelectorAll(".basket-count").forEach(function (el) {
    el.textContent = getBasket().length;
  });
}

document.addEventListener("DOMContentLoaded", updateBasketCount);
