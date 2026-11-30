# Expense Tracker

An Android app for recording daily expenses and seeing where your money goes. It can also read M-Pesa confirmation messages and turn them into expenses automatically. Built with Kotlin as a class project for [course name], [university].

## Features

- **M-Pesa SMS parsing:** reads M-Pesa transaction messages and extracts the amount, recipient or merchant, date, time, and transaction code
- **Automatic import:** parsed messages are saved as expenses without manual typing, and duplicates are skipped using the transaction code
- Add an expense manually with an amount, category, date, and optional note
- View all expenses in a scrollable list
- Delete expenses you no longer need
- See a summary of total spending and spending per category
- All data is stored locally on the device, so it works offline

## M-Pesa Integration

The app reads M-Pesa confirmation messages from the device's inbox and parses them using regular expressions.

1. The user grants SMS read permission on first launch.
2. The app scans messages from the M-Pesa sender.
3. Each message is matched against patterns for sent money, paid till or paybill, withdrawals, and airtime purchases.
4. The amount, recipient, date, and transaction code are extracted.
5. The result is saved to the Room database as an expense, and the transaction code prevents the same message from being imported twice.

**Privacy:** SMS content is processed on the device only. Nothing is uploaded or shared.

## Tech Stack

| Area | Technology |
|---|---|
| Language | Kotlin |
| UI | XML layouts, Material Design components, RecyclerView |
| Architecture | MVVM (ViewModel + LiveData) |
| Local storage | Room (SQLite) |
| SMS parsing | Android SMS content provider + Regex |
| Min SDK | API 26 (Android 8.0) |

## Project Structure

    app/src/main/java/com/example/expensetracker/
    ├── data/          # Room entity, DAO, and database
    ├── repository/    # Repository that wraps the DAO
    ├── sms/           # M-Pesa message reader and parser
    ├── viewmodel/     # ExpenseViewModel
    └── ui/            # Activities, adapters, and layouts

## Getting Started

### Prerequisites

- Android Studio (latest stable version)
- JDK 17
- An Android device running Android 8.0 or higher (a physical device is best for testing M-Pesa parsing, since emulators don't have real M-Pesa messages)

### Run the app

1. Clone the repository:

       git clone https://github.com/<your-username>/expense-tracker.git

2. Open the project in Android Studio.
3. Wait for Gradle to finish syncing.
4. Select a device and click **Run**.
5. When prompted, allow SMS permission to enable M-Pesa import.

## How It Works

1. Expenses come from two sources: manual entry or parsed M-Pesa messages.
2. The ViewModel passes each expense to the repository, which saves it to the Room database.
3. The list screen observes the database through LiveData, so new expenses appear automatically.
4. The summary screen queries Room for totals, grouped by category.

## Screenshots


## Planned Improvements

- Edit existing expenses
- Filter by date range or category
- Charts for spending by category
- Auto-categorise M-Pesa transactions by merchant
- Export expenses to CSV

## Author

Jackline Kemunto Isaaka


## License

This project was created for educational purposes.
