\# ExpenseMate – Project Specifications



\## 1. Project Overview



ExpenseMate is a personal expense tracking application that allows users to record, manage, and monitor their daily expenses.



The project consists of three clients:

\- Web application

\- Electron desktop application

\- Android mobile application



All clients communicate with a shared Node.js server to store and retrieve expense data.



\## 2. Technologies Used



\- HTML, CSS, JavaScript

\- Node.js

\- Express.js

\- Electron

\- Kotlin

\- Android Studio

\- Jetpack Compose

\- JSON for data storage and API communication



\## 3. Functional Requirements



\### 3.1 Web Application



Users can:

\- Add expenses with a description, amount, category, and date.

\- View their expense history.

\- Edit existing expenses.

\- Delete expenses.

\- Filter expenses by category and date.

\- View total spending.

\- View monthly spending summaries.



\### 3.2 Electron Desktop Application



The Electron application provides the same expense management features as the web application.



Additional features:

\- Record application activity through Electron IPC.

\- Store activity logs locally.

\- Read saved activity logs.

\- Export expense records as CSV files.

\- Use IPC communication between the main process and renderer process.



\### 3.3 Android Application



Users can:

\- Add new expenses.

\- View expense history.

\- Refresh expense data from the server.

\- View total spending.

\- Set a monthly budget.

\- Receive an in-app warning when spending reaches or exceeds the budget.



The Android application communicates with the same server as the web and Electron applications.



\## 4. Server and API Specifications



The backend uses Node.js and Express.js.



Server address during local development:



`http://127.0.0.1:3000`



API endpoints:



| Method | Endpoint | Description |

|---|---|---|

| GET | `/api/expenses` | Retrieve all expenses |

| GET | `/api/expenses?category=Food` | Filter by category |

| GET | `/api/expenses?date=YYYY-MM-DD` | Filter by date |

| POST | `/api/expenses` | Create an expense |

| PUT | `/api/expenses/:id` | Update an expense |

| DELETE | `/api/expenses/:id` | Delete an expense |

| GET | `/api/expenses/summary?month=YYYY-MM` | Retrieve monthly summary |



\### 4.1 Expense Data Structure



Each expense contains:



\- `id`: Unique expense identifier.

\- `description`: Expense description.

\- `amount`: Expense amount.

\- `category`: Expense category.

\- `date`: Expense date.



\### 4.2 Data Storage



Expense records are stored in a JSON file on the server.



The server reads the stored records when it starts and saves changes whenever expenses are created, updated, or deleted.



\## 5. System Architecture



The project uses a client-server architecture.



\- The web application communicates with the backend through HTTP requests.

\- The Electron application communicates with the backend through HTTP requests and uses IPC for desktop-specific functions.

\- The Android application communicates with the backend through HTTP requests.

\- The backend manages expense records and provides API responses to all clients.



All three clients share the same expense data through the backend server.



\## 6. Project Directory Structure



```text

ExpenseMate/

├── index.html

├── server\_src/

│   ├── server.js

│   ├── package.json

│   └── expenses.json

├── electron\_src/

│   ├── main.js

│   ├── preload.js

│   └── package.json

├── android\_src/

│   └── Android Studio project files

└── docs/

&#x20;   └── SPECIFICATIONS.md

```



\## 7. Development Environment



\- Operating System: Windows 11

\- Runtime: Node.js

\- Desktop Framework: Electron

\- Mobile Development Environment: Android Studio

\- Android Language: Kotlin

\- Backend Framework: Express.js



\## 8. Project Limitations



\- The application currently uses local JSON file storage rather than a database.

\- The server must be running for clients to access shared expense data.

\- The Android application requires network access to communicate with the server.

\- Android budget warnings are displayed within the application.

