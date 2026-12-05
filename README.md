<div align="center">

# BurnOut

### A Java-Based Working Student Management System

<p><em>Organize your school and work schedules, manage tasks, and keep track of your finances in one application.</em></p>

<p>
  <img src="https://img.shields.io/badge/Language-Java-orange?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java">
  <img src="https://img.shields.io/badge/Concept-OOP-blue?style=for-the-badge" alt="Object-Oriented Programming">
  <img src="https://img.shields.io/badge/Storage-Text%20Files-success?style=for-the-badge" alt="Text File Storage">
  <img src="https://img.shields.io/badge/Platform-Desktop-lightgrey?style=for-the-badge" alt="Desktop Application">
</p>

</div>

---

## 📑 Table of Contents

<details open>
<summary><strong>Explore the README</strong></summary>

- [About the Project](#-about-the-project)
  - [Project Objectives](#project-objectives)
- [Key Features](#-key-features)
- [Target Users](#-target-users)
- [Object-Oriented Programming Principles](#-object-oriented-programming-principles)
  - [Other Java Concepts Applied](#other-java-concepts-applied)
- [Project Structure](#-project-structure)
  - [Main Classes](#main-classes)
- [Technologies Used](#-technologies-used)
- [How to Run the Program](#-how-to-run-the-program)
  - [Prerequisites](#prerequisites)
  - [Running the Application](#running-the-application)
- [System Workflow](#-system-workflow)
- [Project Limitations](#-project-limitations)
- [Future Improvements](#-future-improvements)
- [Team Members and Contributions](#-team-members-and-contributions)
- [Acknowledgment](#-acknowledgment)
- [GitHub Repository](#-github-repository)

</details>

---

## 📌 About the Project

**BurnOut** is a Java-based management system designed to help working students organize their academic responsibilities, work schedules, tasks, deadlines, and finances in one application.

Working students often need to balance attending classes, completing academic requirements, working scheduled shifts, and managing personal expenses. Keeping track of these responsibilities can become difficult, especially when schedules overlap, deadlines approach, or expenses are not properly monitored.

BurnOut addresses these challenges by providing tools for managing class and work schedules, identifying schedule conflicts, tracking academic and work-related tasks, recording income and expenses, and viewing weekly or monthly summaries. The application uses text-file handling to save and retrieve records so that information remains available after the program is closed.

The project is developed using Java and Object-Oriented Programming (OOP) principles. It is intended as a single-user, locally stored application.

### 🎯 Project Objectives

The main objective of BurnOut is to develop a Java-based application that helps working students organize their schedules, manage their tasks, track their income and expenses, and monitor their overall workload and finances.

Specifically, the project aims to:

- Allow users to enter and update their general information, such as name, program, school, and workplace.
- Allow users to manage their class and work schedules.
- Help users identify conflicts between their school and work schedules.
- Allow users to create, update, delete, prioritize, and monitor academic and work-related tasks.
- Allow users to track task deadlines and completion status.
- Allow users to record their salary or other sources of income.
- Allow users to record and categorize their daily expenses.
- Calculate the user's remaining balance based on income and expenses.
- Generate weekly or monthly summaries of tasks, schedules, income, and expenses.
- Save and retrieve records using text-file handling.

---

## ✨ Key Features

BurnOut is designed around the following main features:

| Feature | Description |
| --- | --- |
| **Schedule Manager** | Allows users to add, view, update, and delete class and work schedules. |
| **Schedule Conflict Detection** | Checks whether class and work schedules overlap. |
| **Task Manager** | Allows users to add, view, search, update, and delete academic and work-related tasks. |
| **Deadline and Priority Tracking** | Helps users monitor task deadlines, set priorities, and track completion status. |
| **Income Manager** | Allows users to record their salary and other sources of income. |
| **Expense Manager** | Allows users to record daily expenses and organize them by categories such as food, transportation, school, bills, and others. |
| **Balance Calculator** | Calculates the remaining balance based on recorded income and expenses. |
| **Weekly/Monthly Summary** | Displays summaries of tasks, schedules, income, expenses, and remaining balance. |
| **User Profile** | Allows users to enter, view, and update general information such as name, program, school, and workplace. |
| **Text-File Data Storage** | Saves and retrieves user records through local text files. |

---

## 🎯 Target Users

BurnOut is intended for people who need to manage academic or work responsibilities alongside other commitments.

| Target User | How They Can Use the System |
| --- | --- |
| **Working Students** | Manage school schedules, work schedules, tasks, deadlines, salary, and expenses in one system. |
| **Students with Multiple Responsibilities** | Organize schedules, tasks, and finances in one application. |

---

## 🧩 Object-Oriented Programming Principles

BurnOut applies the fundamental principles of Object-Oriented Programming to organize its classes, represent system records, and manage its operations.

| OOP Principle | Application in BurnOut |
| --- | --- |
| **Encapsulation** | Keeps important attributes, such as task information, schedule details, income, and expenses, private. Getter and setter methods provide controlled access to these attributes. |
| **Inheritance** | Uses a general `Schedule` class as a parent class for `ClassSchedule` and `WorkSchedule`. |
| **Polymorphism** | Allows different schedule types to use common methods from the `Schedule` class while providing their own implementations when necessary. |
| **Abstraction** | Places common details and operations in appropriate classes so the system can handle more complex operations through simpler methods. |

### ☕ Other Java Concepts Applied

Aside from the four fundamental OOP principles, BurnOut also demonstrates other Java programming concepts.

| Programming Concept | Application in BurnOut |
| --- | --- |
| **Classes and Objects** | Uses classes to represent tasks, schedules, income, expenses, and users. Objects represent individual records. |
| **Methods** | Organizes operations such as adding, viewing, searching, updating, deleting, calculating balances, checking schedule conflicts, and generating summaries. |
| **Exception Handling** | Handles invalid input, incorrect data formats, and file-related errors to help prevent the application from crashing. |
| **Arrays/Data Handling** | Uses arrays or other appropriate data structures to temporarily store and organize tasks, schedules, income, and expenses. |
| **File Handling** | Uses text files to save and retrieve user records so that information is retained after the application is closed. |

---

## 🗂️ Project Structure

The following is a suggested general organization based on the classes and responsibilities described in the BurnOut project proposal. The actual folders and filenames may differ depending on the team's implementation.

```text
BurnOut/
├── src/
│   └── main/
│       └── java/
│           └── burnout/
│               ├── Main.java
│               ├── Schedule.java
│               ├── ClassSchedule.java
│               ├── WorkSchedule.java
│               ├── Task.java
│               ├── FinanceManager.java
│               ├── FileManager.java
│               └── User.java
├── data/
│   └── (local text data files)
├── .gitignore
└── README.md
```

### 📦 Main Classes

The following classes are identified in the project proposal. `ClassSchedule` and `WorkSchedule` are included as proposed subclasses of `Schedule`.

| Class | Purpose |
| --- | --- |
| **`Schedule`** | Represents class and work schedules and detects overlapping schedules. |
| **`ClassSchedule`** | Represents a user's class schedule and extends the general `Schedule` class. |
| **`WorkSchedule`** | Represents a user's work schedule and extends the general `Schedule` class. |
| **`Task`** | Represents an academic or work-related task with a deadline, priority, and completion status. |
| **`FinanceManager`** | Handles income, expenses, balance calculations, and financial summaries. |
| **`FileManager`** | Handles saving and loading system records using text files. |
| **`User`** | Stores the user's general information, such as name, program, school, and workplace. |

The project proposal notes that the classes may be changed as development continues.

---

## 🛠️ Technologies Used

| Technology | Purpose |
| --- | --- |
| **Java** | Main programming language used to develop the application. |
| **Object-Oriented Programming (OOP)** | Organizes the system through classes, objects, encapsulation, inheritance, polymorphism, and abstraction. |
| **Text Files** | Store and retrieve user profile, schedule, task, income, and expense records locally. |
| **Java Exception Handling** | Handles invalid inputs, incorrect data formats, and file-related errors. |
| **Arrays and Data Structures** | Temporarily organize and manage system records. |
| **Git and GitHub** | Support version control and collaborative project development. |

---

## 🚀 How to Run the Program

### 📋 Prerequisites

Before running BurnOut, make sure you have:

- A Java Development Kit (JDK) compatible with the project's source code.
- A Java IDE or code editor that supports Java, such as Visual Studio Code.
- The BurnOut project folder, including its Java source files.
- Access to the project's required local data files, if they have already been created.

### ▶️ Running the Application

1. Clone or download the BurnOut repository.
2. Open the project folder in Visual Studio Code or another Java IDE.
3. Make sure the required JDK and Java extensions are installed and configured.
4. Locate the main Java class containing the program's entry point.
5. Run the main class to start the application.

*Note: The exact run commands and setup steps should be updated to match the final project structure and implementation.*

---

## 🔄 System Workflow

The general operation of BurnOut follows this process:

1. The user launches the application.
2. The system loads previously saved data from local text files.
3. The system checks whether a user profile exists. If none is found, the user enters their general information.
4. The system displays the main menu.
5. The user selects a feature:
   - Schedule Management
   - Task Management
   - Finance Management
   - Weekly/Monthly Summary
   - User Profile
6. The user enters or selects the information needed for the chosen operation.
7. The system validates the input and processes the request. Schedule operations also include checking for overlapping schedules.
8. The system displays the result of the operation.
9. Changes are saved to the local data files.
10. The user can return to the main menu or exit the application.

---

## ⚠️ Project Limitations

Based on the BurnOut project proposal, the system has the following limitations:

- The system will not include online account registration or login.
- User data will be stored locally using text files and will not use cloud storage or an online database.
- The system is designed for single-user use and will not support multiple users accessing the same records simultaneously.
- Salary, income, and expenses must be entered manually.
- The system will not connect to banks, e-wallets, or payment services.

---

## 🌱 Future Improvements

The following enhancements may be considered for future versions of BurnOut:

- Add more detailed schedule views to make class and work commitments easier to review.
- Improve schedule conflict notifications and make overlapping schedules easier to identify.
- Add more filtering and sorting options for tasks, deadlines, and priorities.
- Provide additional financial summaries and expense breakdowns.
- Improve the user interface and make system information easier to navigate.
- Add optional data backup and restore features while retaining local file storage.

*These are possible future enhancements and are not presented as existing features.*

---

## 👥 Team Members and Contributions

The following contributions are based on the team's project proposal.

| Team Member | Assigned Contribution |
| --- | --- |
| **Bayer, Jose Angelo M.** | Works with the team in planning, designing, coding, testing, debugging, documentation, and presentation. Takes the lead in preparing the project proposal, README, final documentation, UML/class diagram, and screenshots. Assists in developing the User Profile, File Handling, and Summary features and helps other members with their assigned features when needed. |
| **Evangelio, Andres Louie A.** | Works with the team in planning, designing, coding, testing, debugging, documentation, and presentation. Takes the lead in coordinating tasks, monitoring deadlines, managing the GitHub repository, and developing the Schedule and Task Management features. Assists other members with coding, testing, debugging, documentation, and presentation when needed. |
| **Pagayunan, James Marky G.** | Works with the team in planning, designing, coding, testing, debugging, documentation, and presentation. Takes the lead in developing the main Java classes and implementing OOP concepts. Assists in developing the Finance, Schedule, Task, File Handling, and User Profile features and helps other members with coding, debugging, testing, and documentation when needed. |

---

## 🙏 Acknowledgment

We would like to thank our instructor for the guidance, support, and advice provided throughout the development of BurnOut.

We also thank Batangas State University for giving us the opportunity to apply our knowledge of Java programming and Object-Oriented Programming in developing a system that addresses the needs of working students.

Lastly, we would like to express our gratitude to all BurnOut team members for their contributions to the planning, programming, testing, documentation, and presentation of the project.
