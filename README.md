Smart Study Reminder System (Java Swing)

A small single-file Java Swing application implementing:

- Login (fixed credentials)
  - Email: nathaniel.datas@hcdc.edu.ph
  - Password: Datas123
- Dashboard with left-side Manila time, navigation (Tasks, Schedule, Reminders, Upcoming), pending count, logout
- In-memory tasks, schedule, reminders. Add/remove items from lists.
- Minimal, monochrome UI, no logo.

Files

- SmartStudyReminder.java : main source file

How to compile & run (Windows PowerShell)

1. Open PowerShell and cd to this folder:
   cd "C:\Users\User\AppData\Local\Temp\New folder\flutter_application_1\ios\CC103.JAVA PROJ DATAS"

2. Compile:
   javac SmartStudyReminder.java

3. Run:
   java SmartStudyReminder

Notes

- This is an in-memory demo. No persistence is added.
- The UI intentionally uses plain borders and default colors (no custom colors) per request.
