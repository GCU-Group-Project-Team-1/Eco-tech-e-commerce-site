const img = function (id) {
  return "https://images.unsplash.com/photo-" + id + "?auto=format&fit=crop&w=1000&q=80";
};

// Placeholder supply data: replace with real details per phone
const ORIGINS = [
  { part: "Assembly", country: "China", data: "Estimated" },
  { part: "Display", country: "South Korea", data: "Reported" },
  { part: "Battery", country: "China", data: "Estimated" },
  { part: "Camera module", country: "Japan", data: "Reported" }
];

const PHONES = [
  {
    id: 1, model: "iPhone 13", detail: "128GB, Midnight", name: "iPhone 13 · 128GB",
    price: 329, buyNow: true,
    auction: { minBid: 280, currentBid: 280, bids: 0, endsAt: new Date("2026-12-31T18:00:00") },
    condition: 86, conditionLabel: "Very good", eco: 88, seller: "Jamie", location: "Edinburgh",
    meta: "Unlocked · Battery health 89% · Listed 2 days ago",
    description: "Carefully used, fully tested and factory reset. Screen is clear with a few light marks on the frame. Includes original box and charging cable.",
    photos: [img("1598327105666-5b89351aff97"), img("1592750475338-74b7b21085ab"), img("1603891128711-11b4b03bb138")],
    origins: ORIGINS, km: 9600
  },
  {
    id: 2, model: "Google Pixel 7", detail: "128GB, Snow", name: "Google Pixel 7 · 128GB",
    price: 245, buyNow: false,
    auction: { minBid: 200, currentBid: 245, bids: 3, endsAt: new Date("2026-11-30T12:00:00") },
    condition: 93, conditionLabel: "Excellent", eco: 94, seller: "Sam", location: "Glasgow",
    meta: "Unlocked · Battery health 94% · Listed 1 day ago",
    description: "Barely used and kept in a case since new. Fully tested and factory reset.",
    photos: [img("1605236453806-6ff36851218e"), img("1592750475338-74b7b21085ab"), img("1598327105666-5b89351aff97")],
    origins: ORIGINS, km: 9200
  },
  {
    id: 3, model: "iPhone 12", detail: "64GB, Blue", name: "iPhone 12 · 64GB",
    price: 198, buyNow: true, auction: null,
    condition: 74, conditionLabel: "Good", eco: 81, seller: "Alex", location: "Cardiff",
    meta: "Unlocked · Battery health 84% · Listed 5 days ago",
    description: "Visible wear on the frame and a few light scratches on the back. Screen is clear and everything works.",
    photos: [img("1592750475338-74b7b21085ab"), img("1598327105666-5b89351aff97"), img("1603891128711-11b4b03bb138")],
    origins: ORIGINS, km: 9600
  },
  {
    id: 4, model: "Samsung Galaxy S22", detail: "128GB, Phantom Black", name: "Samsung Galaxy S22",
    price: 276, buyNow: true, auction: null,
    condition: 95, conditionLabel: "Excellent", eco: 90, seller: "Morgan", location: "Bristol",
    meta: "Unlocked · Battery health 96% · Listed 2 hours ago",
    description: "Like new, with no marks on the screen or frame. Includes the original box.",
    photos: [img("1603891128711-11b4b03bb138"), img("1605236453806-6ff36851218e"), img("1592750475338-74b7b21085ab")],
    origins: ORIGINS, km: 8900
  }
];
