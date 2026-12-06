# Personal Expense & Budget Tracker

A desktop app made in Java (Swing) as my 1st semester project. It helps you write down daily expenses, set a monthly budget and see where your money is going.

![Dashboard](screenshots/dash.png)

## Features

- Dashboard with budget, total spent, remaining money and a daily spending limit
- Budget usage bar that turns orange at 75% and red when you go over
- Top categories and recent expenses on the dashboard
- Add expenses with title, amount, category and date
- Search and filter all expenses by category, and delete any of them
- Budget page that shows how much you can spend per day for the rest of the month
- Data is saved in `expenses.txt` so nothing is lost when you close the app

## Screenshots

| Add Expense | All Expenses | Budget |
|---|---|---|
| ![](screenshots/add.png) | ![](screenshots/list.png) | ![](screenshots/budget.png) |

## Try it online

The real Java app also runs in the browser (no install needed) using [CheerpJ](https://cheerpj.com). Open `app.html` on the deployed site. The first load takes around 20-30 seconds while Java downloads. Expenses are saved in the browser so they stay after a refresh.

## How to run on your computer

You need Java 8 or newer installed.

**Option 1 - run the jar**

```
java -jar MyBudget.jar
```

(or just double click `MyBudget.jar`)

**Option 2 - compile the code**

```
javac *.java
java BudgetTracker
```

## Files

| File | What it does |
|---|---|
| `BudgetTracker.java` | Main window, all the pages and the logic |
| `Expense.java` | Class for one expense (title, category, amount, date) |
| `RoundedPanel.java` | Panel with round corners used for the cards |
| `RoundButton.java` | Flat round button with a hover color |
| `BarPanel.java` | Rounded progress bar |

## Concepts used

Classes and objects, inheritance (`extends JPanel` / `JButton`), `ArrayList`, arrays, loops, if/else, bubble sort, exception handling with try/catch, and file reading/writing with `Scanner` and `PrintWriter`.
