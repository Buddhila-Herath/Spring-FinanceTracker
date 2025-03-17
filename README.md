Personal Finance Tracker System Implementation
The Personal Finance Tracker System has been successfully implemented using Spring Boot as the backend framework and MongoDB as the NoSQL database. The system provides a comprehensive set of functionalities for financial management through a secure RESTful API architecture.

 #User Roles and Authentication
 I implemented a  authentication system using JWT (JSON Web Tokens) pass into cookie to secure the application. The system supports two distinct user roles:
Admin: Has full system access with capabilities to manage all user accounts, view all transactions, and configure system-wide settings
Regular User: Can manage personal financial data including transactions, budgets, and reports
The authentication flow includes secure registration, login, and token validation mechanisms. Passwords are stored using BCrypt encryption for enhanced security.
I'll organize your API endpoints into a structured documentation table for each controller in your Personal Finance Tracker System.


| Endpoint | HTTP Method | Description | Request Body | Response | Authentication | Role |
|----------|-------------|-------------|--------------|----------|----------------|------|
| /api/v1/auth/register               | POST | Register new user | `{"name":"","email":"","username":"","password":"","role":""}` | User object with ID | No | Any |
| /api/v1/auth/login                   | POST | User login | `{"username":"","password":""}` | JWT token with user info | No | Any |
| /api/v1/auth/get-all-users           | GET | Get all users | N/A | Array of user objects | Yes | Admin |
| /api/v1/auth/find-user/{id}          | GET | Get user by ID | N/A | User object | Yes | Admin/Self |
| /api/v1/auth/update/{id}            | PUT | Update user | User object | Updated user object | Yes | Admin/Self |
| /api/v1/auth/delete/{id}            | DELETE | Delete user | N/A | Success message | Yes | Admin |

## Category Management

Categories help users organize their transactions for better tracking and analysis.

| Endpoint | HTTP Method | Description | Request Body | Response | Authentication | Role |
|----------|-------------|-------------|--------------|----------|----------------|------|
| /api/v1/categories/add                     | POST | Create category | `{"categoryName":""}` | Category object | Yes | Admin |
| /api/v1/categories/get-category/{id}       | GET | Get category by ID | N/A | Category object | Yes | Any |
| /api/v1/categories/get-all-categories      | GET | Get all categories | N/A | Array of categories | Yes | Any |
| /api/v1/categories/update/{id}             | PUT | Update category | `{"categoryName":""}` | Updated category | Yes | Admin |
| /api/v1/categories/delete/{id}             | DELETE | Delete category | N/A | Success message | Yes | Admin |

## Budget Management

The budget system allows users to set spending limits for different categories with tracking capabilities.

| Endpoint | HTTP Method | Description | Request Body | Response | Authentication | Role |
|----------|-------------|-------------|--------------|----------|----------------|------|
| /api/v1/budgets/add                      | POST | Create budget | `{"userId":"","category":{"id":""},"amount":"","spendt":0,"currency":"","startDate":""}` | Budget object | Yes | Any |
| /api/v1/budgets/find-budget/{userId}     | GET | Get budgets by user ID | N/A | Array of budgets | Yes | Admin/Self |
| /api/v1/budgets/update/{id}              | PUT | Update budget | `{"userId":"","category":{"id":""},"amount":"560","spent":120.00,"currency":"LKR","startDate":"2024-07-20"}` | Updated budget | Yes | Admin/Self |
| /api/v1/budgets/delete/{id}              | DELETE | Delete budget | N/A | Success message | Yes | Admin/Self |

## Transaction Management

Comprehensive transaction tracking with categorization, tagging, and recurring transaction support.

| Endpoint | HTTP Method | Description | Request Body | Response | Authentication | Role |
|----------|-------------|-------------|--------------|----------|----------------|------|
| /api/transactions/add                           | POST | Create transaction | `{"userId":"","budgetId":"","type":"Expense","amount":100.00,"categoryId":"","description":"","tags":[""],"date":"2025-03-11","recurring":false}` | Transaction object | Yes | Any |
| /api/transactions/get-transaction/{userId}      | GET | Get transactions by user ID | N/A | Array of transactions | Yes | Admin/Self |
| /api/transactions/get-all-transaction           | GET | Get all transactions | N/A | Array of transactions | Yes | Admin |
| /api/transactions/update/{id}                   | PUT | Update transaction | Transaction object | Updated transaction | Yes | Admin/Self |
| /api/transactions/delete/{id}                   | DELETE | Delete transaction | N/A | Success message | Yes | Admin/Self |

## Financial Goals

Goal setting and tracking with progress indicators to help users reach their financial objectives.

| Endpoint | HTTP Method | Description | Request Body | Response | Authentication | Role |
|----------|-------------|-------------|--------------|----------|----------------|------|
| /api/v1/goals/add                  | POST | Create financial goal | `{"userId":"","name":"","targetAmount":0,"savedAmount":0,"targetDate":"","achieved":false}` | Goal object | Yes | Any |
| /api/v1/goals/find-goal/{userId}   | GET | Get goals by user ID | N/A | Array of goals | Yes | Admin/Self |
| /api/v1/goals/all                  | GET | Get all goals | N/A | Array of goals | Yes | Admin |
| /api/v1/goals/update/{goalId}      | PUT | Update goal | `{"userId":"","name":"reason","targetAmount":0,"savedAmount":0,"targetDate":"","achieved":false}` | Updated goal | Yes | Admin/Self |
| /api/v1/goals/delete/{goalId}      | DELETE | Delete goal | N/A | Success message | Yes | Admin/Self |

## Currency Conversion

Multi-currency support with real-time exchange rates for international finance management.

| Endpoint | HTTP Method | Description | Request Body | Response | Authentication | Role |
|----------|-------------|-------------|--------------|----------|----------------|------|
| /api/currency/convert   | POST | Convert between currencies | `{"fromCurrency":"","toCurrency":"","amount":0}` | Converted amount | Yes | Any |

## Subscription Controller

Subscription management and getting email notifications
| Endpoint | HTTP Method | Description | Request Body | Response | Authentication | Role |
|----------|-------------|-------------|--------------|----------|----------------|------|
| /api/subscriptions/subscribe                             | POST | Add subsription plan | N/A | Summary object | Yes | Self |
| /api/subscriptions/test-send-email/{subscriptionId}       | POST | POST email to user email | N/A | Email notification | Yes | Self |

## Reporting and Analytics

Comprehensive financial analysis and reporting tools for better financial decision-making.

| Endpoint | HTTP Method | Description | Request Body | Response | Authentication | Role |
|----------|-------------|-------------|--------------|----------|----------------|------|
| /api/v1/reports/summary                     | GET | Get financial summary | N/A | Summary object | Yes | Admin/Self |
| /api/v1/reports/expenses-by-category        | GET | Get expenses by category | N/A | Category expense data | Yes | Admin/Self |
| /api/v1/reports/category-total/{categoryId} | GET | Get total for a category | N/A | Category total data | Yes | Admin/Self |
| /api/v1/reports/budget/status               | GET | Get budget status | N/A | Budget status data | Yes | Admin/Self |

