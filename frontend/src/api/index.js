import client from "./client";

export const authApi = {
  login: (data) => client.post("/users/auth/login", data),
  register: (data) => client.post("/users/auth/register", data),
  refresh: (refreshToken) =>
    client.post("/users/auth/refresh", { refreshToken }),
  logout: () => client.post("/users/auth/logout"),
};

export const userApi = {
  getProfile: () => client.get("/users/me"),
  updateProfile: (data) => client.put("/users/me", data),
  changePassword: (data) => client.post("/users/me/change-password", data),
};

export const catalogApi = {
  getProducts: () => client.get("/catalog/products"),
  getProduct: (id) => client.get(`/catalog/products/${id}`),
  getProductByCode: (code) => client.get(`/catalog/products/code/${code}`),
};

export const cartApi = {
  getCart: () => client.get("/cart"),
  addItem: (productId, quantity) =>
    client.post("/cart/items", { productId, quantity }),
  updateQuantity: (productId, quantity) =>
    client.put(`/cart/items/${productId}`, { quantity }),
  removeItem: (productId) => client.delete(`/cart/items/${productId}`),
  clearCart: () => client.delete("/cart"),
  getCount: () => client.get("/cart/count"),
};

export const orderApi = {
  create: (data) => client.post("/orders", data || {}),
  getOrders: (page = 0, size = 10) =>
    client.get(`/orders?page=${page}&size=${size}`),
  getOrder: (id) => client.get(`/orders/${id}`),
  cancel: (id) => client.post(`/orders/${id}/cancel`),
};

export const adminOrderApi = {
  getOrders: (status, page = 0, size = 20) =>
    client.get(
      `/orders/admin?page=${page}&size=${size}${status ? `&status=${status}` : ""}`,
    ),
  getOrder: (id) => client.get(`/orders/admin/${id}`),
  updateStatus: (id, status, notes) =>
    client.put(`/orders/admin/${id}/status`, { status, notes }),
  reject: (id, reason) => client.put(`/orders/admin/${id}/reject`, { reason }),
  getStatistics: () => client.get("/orders/admin/statistics"),
  getDashboardOrders: () => client.get("/orders/admin/dashboard-orders"),
};

export const adminUserApi = {
  getUsers: () => client.get("/users/admin"),
  updateRole: (userId, role) =>
    client.put(`/users/admin/${userId}/role?role=${role}`),
  updateStatus: (userId, enabled) =>
    client.put(`/users/admin/${userId}/status?enabled=${enabled}`),
  deleteUser: (userId) => client.delete(`/users/admin/${userId}`),
};

export const notificationApi = {
  getNotifications: (page = 0, size = 20) =>
    client.get(`/notifications?page=${page}&size=${size}`),
  getUnreadCount: () => client.get("/notifications/unread/count"),
  markAsRead: (id) => client.put(`/notifications/${id}/read`),
  markAllAsRead: () => client.put("/notifications/read-all"),
};
