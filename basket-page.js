const list = document.getElementById("basket-list");
const emptyBox = document.getElementById("empty-basket");
const content = document.getElementById("basket-content");
const select = document.getElementById("delivery");

Object.keys(DELIVERY).forEach(function (key) {
  const option = document.createElement("option");
  option.value = key;
  option.textContent = DELIVERY[key].label + " · " + money(DELIVERY[key].price);
  select.appendChild(option);
});
select.value = getDelivery();

select.addEventListener("change", function () {
  setDelivery(select.value);
  render();
});

function render() {
  const phones = getBasketPhones();

  if (!phones.length) {
    emptyBox.classList.remove("hidden");
    content.classList.add("hidden");
    return;
  }
  emptyBox.classList.add("hidden");
  content.classList.remove("hidden");

  list.innerHTML = phones.map(function (p) {
    return '<div class="summary-row">' +
      "<span><strong>" + p.name + '</strong><br><span class="muted">Condition ' + p.condition + " · Eco " + p.eco + "</span></span>" +
      "<span><strong>" + money(p.price) + '</strong> <button class="button button-small remove" type="button" data-id="' + p.id + '">Remove</button></span>' +
      "</div>";
  }).join("");

  // Attach a click handler to every Remove button we just drew
  list.querySelectorAll(".remove").forEach(function (btn) {
    btn.addEventListener("click", function () {
      removeFromBasket(Number(btn.dataset.id));
      render();
    });
  });

  const t = calcTotals();
  document.getElementById("subtotal").textContent = money(t.subtotal);
  document.getElementById("protection").textContent = money(t.protection);
  document.getElementById("delivery-cost").textContent = money(t.delivery);
  document.getElementById("total").textContent = money(t.total);
}

render();