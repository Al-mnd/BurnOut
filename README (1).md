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

## How to Use

1. **First run:** the start page asks you to create your profile (name, program, school, workplace).
2. **Use the sidebar** to open Schedules, Tasks, Finance, Summary, or Profile.
3. **Your work is saved automatically** after every action and when you close the window.
4. **Start fresh:** open Profile and press **Delete My Profile**. This deletes `burnout_data.txt` for you.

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
## Meet the Team

We are the developers behind BurnOut.

<details>
<summary><strong>James Marky G. Pagayunan</strong></summary>

- **GitHub:** [@Markynetic](https://github.com/Markynetic)
- **Contributions:** Add your contributions here.

</details>

<details>
<summary><strong>Andres Louie Evangelio</strong></summary>

- **GitHub:** [@Al-mnd](https://github.com/Al-mnd)
- **Contributions:** Add your contributions here.

</details>

<details>
<summary><strong>Jose Angelo Baayer</strong></summary>

- **GitHub:** [@25-00495JoseAngeloBayer](https://github.com/25-00495JoseAngeloBayer)
- **Contributions:** Add your contributions here.

</details>

- **GitHub:** [@25-00495JoseAngeloBayer](https://github.com/25-00495JoseAngeloBayer)
- **Contributions:** Add what you worked on.

\</details>

