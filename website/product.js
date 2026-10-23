const params = new URLSearchParams(window.location.search);
const phone = findPhone(params.get("id") || 1);
const main = document.getElementById("product-main");

function setMessage(el, text, type) {
  el.textContent = text;
  el.className = "form-note " + type;
}

if (!phone) {
  main.innerHTML = '<p>Sorry, we could not find that phone. <a class="quiet-link" href="browse.html">Back to browse</a></p>';
} else {
  showPhone();
}

function showPhone() {
  document.title = phone.name + " | Eco-Tech";

  // Gallery: clicking a thumbnail swaps it with the main photo
  const gallery = document.getElementById("gallery");
  gallery.innerHTML = phone.photos.map(function (src, i) {
    return '<img src="' + src + '" alt="' + phone.name + ' photo ' + (i + 1) + '">';
  }).join("");
  const images = gallery.querySelectorAll("img");
  images.forEach(function (thumb, i) {
    if (i === 0) return;
    thumb.addEventListener("click", function () {
      const big = images[0];
      const oldSrc = big.src, oldAlt = big.alt;
      big.src = thumb.src; big.alt = thumb.alt;
      thumb.src = oldSrc; thumb.alt = oldAlt;
    });
  });

  // Details
  document.getElementById("seller").textContent = "Listed by " + phone.seller + " · " + phone.location;
  document.getElementById("product-title").innerHTML = phone.model + "<br><em>" + phone.detail + "</em>";
  document.getElementById("meta").textContent = phone.meta;
  document.getElementById("condition-score").innerHTML = phone.condition + '<span class="muted">/100</span>';
  document.getElementById("condition-label").textContent = "Condition score · " + phone.conditionLabel;
  document.getElementById("eco-score").innerHTML = phone.eco + '<span class="muted">/100</span>';
  document.getElementById("description").textContent = phone.description;

  document.getElementById("supply-body").innerHTML = phone.origins.map(function (o) {
    return "<tr><td>" + o.part + "</td><td>" + o.country + "</td><td>" + o.data + "</td></tr>";
  }).join("");
  document.getElementById("distance").textContent =
    "Approx. " + phone.km.toLocaleString("en-GB") + " km travelled from assembly to seller, estimated from known manufacturing locations.";

  updatePriceLine();
  setupBasketButtons();
  if (phone.auction) {
    setupBidding();
  } else {
    document.getElementById("bid-form").classList.add("hidden");
  }
}

function updatePriceLine() {
  const line = document.getElementById("price-line");
  if (phone.buyNow) {
    let html = "<strong>" + money(phone.price) + '</strong> <span class="muted">Buy now</span>';
    if (phone.auction) html += ' <span class="muted">or place a bid from ' + money(phone.auction.minBid) + "</span>";
    line.innerHTML = html;
  } else {
    line.innerHTML = "<strong>" + money(phone.auction.currentBid) + '</strong> <span class="muted">Current bid · ' + phone.auction.bids + " bids</span>";
  }
}

function setupBasketButtons() {
  const addBtn = document.getElementById("add-basket");
  const buyBtn = document.getElementById("buy-now");
  const msg = document.getElementById("basket-message");

  if (!phone.buyNow) {
    addBtn.classList.add("hidden");
    buyBtn.classList.add("hidden");
    return;
  }

  buyBtn.textContent = "Buy now · " + money(phone.price);

  function refreshAddButton() {
    const inBasket = getBasket().includes(phone.id);
    addBtn.textContent = inBasket ? "In your basket" : "Add to basket";
    addBtn.disabled = inBasket;
  }
  refreshAddButton();

  addBtn.addEventListener("click", function () {
    if (addToBasket(phone.id)) {
      setMessage(msg, "Added to your basket.", "success");
    } else {
      setMessage(msg, "This phone is already in your basket.", "error");
    }
    refreshAddButton();
  });

  buyBtn.addEventListener("click", function () {
    addToBasket(phone.id);
    window.location.href = "checkout.html";
  });
}

function setupBidding() {
  const auction = phone.auction;
  const form = document.getElementById("bid-form");
  const input = document.getElementById("bid-amount");
  const bidBtn = document.getElementById("bid-button");
  const msg = document.getElementById("bid-message");
  const countdown = document.getElementById("countdown");

  function nextMinimum() {
    return auction.bids > 0 ? auction.currentBid + 1 : auction.minBid;
  }
  input.value = nextMinimum();

  form.addEventListener("submit", function (event) {
    event.preventDefault();
    const amount = Number(input.value);
    const min = nextMinimum();
    if (!input.value || isNaN(amount) || amount < min) {
      setMessage(msg, "Your bid must be at least " + money(min) + ".", "error");
      return;
    }
    auction.currentBid = amount;
    auction.bids += 1;
    input.value = nextMinimum();
    updatePriceLine();
    setMessage(msg, "Bid placed: " + money(amount) + ". You are the highest bidder.", "success");
  });

  function tick() {
    const ms = auction.endsAt - Date.now();
    if (ms <= 0) {
      countdown.textContent = "Auction ended";
      bidBtn.disabled = true;
      input.disabled = true;
      clearInterval(timer);
      return;
    }
    const d = Math.floor(ms / 86400000);
    const h = Math.floor((ms % 86400000) / 3600000);
    const m = Math.floor((ms % 3600000) / 60000);
    const s = Math.floor((ms % 60000) / 1000);
    countdown.textContent = "Ends in " + d + "d " + h + "h " + m + "m " + s + "s";
  }
  const timer = setInterval(tick, 1000);
  tick();
}
