<div align="center">
<a name="burnout-top"></a>

# 🔥 BurnOut

**A desktop management system for working students**

Keep class schedules, work shifts, tasks, and personal finances together in one place.

<p>
  <img src="https://img.shields.io/badge/Java-Desktop%20App-orange?style=flat-square&logo=openjdk&logoColor=white" alt="Java desktop app">
  <img src="https://img.shields.io/badge/Interface-Java%20Swing-4267A9?style=flat-square" alt="Java Swing">
  <img src="https://img.shields.io/badge/Storage-Local%20Text%20File-64748B?style=flat-square" alt="Local text file storage">
  <img src="https://img.shields.io/badge/Project-OOP-64748B?style=flat-square" alt="Object-oriented programming">
</p>

<p align="center">
  <a href="#burnout-about">📌 About</a> &nbsp;·&nbsp;
  <a href="#burnout-features">✨ Features</a> &nbsp;·&nbsp;
  <a href="#burnout-screenshots">🖥️ Screenshots</a> &nbsp;·&nbsp;
  <a href="#burnout-uml">🧩 UML</a> &nbsp;·&nbsp;
  <a href="#burnout-getting-started">🚀 Get Started</a>
</p>

</div>

---

<a name="burnout-about"></a>
## 📌 About

Working students often have to balance class schedules, work shifts, school requirements, deadlines, and everyday expenses. BurnOut was created to make those responsibilities easier to organize without having to keep separate records for each one.

With BurnOut, users can manage their profile, check class and work schedules, keep track of tasks, record income and expenses, and review summaries of their activities. The project is written in Java and demonstrates Object-Oriented Programming concepts through a set of feature classes and a Java Swing desktop interface.

BurnOut also includes a console-based version. Both entry points use the same feature classes and local data file.

<a name="burnout-features"></a>
## ✨ Features

The main sections below can be expanded to see what each part of the system does.

<details>
<summary><strong>👤 Profile Management</strong></summary>

Stores the user's name, program, school, and workplace. Users can view and update their profile information.

</details>

<details>
<summary><strong>🗓️ Schedule Management</strong></summary>

Allows users to add, view, update, and delete class schedules and work shifts. The schedule page includes search and filtering options, and overlapping schedules are identified as conflicts.

</details>

<details>
<summary><strong>✅ Task Management</strong></summary>

Allows users to create, update, and delete academic or work-related tasks. Each task has a deadline, a priority (High, Medium, or Low), and a status (Pending or Completed). Users can change task priority, update task status, and filter the task list.

</details>

<details>
<summary><strong>💰 Finance Management</strong></summary>

Records income and expenses, displays saved records, and calculates total income, total expenses, and the remaining balance. Expense categories include Food, Transportation, School, Bills, and Others.

</details>

<details>
<summary><strong>📊 Weekly and Monthly Summary</strong></summary>

Provides a selected-period overview of completed and pending tasks, upcoming deadlines, class and work schedules, income, expenses, and remaining balance. Users can also view all records.

</details>

<details>
<summary><strong>💾 Local Data Saving</strong></summary>

Saves the user's profile, schedules, tasks, income, and expenses in `burnout_data.txt`. The application loads the saved records when it starts.

</details>

---

<a name="burnout-screenshots"></a>
## 🖥️ Screenshots

A few views from the desktop application are shown below. Select a screenshot to open the full-size image.

<details open>
<summary><strong>View application screenshots</strong></summary>

<table>
  <tr>
    <td align="center" width="50%">
      <strong>👋 Startup Page</strong><br>
      <a href="src/burnout/docs/Profile/Startup%20Page.png">
        <img src="src/burnout/docs/Profile/Startup%20Page.png" alt="BurnOut startup page" width="420">
      </a>
    </td>
    <td align="center" width="50%">
      <strong>🗓️ Schedule Dashboard</strong><br>
      <a href="src/burnout/docs/Schedule/Schedule%20Dashboard.png">
        <img src="src/burnout/docs/Schedule/Schedule%20Dashboard.png" alt="Schedule dashboard" width="420">
      </a>
    </td>
  </tr>
  <tr>
    <td align="center" width="50%">
      <strong>✅ Task Dashboard</strong><br>
      <a href="src/burnout/docs/Task/Task%20Dashboard.png">
        <img src="src/burnout/docs/Task/Task%20Dashboard.png" alt="Task dashboard" width="420">
      </a>
    </td>
    <td align="center" width="50%">
      <strong>💰 Finance Dashboard</strong><br>
      <a href="src/burnout/docs/Finance/Finance%20Updated%20Dashboard.png">
        <img src="src/burnout/docs/Finance/Finance%20Updated%20Dashboard.png" alt="Finance dashboard" width="420">
      </a>
    </td>
  </tr>
  <tr>
    <td align="center" colspan="2">
      <strong>📊 Summary Dashboard</strong><br>
      <a href="src/burnout/docs/Summary/Summary%20Dashboard.png">
        <img src="src/burnout/docs/Summary/Summary%20Dashboard.png" alt="Summary dashboard" width="560">
      </a>
    </td>
  </tr>
</table>

</details>

---

<a name="burnout-uml"></a>
## 🧩 UML Diagram

The class diagram gives an overview of how BurnOut's entry points, user interface, feature managers, data classes, and file handling are organized.

<details>
<summary><strong>Open the UML class diagram</strong></summary>

<p align="center">
  <a href="src/burnout/docs/UML/UML.png">
    <img src="src/burnout/docs/UML/UML.png" alt="BurnOut UML class diagram" width="900">
  </a>
</p>

<p align="center"><sub>Select the diagram to view the full-size image.</sub></p>

</details>

## 🔄 How the System Works

<ol>
  <li>BurnOut starts and checks for saved information in <code>burnout_data.txt</code>.</li>
  <li>If no profile is found, the user sets up a profile. Otherwise, the saved profile and records are loaded.</li>
  <li>In the desktop version, the user selects a section from the main navigation panel.</li>
  <li>The selected page works with its corresponding manager to add, display, update, or remove records.</li>
  <li>Schedule entries are checked for time overlaps. Tasks and financial records are included in their respective summaries.</li>
  <li>Changes are saved to the local data file. The desktop version also saves when its window is closed.</li>
</ol>

---

## 🧠 Object-Oriented Programming

<details>
<summary><strong>🧠 See how OOP is applied</strong></summary>

| Principle | Application in BurnOut |
| --- | --- |
| **Encapsulation** | Model classes keep their fields private and provide methods to read or update information. |
| **Inheritance** | `ClassSchedule` and `WorkSchedule` extend the abstract `Schedule` class and reuse its common fields and behavior. |
| **Polymorphism** | The schedule subclasses provide their own implementations of methods such as `getType()` and `displaySchedule()`. |
| **Abstraction** | The abstract `Schedule` class defines the shared structure and behavior for different schedule types. |

The project also uses Java collections, exception handling, the Java Date and Time API, and file input/output to manage records and save data.

</details>

---

## 📁 Project Structure

<details>
<summary><strong>📂 Show source folder layout</strong></summary>

```text
BurnOut/
├── src/
│   └── burnout/
│       ├── docs/
│       │   ├── Finance/
│       │   ├── Profile/
│       │   ├── Schedule/
│       │   ├── Summary/
│       │   ├── Task/
│       │   └── UML/
│       │       └── UML.png
│       ├── features/
│       │   ├── ClassSchedule.java
│       │   ├── WorkSchedule.java
│       │   ├── Schedule.java
│       │   ├── ScheduleManager.java
│       │   ├── Task.java
│       │   ├── TaskManager.java
│       │   ├── Income.java
│       │   ├── Expense.java
│       │   ├── FinanceManager.java
│       │   ├── User.java
│       │   ├── FileManager.java
│       │   ├── Summary.java
│       │   ├── InputHelper.java
│       │   └── TimeUtil.java
│       ├── main/
│       │   ├── BurnOut.java
│       │   └── BurnOutApp.java
│       └── ui/
│           ├── MainPanel.java
│           ├── StartupPage.java
│           ├── ProfilePage.java
│           ├── SchedulePage.java
│           ├── TaskPage.java
│           ├── FinancePage.java
│           ├── SummaryPage.java
│           └── supporting UI classes
├── .gitignore
└── README.md
```

</details>

## 🛠️ Technologies

| Technology | Use in the Project |
| --- | --- |
| **Java** | Main programming language. |
| **Java Swing and AWT** | Build the graphical desktop interface. |
| **Java Collections** | Organize schedules, tasks, income records, and expense records. |
| **Java Date and Time API** | Handle schedule dates, task deadlines, and financial record dates. |
| **Java File I/O** | Save and load information from a local text file. |
| **Git and GitHub** | Version control and project collaboration. |

---

<a name="burnout-getting-started"></a>
## 🚀 Getting Started

### 📋 Requirements

- Java Development Kit (JDK) installed on your computer.
- A Java IDE or terminal that can run `javac` and `java`.
- The BurnOut repository cloned or downloaded to your computer.

The project uses plain Java source files and does not require Maven or Gradle.

### 1️⃣ Clone the repository

```bash
git clone https://github.com/Al-mnd/BurnOut.git
cd BurnOut
```

### 2️⃣ Compile the source files (Windows PowerShell)

Run these commands from the repository's root folder:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
$javaFiles = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -d out $javaFiles
```

### 3️⃣ Run the desktop application

```powershell
java -cp out burnout.main.BurnOutApp
```

To run the console version instead:

```powershell
java -cp out burnout.main.BurnOut
```

---

## 💾 Data Storage

BurnOut stores the profile, schedules, tasks, income, and expenses in a local text file named `burnout_data.txt`. The file is created in the application's working directory when data is saved. Running the commands above from the repository root keeps the data file in that folder.

The application does not use an online database or cloud account. Keep a separate copy of `burnout_data.txt` when backing up your records or moving the project to another computer.

## ⚠️ Current Limitations

- The system is intended for one user's records at a time.
- Data is stored locally and is not synchronized between devices.
- Income and expenses are entered manually; the application does not connect to banks, e-wallets, or payment services.
- There is no online account or cloud-based storage.

## 🌱 Possible Future Improvements

These are ideas for a later version, not features currently presented as complete:

- Add backup and restore options for the local data file.
- Add export options for schedules, tasks, and financial records.
- Provide more ways to review spending and workload trends.
- Expand input validation and testing of edge cases.

## 👥 Team

**Team No. 8 — Moron Three**

| Member | Main Contributions |
| --- | --- |
| **Bayer, Jose Angelo M.** | Project proposal and documentation; UML diagram and screenshots; User Profile, File Handling, and Summary features; testing and presentation support. |
| **Evangelio, Andres Louie A.** | Team coordination and repository management; Schedule and Task Management features; support with testing and documentation. |
| **Pagayunan, James Marky G.** | Core Java classes and OOP implementation; Finance feature development; support across Schedule, Task, File Handling, and User Profile development. |

## 🙏 Acknowledgment

We would like to thank our instructor for the guidance and feedback throughout the development of BurnOut. We also thank Batangas State University for giving us the opportunity to apply our Java and Object-Oriented Programming lessons to a project based on the needs of working students.

Lastly, we appreciate the time and effort contributed by every team member during the planning, programming, testing, documentation, and presentation of the system.

---

<p align="center">
  <a href="#burnout-top">⬆️ Back to Top</a>
</p>