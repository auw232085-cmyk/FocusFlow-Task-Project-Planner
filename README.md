# FocusFlow — Task & Project Planner

Java 17 + JavaFX + Maven desktop application.

## Included
- Modern dashboard with navy sidebar, soft background, purple action buttons and pastel statistic cards.
- All Tasks, Academic, Personal and Other filters.
- Open the selected category (or All Tasks) in a separate window.
- High / Medium / Low priority colors; tasks are sorted High first, then Medium, then Low.
- Add tasks with descriptions, category, priority and due date.
- Calendar window to select a date and view tasks due that day.
- Reminder pop-up while the application is running.
- Search, delete, update task status and automatic save/load using `tasks.dat`.

## Requirements
JDK 17 and Maven 3.8+.

## Run in VS Code
Open this folder in VS Code, open Terminal in the project folder, then run:
`mvn clean javafx:run`

## Run in Eclipse
Import as Existing Maven Project, then run Maven goal:
`clean javafx:run`

## Reminder limitation
Reminders are displayed while the application is running. They are not Windows notifications and will not appear while the application is closed.
