// Frontend API helpers. Requests are handled by the Java HTTP server and stored in MariaDB.
const USER_KEY = 'ecotech-signed-in-user';
function userEmail() {
  try { const user = JSON.parse(localStorage.getItem(USER_KEY)); return user && user.email ? user.email : ''; }
  catch (error) { return ''; }
}
async function apiRequest(url, options) {
  const config = Object.assign({ method: 'GET', headers: {} }, options || {});
  config.headers = Object.assign({ 'Content-Type': 'application/json' }, config.headers || {});
  const email = userEmail();
  if (email) config.headers['x-user-email'] = email;
  const response = await fetch(url, config);
  if (response.status === 204) return null;
  const data = await response.json().catch(function () { return {}; });
  if (!response.ok) throw new Error(data.error || 'The server could not complete the request.');
  return data;
}
async function getAccount() { return apiRequest('/api/account'); }
async function updateAccount(details) { return apiRequest('/api/account', { method: 'PUT', body: JSON.stringify(details) }); }
async function getListings() { return apiRequest('/api/listings'); }
async function deleteListing(id) { return apiRequest('/api/listings/' + encodeURIComponent(id), { method: 'DELETE' }); }
async function setListingStatus(id, status) { return apiRequest('/api/listings/' + encodeURIComponent(id), { method: 'PATCH', body: JSON.stringify({ status: status }) }); }
async function getBids() { return apiRequest('/api/bids'); }
async function getOrders() { return apiRequest('/api/orders'); }
async function addOrder(order) { return apiRequest('/api/orders', { method: 'POST', body: JSON.stringify(order) }); }
