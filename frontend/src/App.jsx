import { useState, useEffect } from 'react';
import './App.css';
import { authAPI, transactionsAPI, categoriesAPI, budgetsAPI, reportsAPI } from './api';

// Login/Register Page
function LoginPage({ onLogin }) {
  const [isLogin, setIsLogin] = useState(true);
  const [formData, setFormData] = useState({
    username: '',
    password: '',
    email: '',
    fullName: ''
  });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      if (isLogin) {
        const data = await authAPI.login(formData.username, formData.password);
        onLogin(data.user, data.userId);
      } else {
        await authAPI.register(formData);
        setIsLogin(true);
        setError('Registration successful! Please login.');
      }
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="login-page">
      <div className="login-card">
        <div className="login-logo">
          <span style={{ fontSize: '3rem' }}>💰</span>
          <h1>Smart Finance</h1>
        </div>

        <div className="login-tabs">
          <button
            className={`login-tab ${isLogin ? 'active' : ''}`}
            onClick={() => setIsLogin(true)}
          >
            Login
          </button>
          <button
            className={`login-tab ${!isLogin ? 'active' : ''}`}
            onClick={() => setIsLogin(false)}
          >
            Register
          </button>
        </div>

        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label className="form-label">Username</label>
            <input
              type="text"
              className="form-input"
              value={formData.username}
              onChange={(e) => setFormData({ ...formData, username: e.target.value })}
              required
            />
          </div>

          <div className="form-group">
            <label className="form-label">Password</label>
            <input
              type="password"
              className="form-input"
              value={formData.password}
              onChange={(e) => setFormData({ ...formData, password: e.target.value })}
              required
            />
          </div>

          {!isLogin && (
            <>
              <div className="form-group">
                <label className="form-label">Email</label>
                <input
                  type="email"
                  className="form-input"
                  value={formData.email}
                  onChange={(e) => setFormData({ ...formData, email: e.target.value })}
                />
              </div>
              <div className="form-group">
                <label className="form-label">Full Name</label>
                <input
                  type="text"
                  className="form-input"
                  value={formData.fullName}
                  onChange={(e) => setFormData({ ...formData, fullName: e.target.value })}
                />
              </div>
            </>
          )}

          {error && (
            <div className={`alert ${error.includes('successful') ? 'alert-success' : 'alert-danger'}`}
              style={{
                marginBottom: '1rem', background: error.includes('successful') ? 'rgba(16,185,129,0.2)' : 'rgba(239,68,68,0.2)',
                borderColor: error.includes('successful') ? 'var(--success)' : 'var(--danger)',
                color: error.includes('successful') ? 'var(--success)' : 'var(--danger)'
              }}>
              {error}
            </div>
          )}

          <button type="submit" className="btn btn-primary" style={{ width: '100%' }} disabled={loading}>
            {loading ? 'Loading...' : (isLogin ? 'Login' : 'Register')}
          </button>
        </form>
      </div>
    </div>
  );
}

// Dashboard Component
function Dashboard({ userId }) {
  const [summary, setSummary] = useState(null);
  const [transactions, setTransactions] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadData();
  }, [userId]);

  const loadData = async () => {
    try {
      const now = new Date();
      const [summaryData, recentTx] = await Promise.all([
        transactionsAPI.getSummary(userId, now.getFullYear(), now.getMonth() + 1),
        transactionsAPI.getRecent(userId, 5)
      ]);
      setSummary(summaryData);
      setTransactions(recentTx);
    } catch (err) {
      console.error('Failed to load dashboard:', err);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return <div className="loading"><div className="spinner"></div></div>;
  }

  const formatCurrency = (amount) => {
    return new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: 'INR',
      maximumFractionDigits: 0
    }).format(amount || 0);
  };

  return (
    <div>
      <h2 style={{ marginBottom: '1.5rem' }}>Dashboard</h2>

      <div className="stats-grid">
        <div className="stat-card income">
          <div className="stat-label">Total Income</div>
          <div className="stat-value income">{formatCurrency(summary?.income)}</div>
        </div>
        <div className="stat-card expense">
          <div className="stat-label">Total Expenses</div>
          <div className="stat-value expense">{formatCurrency(summary?.expense)}</div>
        </div>
        <div className="stat-card balance">
          <div className="stat-label">Balance</div>
          <div className={`stat-value ${summary?.balance >= 0 ? 'positive' : 'negative'}`}>
            {formatCurrency(summary?.balance)}
          </div>
        </div>
      </div>

      <div className="card">
        <div className="card-header">
          <h3 className="card-title">Recent Transactions</h3>
        </div>
        {transactions.length === 0 ? (
          <div className="empty-state">
            <div className="empty-state-icon">📊</div>
            <p>No transactions yet. Add your first transaction!</p>
          </div>
        ) : (
          <table className="table">
            <thead>
              <tr>
                <th>Date</th>
                <th>Category</th>
                <th>Description</th>
                <th>Amount</th>
              </tr>
            </thead>
            <tbody>
              {transactions.map((tx) => (
                <tr key={tx.id}>
                  <td>{new Date(tx.transactionDate).toLocaleDateString()}</td>
                  <td>
                    <span className={`badge badge-${tx.type.toLowerCase()}`}>
                      {tx.category?.name || 'N/A'}
                    </span>
                  </td>
                  <td>{tx.description || '-'}</td>
                  <td style={{ color: tx.type === 'INCOME' ? 'var(--success)' : 'var(--danger)' }}>
                    {tx.type === 'INCOME' ? '+' : '-'}{formatCurrency(tx.amount)}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}

// Transactions Page
function TransactionsPage({ userId }) {
  const [transactions, setTransactions] = useState([]);
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showModal, setShowModal] = useState(false);
  const [formData, setFormData] = useState({
    type: 'EXPENSE',
    categoryId: '',
    amount: '',
    description: '',
    date: new Date().toISOString().split('T')[0]
  });

  useEffect(() => {
    loadData();
  }, [userId]);

  const loadData = async () => {
    try {
      const [txData, incomeCategories, expenseCategories] = await Promise.all([
        transactionsAPI.getRecent(userId, 50),
        categoriesAPI.getIncome(),
        categoriesAPI.getExpense()
      ]);
      setTransactions(txData);
      setCategories([...incomeCategories, ...expenseCategories]);
    } catch (err) {
      console.error('Failed to load transactions:', err);
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      await transactionsAPI.create(userId, {
        categoryId: parseInt(formData.categoryId),
        amount: parseFloat(formData.amount),
        type: formData.type,
        description: formData.description,
        date: formData.date
      });
      setShowModal(false);
      setFormData({
        type: 'EXPENSE',
        categoryId: '',
        amount: '',
        description: '',
        date: new Date().toISOString().split('T')[0]
      });
      loadData();
    } catch (err) {
      alert(err.message);
    }
  };

  const handleDelete = async (id) => {
    if (confirm('Delete this transaction?')) {
      try {
        await transactionsAPI.delete(id);
        loadData();
      } catch (err) {
        alert(err.message);
      }
    }
  };

  const formatCurrency = (amount) => {
    return new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: 'INR',
      maximumFractionDigits: 0
    }).format(amount || 0);
  };

  const filteredCategories = categories.filter(c => c.type === formData.type);

  if (loading) {
    return <div className="loading"><div className="spinner"></div></div>;
  }

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem' }}>
        <h2>Transactions</h2>
        <button className="btn btn-primary" onClick={() => setShowModal(true)}>
          + Add Transaction
        </button>
      </div>

      <div className="card">
        {transactions.length === 0 ? (
          <div className="empty-state">
            <div className="empty-state-icon">💸</div>
            <p>No transactions yet</p>
          </div>
        ) : (
          <table className="table">
            <thead>
              <tr>
                <th>Date</th>
                <th>Type</th>
                <th>Category</th>
                <th>Description</th>
                <th>Amount</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {transactions.map((tx) => (
                <tr key={tx.id}>
                  <td>{new Date(tx.transactionDate).toLocaleDateString()}</td>
                  <td>
                    <span className={`badge badge-${tx.type.toLowerCase()}`}>
                      {tx.type}
                    </span>
                  </td>
                  <td>{tx.category?.name || 'N/A'}</td>
                  <td>{tx.description || '-'}</td>
                  <td style={{ color: tx.type === 'INCOME' ? 'var(--success)' : 'var(--danger)', fontWeight: 600 }}>
                    {tx.type === 'INCOME' ? '+' : '-'}{formatCurrency(tx.amount)}
                  </td>
                  <td>
                    <button className="btn btn-ghost" onClick={() => handleDelete(tx.id)}
                      style={{ padding: '0.5rem', color: 'var(--danger)' }}>
                      🗑️
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>

      {showModal && (
        <div className="modal-overlay" onClick={() => setShowModal(false)}>
          <div className="modal" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h3>Add Transaction</h3>
              <button className="modal-close" onClick={() => setShowModal(false)}>&times;</button>
            </div>
            <form onSubmit={handleSubmit}>
              <div className="form-group">
                <label className="form-label">Type</label>
                <select
                  className="form-select"
                  value={formData.type}
                  onChange={(e) => setFormData({ ...formData, type: e.target.value, categoryId: '' })}
                >
                  <option value="EXPENSE">Expense</option>
                  <option value="INCOME">Income</option>
                </select>
              </div>
              <div className="form-group">
                <label className="form-label">Category</label>
                <select
                  className="form-select"
                  value={formData.categoryId}
                  onChange={(e) => setFormData({ ...formData, categoryId: e.target.value })}
                  required
                >
                  <option value="">Select category</option>
                  {filteredCategories.map(cat => (
                    <option key={cat.id} value={cat.id}>{cat.icon} {cat.name}</option>
                  ))}
                </select>
              </div>
              <div className="form-group">
                <label className="form-label">Amount (₹)</label>
                <input
                  type="number"
                  className="form-input"
                  value={formData.amount}
                  onChange={(e) => setFormData({ ...formData, amount: e.target.value })}
                  required
                  min="0"
                  step="0.01"
                />
              </div>
              <div className="form-group">
                <label className="form-label">Description</label>
                <input
                  type="text"
                  className="form-input"
                  value={formData.description}
                  onChange={(e) => setFormData({ ...formData, description: e.target.value })}
                  placeholder="Optional description"
                />
              </div>
              <div className="form-group">
                <label className="form-label">Date</label>
                <input
                  type="date"
                  className="form-input"
                  value={formData.date}
                  onChange={(e) => setFormData({ ...formData, date: e.target.value })}
                  required
                />
              </div>
              <button type="submit" className="btn btn-primary" style={{ width: '100%' }}>
                Add Transaction
              </button>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}

// Reports Page
function ReportsPage({ userId }) {
  const [breakdown, setBreakdown] = useState({});
  const [trend, setTrend] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadData();
  }, [userId]);

  const loadData = async () => {
    try {
      const now = new Date();
      const [categoryData, trendData] = await Promise.all([
        reportsAPI.getCategoryBreakdown(userId, now.getFullYear(), now.getMonth() + 1),
        reportsAPI.getSpendingTrend(userId, 6)
      ]);
      setBreakdown(categoryData);
      setTrend(trendData);
    } catch (err) {
      console.error('Failed to load reports:', err);
    } finally {
      setLoading(false);
    }
  };

  const formatCurrency = (amount) => {
    return new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: 'INR',
      maximumFractionDigits: 0
    }).format(amount || 0);
  };

  if (loading) {
    return <div className="loading"><div className="spinner"></div></div>;
  }

  const maxAmount = Math.max(...Object.values(breakdown).map(c => c.amount), 1);

  return (
    <div>
      <h2 style={{ marginBottom: '1.5rem' }}>Reports & Analytics</h2>

      <div className="card" style={{ marginBottom: '1.5rem' }}>
        <div className="card-header">
          <h3 className="card-title">Expense by Category</h3>
        </div>
        {Object.keys(breakdown).length === 0 ? (
          <div className="empty-state">
            <p>No expense data for this month</p>
          </div>
        ) : (
          <div className="chart-container">
            {Object.entries(breakdown).map(([name, data]) => (
              <div key={name} className="chart-bar">
                <div className="chart-bar-label">{name}</div>
                <div className="chart-bar-track">
                  <div
                    className="chart-bar-fill"
                    style={{ width: `${(data.amount / maxAmount) * 100}%` }}
                  >
                    {formatCurrency(data.amount)}
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>

      <div className="card">
        <div className="card-header">
          <h3 className="card-title">6-Month Spending Trend</h3>
        </div>
        {trend.length === 0 ? (
          <div className="empty-state">
            <p>Not enough data for trend analysis</p>
          </div>
        ) : (
          <table className="table">
            <thead>
              <tr>
                <th>Month</th>
                <th>Income</th>
                <th>Expense</th>
                <th>Balance</th>
                <th>Change</th>
              </tr>
            </thead>
            <tbody>
              {trend.map((month, i) => (
                <tr key={i}>
                  <td>{month.monthDisplay || `${month.month.year}-${month.month.monthValue}`}</td>
                  <td style={{ color: 'var(--success)' }}>{formatCurrency(month.income)}</td>
                  <td style={{ color: 'var(--danger)' }}>{formatCurrency(month.expense)}</td>
                  <td style={{ color: month.balance >= 0 ? 'var(--success)' : 'var(--danger)' }}>
                    {formatCurrency(month.balance)}
                  </td>
                  <td style={{ color: month.changePercent > 0 ? 'var(--danger)' : 'var(--success)' }}>
                    {month.changePercent ? `${month.changePercent > 0 ? '+' : ''}${month.changePercent.toFixed(1)}%` : '-'}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}

// Budgets Page  
function BudgetsPage({ userId }) {
  const [budgets, setBudgets] = useState([]);
  const [status, setStatus] = useState(null);
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showModal, setShowModal] = useState(false);
  const [formData, setFormData] = useState({
    categoryId: '',
    amount: ''
  });

  useEffect(() => {
    loadData();
  }, [userId]);

  const loadData = async () => {
    try {
      const now = new Date();
      const [budgetData, statusData, cats] = await Promise.all([
        budgetsAPI.getAll(userId, now.getFullYear(), now.getMonth() + 1),
        budgetsAPI.getStatus(userId, now.getFullYear(), now.getMonth() + 1),
        categoriesAPI.getExpense()
      ]);
      setBudgets(budgetData);
      setStatus(statusData);
      setCategories(cats);
    } catch (err) {
      console.error('Failed to load budgets:', err);
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    const now = new Date();
    try {
      await budgetsAPI.create(userId, {
        categoryId: parseInt(formData.categoryId),
        amount: parseFloat(formData.amount),
        month: now.getMonth() + 1,
        year: now.getFullYear()
      });
      setShowModal(false);
      setFormData({ categoryId: '', amount: '' });
      loadData();
    } catch (err) {
      alert(err.message);
    }
  };

  const formatCurrency = (amount) => {
    return new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: 'INR',
      maximumFractionDigits: 0
    }).format(amount || 0);
  };

  if (loading) {
    return <div className="loading"><div className="spinner"></div></div>;
  }

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem' }}>
        <h2>Budget Management</h2>
        <button className="btn btn-primary" onClick={() => setShowModal(true)}>
          + Add Budget
        </button>
      </div>

      {status && (
        <div className="stats-grid" style={{ marginBottom: '1.5rem' }}>
          <div className="stat-card balance">
            <div className="stat-label">Total Budget</div>
            <div className="stat-value">{formatCurrency(status.totalBudget)}</div>
          </div>
          <div className="stat-card expense">
            <div className="stat-label">Total Spent</div>
            <div className="stat-value expense">{formatCurrency(status.totalSpent)}</div>
          </div>
          <div className="stat-card income">
            <div className="stat-label">Remaining</div>
            <div className={`stat-value ${status.remaining >= 0 ? 'positive' : 'negative'}`}>
              {formatCurrency(status.remaining)}
            </div>
          </div>
        </div>
      )}

      <div className="card">
        {budgets.length === 0 ? (
          <div className="empty-state">
            <div className="empty-state-icon">💰</div>
            <p>No budgets set. Create your first budget!</p>
          </div>
        ) : (
          <div style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem' }}>
            {budgets.map((budget) => {
              const percentage = budget.amount > 0 ? (budget.spentAmount / budget.amount) * 100 : 0;
              const statusClass = percentage > 100 ? 'exceeded' : percentage > 80 ? 'warning' : 'ok';
              return (
                <div key={budget.id}>
                  <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '0.5rem' }}>
                    <span style={{ fontWeight: 500 }}>{budget.category?.name || 'General'}</span>
                    <span style={{ color: 'var(--text-secondary)' }}>
                      {formatCurrency(budget.spentAmount)} / {formatCurrency(budget.amount)}
                    </span>
                  </div>
                  <div className="progress-bar">
                    <div
                      className={`progress-fill ${statusClass}`}
                      style={{ width: `${Math.min(percentage, 100)}%` }}
                    ></div>
                  </div>
                  <div style={{ fontSize: '0.875rem', color: 'var(--text-secondary)', marginTop: '0.25rem' }}>
                    {percentage.toFixed(1)}% used
                    {percentage > 100 && <span style={{ color: 'var(--danger)', marginLeft: '0.5rem' }}>⚠️ Exceeded!</span>}
                  </div>
                </div>
              );
            })}
          </div>
        )}
      </div>

      {showModal && (
        <div className="modal-overlay" onClick={() => setShowModal(false)}>
          <div className="modal" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h3>Add Budget</h3>
              <button className="modal-close" onClick={() => setShowModal(false)}>&times;</button>
            </div>
            <form onSubmit={handleSubmit}>
              <div className="form-group">
                <label className="form-label">Category</label>
                <select
                  className="form-select"
                  value={formData.categoryId}
                  onChange={(e) => setFormData({ ...formData, categoryId: e.target.value })}
                  required
                >
                  <option value="">Select category</option>
                  {categories.map(cat => (
                    <option key={cat.id} value={cat.id}>{cat.icon} {cat.name}</option>
                  ))}
                </select>
              </div>
              <div className="form-group">
                <label className="form-label">Budget Amount (₹)</label>
                <input
                  type="number"
                  className="form-input"
                  value={formData.amount}
                  onChange={(e) => setFormData({ ...formData, amount: e.target.value })}
                  required
                  min="0"
                />
              </div>
              <button type="submit" className="btn btn-primary" style={{ width: '100%' }}>
                Create Budget
              </button>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}

// Predictions Page
function PredictionsPage({ userId }) {
  const [prediction, setPrediction] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadData();
  }, [userId]);

  const loadData = async () => {
    try {
      const data = await reportsAPI.getPrediction(userId);
      setPrediction(data);
    } catch (err) {
      console.error('Failed to load predictions:', err);
    } finally {
      setLoading(false);
    }
  };

  const formatCurrency = (amount) => {
    return new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: 'INR',
      maximumFractionDigits: 0
    }).format(amount || 0);
  };

  if (loading) {
    return <div className="loading"><div className="spinner"></div></div>;
  }

  return (
    <div>
      <h2 style={{ marginBottom: '1.5rem' }}>Expense Prediction</h2>

      {!prediction ? (
        <div className="card">
          <div className="empty-state">
            <div className="empty-state-icon">🔮</div>
            <p>Not enough data for predictions. Add more transactions!</p>
          </div>
        </div>
      ) : (
        <>
          <div className="stats-grid" style={{ marginBottom: '1.5rem' }}>
            <div className="stat-card balance">
              <div className="stat-label">Recommended Prediction</div>
              <div className="stat-value" style={{ color: 'var(--primary)' }}>
                {formatCurrency(prediction.recommendedPrediction)}
              </div>
              <div style={{ fontSize: '0.875rem', color: 'var(--text-secondary)', marginTop: '0.5rem' }}>
                Confidence: {prediction.confidence?.toFixed(1)}%
              </div>
            </div>
          </div>

          <div className="prediction-grid">
            <div className="prediction-card">
              <div className="prediction-label">📊 Simple Moving Average</div>
              <div className="prediction-value">
                {formatCurrency(prediction.simpleMovingAverage?.predictedAmount)}
              </div>
              <div style={{ fontSize: '0.875rem', color: 'var(--text-secondary)' }}>
                {prediction.simpleMovingAverage?.description}
              </div>
            </div>

            <div className="prediction-card">
              <div className="prediction-label">📈 Weighted Moving Average</div>
              <div className="prediction-value">
                {formatCurrency(prediction.weightedMovingAverage?.predictedAmount)}
              </div>
              <div style={{ fontSize: '0.875rem', color: 'var(--text-secondary)' }}>
                {prediction.weightedMovingAverage?.description}
              </div>
            </div>

            <div className="prediction-card">
              <div className="prediction-label">📉 Trend Analysis</div>
              <div className="prediction-value">
                {formatCurrency(prediction.trendAnalysis?.predictedAmount)}
              </div>
              <div style={{ fontSize: '0.875rem', color: 'var(--text-secondary)' }}>
                {prediction.trendAnalysis?.description}
              </div>
            </div>
          </div>

          {prediction.categoryPredictions && Object.keys(prediction.categoryPredictions).length > 0 && (
            <div className="card" style={{ marginTop: '1.5rem' }}>
              <div className="card-header">
                <h3 className="card-title">Category-wise Predictions</h3>
              </div>
              <table className="table">
                <thead>
                  <tr>
                    <th>Category</th>
                    <th>Predicted Amount</th>
                  </tr>
                </thead>
                <tbody>
                  {Object.entries(prediction.categoryPredictions).map(([category, data]) => (
                    <tr key={category}>
                      <td>{category}</td>
                      <td style={{ color: 'var(--primary)', fontWeight: 600 }}>
                        {formatCurrency(data.predictedAmount)}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </>
      )}
    </div>
  );
}

// Main App
function App() {
  const [user, setUser] = useState(null);
  const [userId, setUserId] = useState(null);
  const [currentPage, setCurrentPage] = useState('dashboard');

  const handleLogin = (userData, id) => {
    setUser(userData);
    setUserId(id);
  };

  const handleLogout = () => {
    setUser(null);
    setUserId(null);
    setCurrentPage('dashboard');
  };

  if (!user) {
    return <LoginPage onLogin={handleLogin} />;
  }

  const navItems = [
    { id: 'dashboard', icon: '📊', label: 'Dashboard' },
    { id: 'transactions', icon: '💸', label: 'Transactions' },
    { id: 'budgets', icon: '💰', label: 'Budgets' },
    { id: 'reports', icon: '📈', label: 'Reports' },
    { id: 'predictions', icon: '🔮', label: 'Predictions' },
  ];

  const renderPage = () => {
    switch (currentPage) {
      case 'transactions': return <TransactionsPage userId={userId} />;
      case 'budgets': return <BudgetsPage userId={userId} />;
      case 'reports': return <ReportsPage userId={userId} />;
      case 'predictions': return <PredictionsPage userId={userId} />;
      default: return <Dashboard userId={userId} />;
    }
  };

  return (
    <div className="app">
      <aside className="sidebar">
        <div className="logo">
          <span className="logo-icon">💰</span>
          <h1>Smart Finance</h1>
        </div>

        <nav className="nav">
          {navItems.map((item) => (
            <button
              key={item.id}
              className={`nav-item ${currentPage === item.id ? 'active' : ''}`}
              onClick={() => setCurrentPage(item.id)}
            >
              <span className="nav-item-icon">{item.icon}</span>
              {item.label}
            </button>
          ))}
        </nav>

        <div className="user-info">
          <div className="user-name">{user.fullName || user.username}</div>
          <div className="user-email">{user.email || ''}</div>
          <button
            className="btn btn-ghost"
            onClick={handleLogout}
            style={{ marginTop: '0.5rem', width: '100%' }}
          >
            🚪 Logout
          </button>
        </div>
      </aside>

      <main className="main-content">
        {renderPage()}
      </main>
    </div>
  );
}

export default App;
