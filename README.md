

\# FinTrack – Personal Finance Manager



FinTrack is an Android-based personal finance management application designed to help users organize their income, track expenses, manage monthly budgets, and understand their financial activity through monthly analytics.



The application provides a simple and intuitive interface for managing personal finances in one place, with locally stored data using Room Database.



\---



\## Project Overview



Managing personal finances can become difficult when income, expenses, and budgets are tracked manually or across different platforms.



FinTrack brings these essential financial management features together in a single Android application. Users can record transactions, monitor their balance, set category-based monthly budgets, and review their financial activity through visual comparisons and expense breakdowns.



\## Problem Statement



People often struggle to maintain a clear record of their daily income and expenses. Manual tracking can lead to inconsistent records, difficulty monitoring spending habits, and limited awareness of monthly financial performance.



Without a centralized system, it becomes challenging to understand where money is being spent and whether spending is within planned limits.



\## Our Solution



FinTrack provides a centralized personal finance management solution where users can:



\- Record and organize income and expenses.

\- Monitor their overall financial balance.

\- Manage monthly budgets for different spending categories.

\- Track spending against budget limits.

\- Review monthly income and expense comparisons.

\- Understand category-wise expense distribution.

\- Manage profile and appearance preferences.



The application uses a local Room Database to store financial records on the device.



\---



\## Key Features



\### 1. Home Dashboard

\- Overview of total financial balance.

\- Separate income and expense summaries.

\- Display of recent transactions.

\- Quick access to adding transactions.

\- Navigation to analytics and other sections.



\### 2. Transaction Management

\- Add income and expense transactions.

\- Enter transaction amount, category, and description.

\- Edit existing transactions.

\- View transaction records.

\- Delete transactions.



\### 3. Budget Management

\- Set monthly budgets for spending categories.

\- Edit existing budget limits.

\- Delete budgets.

\- Track total spending against each budget.

\- View remaining budget amount.

\- Identify when spending exceeds the allocated budget.

\- Monitor budgets for the current month.



\### 4. Analytics \& Reports

\- Monthly financial overview.

\- Current month's income and expense totals.

\- Monthly balance calculation.

\- Income versus expense comparison.

\- Category-wise expense breakdown.

\- Progress indicators for financial comparisons.



\### 5. Profile \& Preferences

\- View and edit profile information.

\- Save name and email preferences.

\- Select currency preference.

\- Choose Light, Dark, or System Default appearance.

\- View application information.



\### 6. Local Data Storage

\- Store transactions and budgets using Room Database.

\- Retrieve financial records locally.

\- Maintain separate transaction and budget data.

\- Support database migration between versions.



\---



\## Technology Stack



| Technology | Purpose |

|---|---|

| Kotlin | Primary programming language |

| XML | Android UI layouts |

| Android Studio | Development environment |

| Room Database | Local data persistence |

| SQLite | Underlying database storage |

| Android Jetpack | Android development libraries |

| Material Components | UI components |

| KSP | Room annotation processing |

| SharedPreferences | Saving user preferences |

| Gradle Kotlin DSL | Build configuration |



\---



\## App Screenshots



\### 1. Home Dashboard



<p align="center">

&#x20; <img src="screenshots-fintrack/home.png" width="260" alt="FinTrack Home Dashboard">

</p>



\### 2. Add Transaction



<p align="center">

&#x20; <img src="screenshots-fintrack/add-transaction.png" width="260" alt="Add Transaction Screen">

</p>



\### 3. Transactions



<p align="center">

&#x20; <img src="screenshots-fintrack/transactions.png" width="260" alt="Transaction History Screen">

</p>



\### 4. Budget Management



<p align="center">

&#x20; <img src="screenshots-fintrack/budgets.png" width="260" alt="Budget Management Screen">

</p>



\### 5. Analytics \& Reports



<p align="center">

&#x20; <img src="screenshots-fintrack/analytics-and-reports.png" width="260" alt="Analytics and Reports Screen">

</p>



\### 6. User Profile



<p align="center">

&#x20; <img src="screenshots-fintrack/profile.png" width="260" alt="FinTrack Profile Screen">

</p>



\---



\## Application Workflow



The following diagram illustrates the main user journey through FinTrack.



```mermaid

flowchart TD

&#x20;   A(\[Launch FinTrack]) --> B\[Home Dashboard]



&#x20;   B --> C\[Add Transaction]

&#x20;   C --> D\[Enter Amount and Details]

&#x20;   D --> E\[Save Transaction]

&#x20;   E --> B



&#x20;   B --> F\[Transactions]

&#x20;   F --> G\[View or Manage Transactions]



&#x20;   B --> H\[Budgets]

&#x20;   H --> I\[Set Monthly Budget]

&#x20;   I --> J\[Track Category Spending]



&#x20;   B --> K\[Analytics and Reports]

&#x20;   K --> L\[Review Monthly Financial Summary]



&#x20;   B --> M\[Profile]

&#x20;   M --> N\[Manage Profile and Preferences]

```



\---



\## Project Architecture



FinTrack follows an activity-based Android architecture using Kotlin for application logic and XML for interface layouts.



The application separates its main screens from its local database components to keep the project organized and maintainable.



\### Architecture Overview



```mermaid

flowchart TD

&#x20;   A\[Android Application] --> B\[Presentation Layer]



&#x20;   B --> C\[MainActivity]

&#x20;   B --> D\[AddTransactionActivity]

&#x20;   B --> E\[TransactionsActivity]

&#x20;   B --> F\[BudgetActivity]

&#x20;   B --> G\[AnalyticsActivity]

&#x20;   B --> H\[ProfileActivity]



&#x20;   C --> I\[Room Database Layer]

&#x20;   D --> I

&#x20;   E --> I

&#x20;   F --> I

&#x20;   G --> I



&#x20;   I --> J\[AppDatabase]

&#x20;   J --> K\[TransactionDao]

&#x20;   J --> L\[BudgetDao]



&#x20;   K --> M\[TransactionEntity]

&#x20;   L --> N\[BudgetEntity]

```



\### Main Components



| Component | Responsibility |

|---|---|

| MainActivity | Dashboard and financial summary |

| AddTransactionActivity | Adding and editing transactions |

| TransactionsActivity | Transaction management screen |

| BudgetActivity | Monthly budget management |

| AnalyticsActivity | Monthly financial analytics |

| ProfileActivity | Profile and application preferences |

| BottomNavigationHelper | Reusable bottom navigation |

| AppDatabase | Room database configuration |

| TransactionDao | Transaction database operations |

| BudgetDao | Budget database operations |



\---



\## Database Design



FinTrack uses Room Database for local storage.



The database name is `fintrack\_database`.



\### Database Entities



\*\*1. TransactionEntity\*\*



Stores individual income and expense records.



| Field | Description |

|---|---|

| id | Auto-generated transaction ID |

| amount | Transaction amount |

| type | Income or Expense |

| category | Transaction category |

| description | Transaction description |

| date | Transaction timestamp |



\*\*2. BudgetEntity\*\*



Stores monthly category-based budget records.



| Field | Description |

|---|---|

| id | Auto-generated budget ID |

| category | Budget category |

| monthlyLimit | Allocated monthly spending limit |

| monthKey | Associated month in YYYY-MM format |



\### Database Relationships



The database contains two independent entities:



\- Transactions

\- Budgets



The budget table uses a unique index on category and monthKey to prevent duplicate budget records for the same category and month.



Room DAOs handle database operations, including inserting, updating, retrieving, calculating totals, and deleting records.



\---



\## Project Structure



```text

FinTrack/

│

├── app/

│   └── src/

│       └── main/

│           ├── java/com/example/fintrack/

│           │   ├── MainActivity.kt

│           │   ├── AddTransactionActivity.kt

│           │   ├── TransactionsActivity.kt

│           │   ├── BudgetActivity.kt

│           │   ├── AnalyticsActivity.kt

│           │   ├── ProfileActivity.kt

│           │   ├── BottomNavigationHelper.kt

│           │   │

│           │   └── data/

│           │       └── database/

│           │           ├── AppDatabase.kt

│           │           ├── TransactionDao.kt

│           │           ├── TransactionEntity.kt

│           │           ├── BudgetDao.kt

│           │           └── BudgetEntity.kt

│           │

│           └── res/

│               ├── drawable/

│               ├── layout/

│               ├── mipmap/

│               ├── values/

│               └── xml/

│

├── screenshots-fintrack/

│   ├── home.png

│   ├── add-transaction.png

│   ├── transactions.png

│   ├── budgets.png

│   ├── analytics-and-reports.png

│   └── profile.png

│

├── build.gradle.kts

├── settings.gradle.kts

└── README.md

```



\---



\## Getting Started



Follow these steps to run FinTrack locally.



\### Prerequisites



\- Android Studio

\- Android SDK

\- JDK compatible with the project configuration

\- Android emulator or physical Android device



\### Installation



\*\*1. Clone the repository\*\*



```bash

git clone https://github.com/hiratabassum1039-cloud/FinTrack.git

```



\*\*2. Open the project\*\*



Open the cloned FinTrack folder in Android Studio.



\*\*3. Sync Gradle\*\*



Allow Android Studio to download the required dependencies and complete Gradle synchronization.



\*\*4. Run the application\*\*



\- Select an Android emulator or connected device.

\- Click the Run button in Android Studio.

\- Wait for the application to build and launch.



\### Minimum Android Version



\- Minimum SDK: 24

\- Target SDK: 37

\- Compile SDK: 37



\---



\## Future Improvements



Potential enhancements for future versions include:



\- Advanced transaction search and filtering.

\- Custom date-range financial reports.

\- Data export and backup options.

\- More detailed financial insights.

\- Improved budget notifications.

\- Cloud synchronization and multi-device support.



\---



\## Author



\*\*Hira Tabassum\*\*



BS Computer Science Student  

University of Education, Lahore



\- GitHub: \[hiratabassum1039-cloud](https://github.com/hiratabassum1039-cloud)

\- LinkedIn: \[Hira Tabassum](https://www.linkedin.com/in/hira-tabassum/)



\---



\## Project Repository



\[FinTrack – GitHub Repository](https://github.com/hiratabassum1039-cloud/FinTrack)



\---



<p align="center">

&#x20; <b>FinTrack – Take Control of Your Finances.</b>

</p>



