const API_BASE_URL = 'http://localhost:8080/api';

// Helper function for API calls
async function apiCall(endpoint, options = {}) {
  const response = await fetch(`${API_BASE_URL}${endpoint}`, {
    headers: {
      'Content-Type': 'application/json',
      ...options.headers,
    },
    ...options,
  });
  
  const data = await response.json();
  
  if (!response.ok || !data.success) {
    throw new Error(data.message || 'API request failed');
  }
  
  return data.data;
}

// Auth API
export const authAPI = {
  login: (username, password) => 
    apiCall('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ username, password }),
    }),
    
  register: (userData) =>
    apiCall('/auth/register', {
      method: 'POST',
      body: JSON.stringify(userData),
    }),
    
  getUser: (userId) => apiCall(`/auth/user/${userId}`),
};

// Transactions API
export const transactionsAPI = {
  getAll: (userId) => apiCall(`/transactions/user/${userId}`),
  
  getRecent: (userId, limit = 10) => 
    apiCall(`/transactions/user/${userId}/recent?limit=${limit}`),
    
  getMonthly: (userId, year, month) =>
    apiCall(`/transactions/user/${userId}/month?year=${year}&month=${month}`),
    
  getSummary: (userId, year, month) =>
    apiCall(`/transactions/user/${userId}/summary?year=${year}&month=${month}`),
    
  create: (userId, transaction) =>
    apiCall(`/transactions/user/${userId}`, {
      method: 'POST',
      body: JSON.stringify(transaction),
    }),
    
  delete: (id) =>
    apiCall(`/transactions/${id}`, { method: 'DELETE' }),
    
  search: (userId, keyword) =>
    apiCall(`/transactions/user/${userId}/search?keyword=${encodeURIComponent(keyword)}`),
};

// Categories API
export const categoriesAPI = {
  getAll: () => apiCall('/categories'),
  getIncome: () => apiCall('/categories/income'),
  getExpense: () => apiCall('/categories/expense'),
};

// Budgets API
export const budgetsAPI = {
  getAll: (userId, year, month) =>
    apiCall(`/budgets/user/${userId}?year=${year}&month=${month}`),
    
  getStatus: (userId, year, month) =>
    apiCall(`/budgets/user/${userId}/status?year=${year}&month=${month}`),
    
  getAlerts: (userId, year, month) =>
    apiCall(`/budgets/user/${userId}/alerts?year=${year}&month=${month}`),
    
  create: (userId, budget) =>
    apiCall(`/budgets/user/${userId}`, {
      method: 'POST',
      body: JSON.stringify(budget),
    }),
    
  update: (id, amount) =>
    apiCall(`/budgets/${id}`, {
      method: 'PUT',
      body: JSON.stringify({ amount }),
    }),
    
  delete: (id) =>
    apiCall(`/budgets/${id}`, { method: 'DELETE' }),
};

// Reports API
export const reportsAPI = {
  getMonthlySummary: (userId, year, month) =>
    apiCall(`/reports/user/${userId}/monthly-summary?year=${year}&month=${month}`),
    
  getCategoryBreakdown: (userId, year, month) =>
    apiCall(`/reports/user/${userId}/category-breakdown?year=${year}&month=${month}`),
    
  getSpendingTrend: (userId, months = 6) =>
    apiCall(`/reports/user/${userId}/spending-trend?months=${months}`),
    
  getPrediction: (userId) =>
    apiCall(`/reports/user/${userId}/prediction`),
    
  getYearlySummary: (userId, year) =>
    apiCall(`/reports/user/${userId}/yearly-summary?year=${year}`),
};
