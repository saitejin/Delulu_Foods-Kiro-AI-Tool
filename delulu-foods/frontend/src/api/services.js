import api from './axios'

// ── Auth ──────────────────────────────────────────────────────────────────
export const authAPI = {
  signup:         (data)  => api.post('/auth/signup', data),
  login:          (data)  => api.post('/auth/login', data),
  logout:         ()      => api.post('/auth/logout'),
  refreshToken:   (data)  => api.post('/auth/refresh-token', data),
  changePassword: (data)  => api.put('/auth/change-password', data),
  forgotPassword: (email) => api.post(`/auth/forgot-password?email=${email}`),
}

// ── User ──────────────────────────────────────────────────────────────────
export const userAPI = {
  createProfile:  (data)  => api.post('/users/profile', data),
  getProfile:     ()      => api.get('/users/profile'),
  updateProfile:  (data)  => api.put('/users/profile', data),
  getAddresses:   ()      => api.get('/users/addresses'),
  addAddress:     (data)  => api.post('/users/addresses', data),
  updateAddress:  (id, data) => api.put(`/users/addresses/${id}`, data),
  deleteAddress:  (id)    => api.delete(`/users/addresses/${id}`),
}

// ── Restaurants ───────────────────────────────────────────────────────────
export const restaurantAPI = {
  browse:          (city, page = 0) => api.get(`/restaurants/browse?city=${city}&page=${page}&size=12`),
  search:          (city, q, page = 0) => api.get(`/restaurants/search?city=${city}&query=${q}&page=${page}&size=12`),
  topRated:        (city) => api.get(`/restaurants/top-rated?city=${city}&size=6`),
  getById:         (id)   => api.get(`/restaurants/${id}`),
  getMyRestaurants:()     => api.get('/restaurants/my-restaurants'),
  register:        (data) => api.post('/restaurants', data),
  update:          (id, data) => api.put(`/restaurants/${id}`, data),
  toggleStatus:    (id)   => api.put(`/restaurants/${id}/toggle-status`),
  approve:         (id)   => api.put(`/restaurants/${id}/approve`),
  getReviews:      (id, page = 0) => api.get(`/restaurants/${id}/reviews?page=${page}&size=10`),
  submitReview:    (id, data) => api.post(`/restaurants/${id}/reviews`, data),
}

// ── Menu ──────────────────────────────────────────────────────────────────
export const menuAPI = {
  getCategories:  (restaurantId) => api.get(`/menus/public/${restaurantId}/categories`),
  getBestsellers: (restaurantId) => api.get(`/menus/public/${restaurantId}/bestsellers`),
  searchItems:    (restaurantId, q) => api.get(`/menus/public/${restaurantId}/search?query=${q}`),
  addCategory:    (restaurantId, data) => api.post(`/menus/${restaurantId}/categories`, data),
  addItem:        (restaurantId, categoryId, data) => api.post(`/menus/${restaurantId}/categories/${categoryId}/items`, data),
  updateItem:     (restaurantId, itemId, data) => api.put(`/menus/${restaurantId}/items/${itemId}`, data),
  toggleItem:     (restaurantId, itemId) => api.put(`/menus/${restaurantId}/items/${itemId}/toggle`),
}

// ── Cart ──────────────────────────────────────────────────────────────────
export const cartAPI = {
  getCart:        ()      => api.get('/cart'),
  addItem:        (data)  => api.post('/cart/items', data),
  updateQty:      (itemId, qty) => api.put(`/cart/items/${itemId}?quantity=${qty}`),
  removeItem:     (itemId) => api.delete(`/cart/items/${itemId}`),
  clearCart:      ()      => api.delete('/cart'),
}

// ── Orders ────────────────────────────────────────────────────────────────
export const orderAPI = {
  placeOrder:      (params, data) => api.post(`/orders?${params}`, data),
  getMyOrders:     (page = 0) => api.get(`/orders/my-orders?page=${page}&size=10`),
  getOrderById:    (id)   => api.get(`/orders/${id}`),
  cancelOrder:     (id, reason) => api.put(`/orders/${id}/cancel?reason=${reason || ''}`),
  updateStatus:    (id, data) => api.put(`/orders/${id}/status`, data),
  getRestaurantOrders: (restaurantId, status, page = 0) =>
    api.get(`/orders/restaurant/${restaurantId}?${status ? `status=${status}&` : ''}page=${page}&size=20`),
}

// ── Coupons ───────────────────────────────────────────────────────────────
export const couponAPI = {
  getActive:      () => api.get('/coupons/active'),
  validate:       (params) => api.get(`/coupons/validate?${params}`),
}

// ── Payments ──────────────────────────────────────────────────────────────
export const paymentAPI = {
  initiate:       (data)  => api.post('/payments/initiate', data),
  getMyPayments:  ()      => api.get('/payments/my-payments'),
}

// ── Delivery ──────────────────────────────────────────────────────────────
export const deliveryAPI = {
  getTracking:    (orderId) => api.get(`/delivery/tracking/${orderId}`),
  registerAgent:  (data)   => api.post('/delivery/agents/register', data),
  updateStatus:   (status) => api.put(`/delivery/agents/status?status=${status}`),
  updateLocation: (data)   => api.put('/delivery/agents/location', data),
  getMyProfile:   ()       => api.get('/delivery/agents/me'),
}

// ── Notifications ─────────────────────────────────────────────────────────
export const notificationAPI = {
  getAll:         (page = 0) => api.get(`/notifications?page=${page}&size=20`),
  getUnreadCount: ()  => api.get('/notifications/unread-count'),
  markRead:       (id) => api.put(`/notifications/${id}/read`),
  markAllRead:    ()  => api.put('/notifications/mark-all-read'),
}
