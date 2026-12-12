# Personal Library Manager

A Java Swing desktop application for managing a personal collection of books and magazines, built to demonstrate object-oriented design in a working GUI.

**Author:** Glen Cedric A. Famadico
**Section:** G7, BS Information Technology 2
**Course:** OOP 1 Final Project

![Running Application](docs/screenshot.png)
![UML Class Diagram](docs/uml.png)

## Features

| Area | What it does |
|------|--------------|
| **Manage items** | Add books through a validated form, edit the selected book, and delete with a confirmation dialog. An invalid edit leaves the item unchanged. |
| **Search** | Filter by title or author (case-insensitive) with the **Search** button or the **Enter** key. **Clear** resets the table and the search box. |
| **Borrow / Return** | Record a borrower's name when borrowing and mark items as returned. Items that are not borrowable (magazines) are rejected with a clear message. |
| **Details view** | Double-click a row to see the full details of that item, including the borrower when applicable. |
| **Sorting** | Click any column header to sort. Actions still apply to the correct item after sorting or filtering. |
| **Save / Load** | Persist the library to a file and reload it. Includes error handling for missing or malformed files. |
| **Menu bar** | **File > Save, Load, Exit**. |

Magazines are loaded from save files and are read-only in the GUI (reference items).

### Input validation

- Title and author cannot be empty.
- Year must be a whole number between 1450 and the current year.
- Borrower name cannot be empty.
- Invalid input shows an error dialog. The application does not crash.

## Requirements

- JDK 17 or newer (developed with JDK 26)
- IntelliJ IDEA (optional, for development)

## How to Run

**IntelliJ IDEA**
1. Open the `LibraryManager` folder as a project.
2. Open `src/com/library/Main.java`.
3. Click the green Run icon beside `main`.

**Command line (macOS / Linux)**
```bash
mkdir -p out
javac -d out $(find src -name "*.java")
java -cp out com.library.Main
```

**Command line (Windows PowerShell)**
```powershell
mkdir out -Force
javac -d out (Get-ChildItem -Path src -Recurse -Filter *.java).FullName
java -cp out com.library.Main
```

## Project Structure

```
LibraryManager/
├── src/com/library/
│   ├── Main.java
│   ├── model/      LibraryItem (abstract), Borrowable (interface), Book, Magazine
│   ├── service/    Library (owns the ArrayList<LibraryItem>)
│   └── ui/         MainFrame (Swing GUI)
├── docs/           uml.png, screenshot.png
├── .gitignore
└── README.md
```

The GUI never keeps its own copy of the data. It calls `Library` and displays what it returns.

## Design

| OOP principle | Where it is used |
|---------------|------------------|
| **Abstraction** | `LibraryItem` is abstract and declares `getDetails()`. |
| **Inheritance** | `Book` and `Magazine` extend `LibraryItem`. |
| **Encapsulation** | All fields are private, and setters reject invalid values. |
| **Polymorphism** | `getDetails()` is called through a `LibraryItem` reference on double-click. |
| **Interface** | `Borrowable` defines borrowing behavior and is implemented by Book. |

## Reflection

The hardest problem I ran into was keeping row selection accurate once I added column header sorting and search filtering alongside a hidden ID column. A sorted or filtered table row index no longer matches the DefaultTableModel row or the Library list index, which risked editing, deleting, borrowing, or opening details for the wrong item. Catching that mismatch during testing led me to convert view indices with convertRowIndexToModel, look up items by ID through Library, and advance nextId after loading saved files so new items never collide with loaded records.

I learned that keeping validation and data ownership in the model and Library service prevents silent bugs when the UI changes. When MainFrame delegates validation, searching, borrowing, and file loading to Library and the model classes instead of keeping its own separate state, invalid inputs fail cleanly and the table stays in sync after refreshTable().

In my design, abstraction in LibraryItem hides shared item details behind common members and getDetails(), inheritance in Book and Magazine reuses base item fields without duplicating structure, encapsulation protects internal state and validation rules inside constructors and methods, polymorphism lets showSelectedItemDetails call item.getDetails() on a LibraryItem reference without instanceof checks, and the Borrowable interface lets MainFrame handle borrowing and returning cleanly while rejecting non-borrowable items like magazines.

On purpose, I kept Magazine non-borrowable rather than implementing Borrowable on it, modeling magazines as reference or periodical items that can be cataloged, searched, and inspected without being checked out like books.
