# todo-cli

A small command-line to-do manager written in plain Java 21. No frameworks and
no external dependencies, just the standard library. Tasks are stored in a
simple text file so they survive between sessions.

I built this project to practise clean object-oriented design, parsing user
input and writing tests without relying on a test framework.

## Features

- Add tasks with a title, priority (`low`, `medium`, `high`), due date and tags
- Mark tasks as done, edit them or delete them
- Filter the list by tag, priority or overdue status
- Sort by id, priority or due date
- Free-text search in titles and tags
- Statistics: completion percentage, open tasks per priority and overdue count
- Tasks are saved automatically to a plain text file

## Building and running

You need JDK 21 or newer. From the project root:

```bash
javac -d out $(find src/main/java -name "*.java")
java -cp out se.osman.todocli.TodoApp
```

Without arguments the program starts an interactive session. You can also run
a single command directly:

```bash
java -cp out se.osman.todocli.TodoApp list --overdue
```

Tasks are stored in `todo.txt` in the current directory. Use the system
property `todo.file` to choose another location:

```bash
java -Dtodo.file=/home/me/tasks.txt -cp out se.osman.todocli.TodoApp
```

## Example usage

```text
> add "Buy milk" --priority high --due 2026-06-10 --tag home
Added task 1: Buy milk
> add "Finish report" --due 2026-06-05 --tag work --tag school
Added task 2: Finish report
> list --sort priority
  1 [ ] H  Buy milk (due 2026-06-10) #home
  2 [ ] M  Finish report (due 2026-06-05) #work #school
> done 2
Completed task 2: Finish report
> search milk
  1 [ ] H  Buy milk (due 2026-06-10) #home
> stats
Total:     2
Completed: 1 (50%)
Open:      1
Overdue:   0
Open by priority: LOW=0, MEDIUM=0, HIGH=1
> quit
Bye!
```

### Commands

| Command | Description |
|---------|-------------|
| `add <title> [--priority p] [--due YYYY-MM-DD] [--tag t]...` | Add a task |
| `list [--tag t] [--priority p] [--overdue] [--sort id\|priority\|due]` | List tasks |
| `done <id>` | Mark a task as done |
| `edit <id> [--title t] [--priority p] [--due d]` | Change a task |
| `delete <id>` | Delete a task |
| `search <text>` | Search titles and tags |
| `clear` | Remove all completed tasks |
| `stats` | Show statistics |
| `help` / `quit` | Show help / exit |

## Tests

The tests use a small hand-written `Assert` class instead of JUnit. Compile
the main and test sources together and run the `TestRunner`:

```bash
javac -d out $(find src -name "*.java")
java -cp out se.osman.todocli.TestRunner
```

The runner prints every test and exits with status 1 if anything fails, so it
can be used in a CI pipeline.

## Project structure

```text
src/main/java/se/osman/todocli/
  Task, Priority          domain model
  TaskRepository          in-memory storage + file persistence
  TaskService             application logic (add, edit, filter, sort)
  CommandParser, Command  parsing of input lines
  StatsCalculator         statistics
  ConsoleUi, TodoApp      console front end and entry point
src/test/java/se/osman/todocli/
  Assert, TestRunner      tiny test framework
  *Test                   tests
```
