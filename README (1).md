<h1 align="center">BurnOut</h1>

<p align="center">
  A Java desktop app that helps working students manage their <b>schedules</b>, <b>tasks</b>, and <b>money</b> in one place.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-8%2B-ED8B00?logo=openjdk&logoColor=white" alt="Java 8 or newer">
  <img src="https://img.shields.io/badge/GUI-Java%20Swing-blue" alt="Java Swing GUI">
  <img src="https://img.shields.io/badge/Storage-Text%20File-lightgrey" alt="Text file storage">
  <img src="https://img.shields.io/badge/Libraries-None-brightgreen" alt="No external libraries">
</p>

## Table of Contents

- [About](#about)
- [Features](#features)
- [Getting Started](#getting-started)
- [How to Use](#how-to-use)
- [Technologies Used](#technologies-used)
- [OOP Concepts](#oop-concepts)
- [Project Structure](#project-structure)
- [Known Limitations](#known-limitations)
- [Possible Next Steps](#possible-next-steps)
- [Meet the Team](#meet-the-team)

## About

Working students have to juggle classes, work shifts, deadlines, and spending. Keeping these in separate places makes it easy to miss a deadline, double-book your time, or lose track of your money.

**BurnOut** brings them together. You can:

- Plan your class and work schedules and see when they overlap
- Track tasks and deadlines
- Record your income and expenses and see your remaining balance
- View weekly or monthly summaries
- Close the app and come back later. Your records are saved automatically.

**Who is it for?** Working students, and students who balance school with other responsibilities.

## Features

Click a feature to expand it.

<details open>
<summary><b>Start Page</b></summary>

- A welcome screen shown every time the program opens
- New users create their profile here. Returning users are welcomed back and press **Continue**.
- The **Start Page** button at the bottom of the sidebar takes you back at any time

</details>

<details>
<summary><b>Schedule and Conflict Manager</b></summary>

- Add, view, update, and delete schedules
- Manage class and work schedules
- Times are chosen and shown in 12-hour format (for example 8:00 AM, 2:30 PM)
- Schedules are kept in date and time order, with the length of each one shown
- Search by title and filter by class, work, or conflicts only
- Detects overlapping schedules

</details>

<details>
<summary><b>Task and Deadline Manager</b></summary>

- Add, view, search, update, and delete tasks
- Set task priorities
- Track deadlines and completion status
- Mark tasks as completed, or back to pending if it was a mistake
- Filter by pending, completed, high priority, or overdue

</details>

<details>
<summary><b>Income and Expense Manager</b></summary>

- Record salary and other sources of income
- Add and categorize daily expenses
- Choose the date of each record (it starts as today)
- View income and expense records
- Delete a wrong income or expense record
- See your remaining balance

</details>

<details>
<summary><b>Weekly / Monthly Summary</b></summary>

- View completed and pending tasks
- Review class and work schedules
- Check total income and expenses
- View the remaining balance

</details>

<details>
<summary><b>User Profile</b></summary>

- Enter and update your name, program, school, and workplace
- Delete your profile. This removes the profile and **all** saved records after you type `DELETE` to confirm.

</details>

## Getting Started

**You need:** Java JDK 8 or newer. Check with `java -version` and `javac -version`. No other libraries are needed.

**1. Get the code**

```bash
git clone https://github.com/<your-username>/<your-repo>.git
cd <your-repo>
```

**2. Run it**

Open a terminal inside the `BurnOut` folder, then:

| System | Command |
|--------|---------|
| Windows | Double-click `scripts\run.bat`, or type `scripts\run.bat` |
| macOS / Linux | `sh scripts/run.sh` |

The script compiles the code and opens the app.

<details>
<summary><b>Run it manually instead</b></summary>

**macOS / Linux**

```bash
mkdir -p out
javac -d out $(find src -name "*.java")
java -cp out burnout.app.BurnOutApp
```

**Windows**

```bat
mkdir out
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt
java -cp out burnout.app.BurnOutApp
```

</details>

<details>
<summary><b>Console version</b></summary>

BurnOut also has the original text-based version. After compiling as shown above, run:

```bash
java -cp out burnout.app.BurnOut
```

Both versions use the same data file (`burnout_data.txt`), so records created in one appear in the other. In the console version you can type times like `9:00 AM`, `2:30pm`, or `14:30`.

</details>

## How to Use

1. **First run:** the start page asks you to create your profile (name, program, school, workplace).
2. **Use the sidebar** to open Schedules, Tasks, Finance, Summary, or Profile.
3. **Your work is saved automatically** after every action and when you close the window.
4. **Start fresh:** open Profile and press **Delete My Profile**. This deletes `burnout_data.txt` for you.

> Times are shown as AM/PM but saved in 24-hour form (`HH:MM`) in `burnout_data.txt`.

## Technologies Used

| Technology | Purpose |
|------------|---------|
| Java | Main programming language |
| Java Swing | Graphical user interface |
| Object-Oriented Programming | Organizes the system into classes and objects |
| Text file handling | Saves and loads user records (`burnout_data.txt`) |
| Git and GitHub | Version control and teamwork |

## OOP Concepts

<details>
<summary><b>Abstraction</b></summary>

- `Schedule` is an abstract class. You cannot create a plain `Schedule`, only a class or work schedule. It declares the abstract method `getType()`.
- `Page` is an abstract base class for every screen in the GUI.
- `AppContext` is an interface that lists what each screen may ask of the main window (save, update user info, delete profile, show start page). `MainPanel` implements it.

</details>

<details>
<summary><b>Inheritance</b></summary>

- `ClassSchedule` and `WorkSchedule` extend `Schedule`.
- `SchedulePage`, `TaskPage`, `FinancePage`, and `SummaryPage` extend `Page`.

</details>

<details>
<summary><b>Polymorphism</b></summary>

- `ClassSchedule` and `WorkSchedule` each override `getType()` and `displaySchedule()`, so the same call behaves differently for each kind of schedule.

</details>

<details>
<summary><b>Encapsulation</b></summary>

- Fields such as a schedule's title, date, and times are `private`, and are read and changed through getters and setters (for example `getTitle()` and `setTitle()`).

</details>

## Project Structure

```
BurnOut/
├── src/burnout/
│   ├── app/       BurnOutApp (GUI entry point), BurnOut (console entry point)
│   ├── model/     Schedule, ClassSchedule, WorkSchedule, Task, Income, Expense, User, Summary
│   ├── service/   ScheduleManager, TaskManager, FinanceManager, FileManager
│   ├── ui/        MainPanel, pages, Theme, FormDialog, Pickers, TableCard
│   └── util/      TimeUtil, InputHelper
├── docs/          FIGMA_DESIGN.md, screenshots/
├── scripts/       run.sh, run.bat
└── .gitignore
```

The UI design is described in [docs/FIGMA_DESIGN.md](docs/FIGMA_DESIGN.md).

## Known Limitations

- The app supports **one profile** at a time.
- Records are stored in a plain text file (`burnout_data.txt`) that is not encrypted.
- Deleting a profile removes all saved records and cannot be undone.

## Possible Next Steps

- Support more than one profile
- Protect saved data (for example with a password)

## Meet the Team

We are the developers behind BurnOut.

<details open>
<summary><b>James Marky G. Pagayunan</b></summary>

- **Role:** _Add role_
- **GitHub:** [@username](https://github.com/username)
- **Contributions:** _Add what you worked on_

</details>

<details open>
<summary><b>Andres Louie Evangelio</b></summary>

- **Role:** _Add role_
- **GitHub:** [@username](https://github.com/username)
- **Contributions:** _Add what you worked on_

</details>

<details open>
<summary><b>Jose Angelo Baayer</b></summary>

- **Role:** _Add role_
- **GitHub:** [@username](https://github.com/username)
- **Contributions:** _Add what you worked on_

</details>
