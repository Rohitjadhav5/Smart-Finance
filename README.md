# Smart Personal Finance & Expense Prediction System

A **full-stack personal finance application** with React frontend and Spring Boot backend, demonstrating core Java concepts, OOP, DSA, database connectivity, and modern web development.


## 🌟 Features

### 💸 Transaction Management
- Add income/expense with categories
- View history with filtering/search
- Delete transactions

### 💰 Budget Planning
- Set monthly budgets per category
- Real-time tracking with progress bars
- Alerts for exceeded budgets

### 🔮 Expense Prediction
- **Simple Moving Average (SMA)**
- **Weighted Moving Average (WMA)**
- **Linear Trend Analysis**
- Category-wise forecasting

### 📊 Reports & Analytics
- Monthly/yearly summaries
- Category breakdown charts
- 6-month spending trends

---

## 🛠️ Tech Stack

| Layer | Technologies |
|-------|--------------|
| **Frontend** | React 18, Vite, Vanilla CSS |
| **Backend** | Java 17, Spring Boot 3.2, REST API |
| **Database** | H2 (embedded), JDBC, HikariCP |
| **DSA** | QuickSort, MergeSort, Binary Search, HashMap, LinkedList, Priority Queue |

---

## 📁 Project Structure

```
smart-finance/
├── pom.xml                      # Maven + Spring Boot config
├── Dockerfile
├── frontend/                    # React frontend
│   ├── src/
│   │   ├── App.jsx              # Main React app
│   │   ├── api.js               # API service layer
│   │   └── index.css            # Styles (dark theme)
│   └── package.json
│
└── src/main/java/com/finance/
    ├── Main.java                # Spring Boot entry
    ├── controller/              # REST API endpoints
    ├── service/                 # Business logic
    ├── dao/                     # Data access (JDBC)
    ├── model/                   # Domain models
    ├── dsa/                     # DSA implementations
    └── exception/               # Custom exceptions
```

---

## 🚀 Quick Start

### Prerequisites
- Java 17+
- Maven 3.8+
- Node.js 18+

### Run Backend
```bash
cd smart-finance
mvn spring-boot:run
```
Backend runs at: http://localhost:8080

### Run Frontend
```bash
cd smart-finance/frontend
npm install
npm run dev
```
Frontend runs at: http://localhost:5173

common cmd .\run_app.ps1
---
## Database 
H2 Database Console: http://localhost:8080/h2-console
user and pass in application.prop

## 📝 API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register user |
| POST | `/api/auth/login` | Login user |
| GET | `/api/transactions/user/{id}` | Get transactions |
| POST | `/api/transactions/user/{id}` | Add transaction |
| GET | `/api/budgets/user/{id}` | Get budgets |
| POST | `/api/budgets/user/{id}` | Create budget |
| GET | `/api/reports/user/{id}/prediction` | Get predictions |

---

## 🧮 DSA Implementations

- **QuickSort** — O(n log n) sorting with median-of-three pivot
- **MergeSort** — Stable sorting algorithm
- **Binary Search** — With first/last occurrence and range variations
- **Custom HashMap** — Separate chaining, dynamic resizing
- **Doubly LinkedList** — With Iterator pattern
- **Priority Queue** — Min-heap for transaction prioritization

---


## 👨‍💻 Author

**Rohit**

Built with  for learning Java + React full-stack development.
