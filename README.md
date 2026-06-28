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
