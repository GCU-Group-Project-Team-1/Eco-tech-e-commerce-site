const emptyBox = document.getElementById("empty-checkout");
const content = document.getElementById("checkout-content");
const form = document.getElementById("checkout-form");
const orderSummary = document.getElementById("order-summary");

const rules = {
  "first-name": function (v) { return v ? "" : "Enter your first name."; },
  "last-name": function (v) { return v ? "" : "Enter your last name."; },
  "address": function (v) { return v ? "" : "Enter your address."; },
  "town": function (v) { return v ? "" : "Enter your town or city."; },
  "postcode": function (v) {
    return /^[A-Za-z]{1,2}\d[A-Za-z\d]?\s*\d[A-Za-z]{2}$/.test(v) ? "" : "Enter a valid UK postcode, for example EH1 1AA.";
  },
  "email": function (v) {
    return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(v) ? "" : "Enter a valid email address.";
  }
};

renderSummary();

orderSummary.addEventListener("click", function (event) {
  const button = event.target.closest(".remove");
  if (!button) return;
  removeFromBasket(Number(button.dataset.id));
  renderSummary();
});

function row(label, value) {
  return '<div class="summary-row"><span>' + label + "</span><span>" + value + "</span></div>";
}

function renderSummary() {
  const phones = getBasketPhones();
  if (!phones.length) {
    emptyBox.classList.remove("hidden");
    content.classList.add("hidden");
    return;
  }
  emptyBox.classList.add("hidden");
  content.classList.remove("hidden");

  const t = calcTotals();
  let html = phones.map(function (p) {
    return '<div class="summary-row"><span>' + p.name + '</span><span><strong>' + money(p.price) + '</strong> <button class="button button-small remove" type="button" data-id="' + p.id + '">Remove</button></span></div>';
  }).join("");
  html += row("Buyer protection", money(t.protection));
  html += row(DELIVERY[getDelivery()].label, money(t.delivery));
  html += '<div class="summary-row summary-total"><span>Total</span><span>' + money(t.total) + "</span></div>";
  document.getElementById("order-summary").innerHTML = html;
}

form.addEventListener("submit", function (event) {
  event.preventDefault();
  let firstBad = null;

  Object.keys(rules).forEach(function (id) {
    const input = document.getElementById(id);
    const message = rules[id](input.value.trim());
    input.closest(".field").querySelector(".field-error").textContent = message;
    if (message && !firstBad) firstBad = input;
  });

  if (firstBad) {
    firstBad.focus();
    return;
  }
  completeOrder();
});

// This simulates a successful payment. Replace it with the PayPal result later.
async function completeOrder() {
  const phones = getBasketPhones();
  const t = calcTotals();
  const count = phones.length;
  const orderNumber = "#EC-" + Math.floor(1000 + Math.random() * 9000);
  const firstName = document.getElementById("first-name").value.trim();

  document.getElementById("conf-title").textContent = "Thanks, " + firstName + ". It's yours.";
  document.getElementById("conf-order").innerHTML =
    "Order <strong>" + orderNumber + "</strong> · " + count + (count === 1 ? " item" : " items") + " · " + money(t.total);

  document.getElementById("delivery-section").classList.add("hidden");
  document.getElementById("confirmation").classList.remove("hidden");
  document.getElementById("step-confirm").classList.add("current");
addOrder({ id: orderNumber, item: phones.map(function (p) { return p.name; }).join(", "), date: new Date().toISOString(), total: t.total });
  clearBasket();
}
