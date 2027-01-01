\# ExpenseMate



ExpenseMate is a personal expense tracking application developed as a term project. It allows users to record, manage, and monitor expenses across web, desktop, and Android platforms.
The motivation behind ExpenseMate is to make personal expense management easier and more convenient. Many people find it difficult to keep track of their daily spending, maintain organized expense records, and monitor their budgets consistently. ExpenseMate addresses these problems by providing a centralized application where users can record, manage, and review their expenses across web, desktop, and Android platforms.


## Project Presentation

[![ExpenseMate Presentation](https://img.youtube.com/vi/VPvFuWX1HeY/0.jpg)](https://youtu.be/VPvFuWX1HeY)


\## Features



\### Web Application

\- Add, edit, and delete expenses.

\- View expense history.

\- Filter expenses by category and date.

\- Calculate total spending.

\- View monthly spending summaries.



\### Electron Desktop Application

\- All web application expense management features.

\- Local activity logging using Electron IPC.

\- Read saved activity logs.

\- Export expenses as CSV files.



\### Android Application

\- Add and view expenses.

\- Refresh expense data from the server.

\- View total spending.

\- Set a monthly budget.

\- Display budget warnings when spending reaches or exceeds the budget.



\## Technologies



\- HTML, CSS, JavaScript

\- Node.js and Express.js

\- Electron

\- Kotlin

\- Android Studio

\- Jetpack Compose

\- JSON



\## Requirements



\- Node.js

\- npm

\- Android Studio (for the Android application)



\## Installation and Execution



\### 1. Start the Backend Server



Open a terminal in the `server\_src` directory and run:



```bash

npm install

node server.js

```



The server runs at:



`http://127.0.0.1:3000`



\### 2. Run the Web Application



Open a browser and visit:



`http://127.0.0.1:3000`



\### 3. Run the Electron Application



Open another terminal in the `electron\_src` directory and run:



```bash

npm install

npm start

```



Make sure the backend server is running first.



\### 4. Run the Android Application



1\. Open the `android\_src` project in Android Studio.

2\. Start an Android emulator.

3\. Run the application.



Make sure the backend server is running. The Android emulator connects to the host computer through `10.0.2.2`.



\## Project Structure



```text

ExpenseMate/

├── index.html

├── README.md

├── server\_src/

├── electron\_src/

├── android\_src/

└── docs/

&#x20;   └── SPECIFICATIONS.md

```



\## API Endpoints



| Method | Endpoint | Description |

|---|---|---|

| GET | `/api/expenses` | Retrieve expenses |

| POST | `/api/expenses` | Add an expense |

| PUT | `/api/expenses/:id` | Update an expense |

| DELETE | `/api/expenses/:id` | Delete an expense |

| GET | `/api/expenses/summary?month=YYYY-MM` | Retrieve monthly summary |



\## Developer



\- Name: 賴健成

\- Student ID: 413854729

\- Course: Computer Science and Information Engineering (English-taught)

\- Project: ExpenseMate



\## Notes



ExpenseMate uses a shared Node.js backend and JSON file storage. The server must remain running while using the clients.

