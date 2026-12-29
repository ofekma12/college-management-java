# College management system

A console program in Java for managing the lecturers, departments, faculties and committees of a college. Written for the Object-Oriented Design course at Afeka College (2026), with a focus on design patterns and SOLID.

```
College "Demo"  lecturers=3  salaries=35000
   + Faculty "Engineering"  lecturers=1  salaries=10000
      * Department "Software"  students=100  lecturers=1  salaries=10000
         - Alice (id=1, doctor in CS, salary=10000) articles=0
   * Department "Math"  students=50  lecturers=1  salaries=20000
      - Bob (id=2, professor in Math, salary=20000) articles=0 institution=MIT
   - Carl (id=3, first degree in Physics, salary=5000)
```

## Run it

Requires Java 17 and Maven.

```bash
mvn package
java -jar target/college-management-1.0.jar
```

`mvn package` also runs the tests. The data is saved to `college_data.bin` on exit and loaded on the next run.

## Design patterns, and the problem each one solves

| Pattern | Where | Problem |
|---|---|---|
| Composite | `OrgUnit`, `UnitGroup` | The college, a faculty, a department and a lecturer answer the same questions, so one recursive method prints the tree and sums salaries at any depth |
| Command | `Command`, `Invoker` | Each action is an object that knows how to cancel itself, so undo does not need a condition for every menu option |
| Observer | `EventPublisher`, `SystemObserver` | Another listener, such as a log file, can be added without changing the commands |
| Singleton | `ActivityLog` | There is one log for the whole run |
| Factory | `LecturerFactory` | One place chooses the class of a lecturer by degree |

```mermaid
classDiagram
    class OrgUnit {
        <<interface>>
        +getName()
        +getTotalSalary()
        +getLecturerCount()
        +toTree(indent)
    }
    class UnitGroup {
        <<abstract>>
        #getChildren()*
    }
    class Researcher {
        <<interface>>
        +addArticle(article)
        +removeArticle(article)
    }
    class Command {
        <<interface>>
        +execute()
        +undo()
        +getDescription()
    }
    class SystemObserver {
        <<interface>>
        +update(event)
    }
    class Storage {
        <<interface>>
        +load()
        +save(college)
    }

    OrgUnit <|.. UnitGroup
    OrgUnit <|.. Lecturer
    UnitGroup <|-- College
    UnitGroup <|-- Faculty
    UnitGroup <|-- Department
    College o-- "*" Faculty
    College o-- "*" Department
    College o-- "*" Lecturer
    College o-- "*" Committee
    Faculty o-- "*" OrgUnit
    Department o-- "*" Lecturer
    Committee o-- "*" Lecturer : members and chair
    Lecturer <|-- Doctor
    Doctor <|-- Professor
    Researcher <|.. Doctor
    LecturerFactory ..> Lecturer : creates

    Command <|.. AddLecturerCommand
    Command <|.. AddMemberCommand
    Command <|.. AddArticleCommand
    Invoker o-- "*" Command : history
    Invoker --> EventPublisher
    EventPublisher o-- "*" SystemObserver
    SystemObserver <|.. ActivityLog

    ConsoleUI --> Invoker
    ConsoleUI --> College
    ConsoleUI --> Storage
    Storage <|.. FileStorage
```

## Decisions worth explaining

- **Sorting uses a list and not a `TreeSet`.** A `TreeSet` treats items that compare as equal as the same item, so two lecturers with the same salary would become one.
- **A command reports whether it changed anything.** Adding an article that already exists is not added to the history, so undo never removes something the command did not add.
- **Undoing a new lecturer cleans every reference to them,** including departments and committees.
- **The model protects itself.** For example, `Lecturer.setDepartment` is package-private, so the department and the lecturer cannot disagree about who belongs where.

## Limits

- Undo covers adding a lecturer, a committee member and an article. The other actions cannot be cancelled, and there is no redo.
- The undo history and the log are not saved between runs.
- Data is stored with Java serialization, so only open a data file you trust.

## Credits

The first version (basic management, without the patterns) was written with a partner. I continued it on my own with the SOLID refactoring and the design patterns.
