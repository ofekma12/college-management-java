package college.ui;

import college.command.AddArticleCommand;
import college.command.AddLecturerCommand;
import college.command.AddMemberCommand;
import college.command.Invoker;
import college.event.ActivityLog;
import college.model.College;
import college.model.Committee;
import college.model.DegreeType;
import college.model.Department;
import college.model.Faculty;
import college.model.Lecturer;
import college.model.LecturerFactory;
import college.model.Researcher;
import college.storage.Storage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/** The menu, and all the input and output. */
public class ConsoleUI {
    private static final String MENU = """

             0 - Save and exit
             1 - Add lecturer                 13 - Compare lecturers by articles
             2 - Add committee                14 - Compare departments
             3 - Add member to committee      15 - Duplicate committee
             4 - Change committee chair       16 - List lecturers sorted
             5 - Remove member                17 - List committees sorted
             6 - Add department               18 - List departments sorted
             7 - College average salary       19 - Add faculty
             8 - Department average salary    20 - Add department to faculty
             9 - List lecturers               21 - Print the organization tree
            10 - List committees              22 - Undo last action
            11 - Add lecturer to department   23 - Show activity log
            12 - Add article""";

    private final Scanner scanner;
    private final Storage storage;
    private final Invoker invoker;
    private College college;

    public ConsoleUI(Scanner scanner, Storage storage, Invoker invoker) {
        this.scanner = scanner;
        this.storage = storage;
        this.invoker = invoker;
    }

    public void run() {
        try {
            college = loadOrCreate();
            int choice;
            do {
                System.out.println(MENU);
                choice = readInt("Choice: ", 0, 23);
                handle(choice);
            } while (choice != 0);
        } catch (NoSuchElementException e) {
            // The input was closed (Ctrl+D / Ctrl+Z) in the middle of the menu.
            System.out.println();
        }
        if (college != null) {
            save();
        }
    }

    private College loadOrCreate() {
        try {
            College saved = storage.load();
            if (saved != null) {
                System.out.println("Loaded the college \"" + saved.getName() + "\".");
                return saved;
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
        return new College(readText("College name: "));
    }

    private void save() {
        try {
            storage.save(college);
            System.out.println("Data saved. Bye :)");
        } catch (IOException e) {
            System.out.println("Failed to save the data: " + e.getMessage());
        }
    }

    private void handle(int choice) {
        switch (choice) {
            case 1 -> addLecturer();
            case 2 -> addCommittee();
            case 3 -> addMember();
            case 4 -> changeChair();
            case 5 -> removeMember();
            case 6 -> addDepartment();
            case 7 -> printAverage(college.getAverageSalary());
            case 8 -> departmentAverage();
            case 9 -> printAll(college.getLecturers());
            case 10 -> printAll(college.getCommittees());
            case 11 -> addLecturerToDepartment();
            case 12 -> addArticle();
            case 13 -> compareLecturers();
            case 14 -> compareDepartments();
            case 15 -> duplicateCommittee();
            case 16 -> listLecturersSorted();
            case 17 -> listCommitteesSorted();
            case 18 -> listDepartmentsSorted();
            case 19 -> addFaculty();
            case 20 -> addDepartmentToFaculty();
            case 21 -> System.out.print(college.toTree(""));
            case 22 -> undo();
            case 23 -> printAll(ActivityLog.getInstance().getEntries());
            default -> { }
        }
    }

    // ---- lecturers ----

    private void addLecturer() {
        String name = readText("Name: ");
        if (college.findLecturer(name) != null) {
            System.out.println("This lecturer already exists.");
            return;
        }
        int id = readInt("Id: ", 1, Integer.MAX_VALUE);
        DegreeType degree = readDegree();
        String degreeName = readText("Degree name: ");
        int salary = readInt("Salary: ", 0, Integer.MAX_VALUE);
        String institution = degree == DegreeType.PROFESSOR ? readText("Institution: ") : null;

        Lecturer lecturer = LecturerFactory.create(degree, name, id, degreeName, salary, institution);
        invoker.run(new AddLecturerCommand(college, lecturer));
        System.out.println("Lecturer added.");
    }

    private void addArticle() {
        Lecturer lecturer = pickLecturer("Lecturer name: ");
        if (lecturer == null) return;
        if (!(lecturer instanceof Researcher researcher)) {
            System.out.println("Only a doctor or a professor can have articles.");
            return;
        }
        boolean added = invoker.run(new AddArticleCommand(researcher, readText("Article: ")));
        System.out.println(added ? "Article added." : "This article already exists.");
    }

    private void compareLecturers() {
        Lecturer first = pickLecturer("First lecturer: ");
        if (first == null) return;
        Lecturer second = pickLecturer("Second lecturer: ");
        if (second == null) return;
        printComparison(first.getName(), articleCount(first), second.getName(), articleCount(second), "articles");
    }

    private int articleCount(Lecturer lecturer) {
        return lecturer instanceof Researcher researcher ? researcher.getArticleCount() : 0;
    }

    private void listLecturersSorted() {
        Comparator<Lecturer> order = switch (readInt("Sort by (1-name 2-salary 3-id): ", 1, 3)) {
            case 1 -> Comparator.comparing(Lecturer::getName, String.CASE_INSENSITIVE_ORDER);
            case 2 -> Comparator.comparingInt(Lecturer::getSalary);
            default -> Comparator.comparingInt(Lecturer::getId);
        };
        printSorted(college.getLecturers(), order);
    }

    // ---- committees ----

    private void addCommittee() {
        String name = readText("Committee name: ");
        if (college.findCommittee(name) != null) {
            System.out.println("This committee already exists.");
            return;
        }
        Lecturer chair = pickLecturer("Chair name: ");
        if (chair == null) return;
        System.out.println("Degree of the members:");
        DegreeType memberDegree = readDegree();
        try {
            college.addCommittee(new Committee(name, chair, memberDegree));
            System.out.println("Committee added.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private void addMember() {
        Committee committee = pickCommittee();
        if (committee == null) return;
        Lecturer lecturer = pickLecturer("Lecturer name: ");
        if (lecturer == null) return;
        try {
            boolean added = invoker.run(new AddMemberCommand(committee, lecturer));
            System.out.println(added ? "Member added." : "Already a member of this committee.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private void changeChair() {
        Committee committee = pickCommittee();
        if (committee == null) return;
        Lecturer lecturer = pickLecturer("New chair: ");
        if (lecturer == null) return;
        try {
            committee.setChair(lecturer);
            System.out.println("Chair changed.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private void removeMember() {
        Committee committee = pickCommittee();
        if (committee == null) return;
        Lecturer lecturer = pickLecturer("Lecturer name: ");
        if (lecturer == null) return;
        System.out.println(committee.removeMember(lecturer) ? "Member removed." : "Not a member of this committee.");
    }

    private void duplicateCommittee() {
        Committee committee = pickCommittee();
        if (committee == null) return;
        Committee copy = committee.duplicate("new-" + committee.getName());
        System.out.println(college.addCommittee(copy)
                ? "Created \"" + copy.getName() + "\"."
                : "\"" + copy.getName() + "\" already exists.");
    }

    private void listCommitteesSorted() {
        Comparator<Committee> order = switch (readInt("Sort by (1-name 2-members): ", 1, 2)) {
            case 1 -> Comparator.comparing(Committee::getName, String.CASE_INSENSITIVE_ORDER);
            default -> Comparator.comparingInt(Committee::getMemberCount);
        };
        printSorted(college.getCommittees(), order);
    }

    // ---- departments and faculties ----

    private void addDepartment() {
        String name = readText("Department name: ");
        if (college.findDepartment(name) != null) {
            System.out.println("This department already exists.");
            return;
        }
        college.addDepartment(new Department(name, readInt("Students: ", 0, Integer.MAX_VALUE)));
        System.out.println("Department added.");
    }

    private void addLecturerToDepartment() {
        Department department = pickDepartment("Department name: ");
        if (department == null) return;
        Lecturer lecturer = pickLecturer("Lecturer name: ");
        if (lecturer == null) return;
        System.out.println(department.addLecturer(lecturer) ? "Lecturer added." : "Already in this department.");
    }

    private void departmentAverage() {
        Department department = pickDepartment("Department name: ");
        if (department != null) printAverage(department.getAverageSalary());
    }

    private void compareDepartments() {
        Department first = pickDepartment("First department: ");
        if (first == null) return;
        Department second = pickDepartment("Second department: ");
        if (second == null) return;
        if (readInt("Compare by (1-lecturers 2-articles): ", 1, 2) == 1) {
            printComparison(first.getName(), first.getLecturerCount(),
                    second.getName(), second.getLecturerCount(), "lecturers");
        } else {
            printComparison(first.getName(), first.getArticleCount(),
                    second.getName(), second.getArticleCount(), "articles");
        }
    }

    private void listDepartmentsSorted() {
        Comparator<Department> order = switch (readInt("Sort by (1-name 2-lecturers 3-average salary): ", 1, 3)) {
            case 1 -> Comparator.comparing(Department::getName, String.CASE_INSENSITIVE_ORDER);
            case 2 -> Comparator.comparingInt(Department::getLecturerCount);
            default -> Comparator.comparingDouble(Department::getAverageSalary);
        };
        printSorted(college.getDepartments(), order);
    }

    private void addFaculty() {
        boolean added = college.addFaculty(new Faculty(readText("Faculty name: ")));
        System.out.println(added ? "Faculty added." : "This faculty already exists.");
    }

    private void addDepartmentToFaculty() {
        Faculty faculty = college.findFaculty(readText("Faculty name: "));
        if (faculty == null) {
            System.out.println("Faculty not found.");
            return;
        }
        Department department = pickDepartment("Department name: ");
        if (department == null) return;
        college.assignToFaculty(department, faculty);
        System.out.println("The department is now in \"" + faculty.getName() + "\".");
    }

    // ---- history ----

    private void undo() {
        System.out.println(invoker.undo() ? "The last action was cancelled." : "There is nothing to undo.");
    }

    // ---- input ----

    private String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String text = scanner.nextLine().trim();
            if (!text.isEmpty()) return text;
            System.out.println("Please enter some text.");
        }
    }

    private int readInt(String prompt, int min, int max) {
        while (true) {
            try {
                int number = Integer.parseInt(readText(prompt));
                if (number >= min && number <= max) return number;
            } catch (NumberFormatException e) {
                // Not a number: the message below covers this too.
            }
            System.out.println("Please enter a whole number between " + min + " and " + max + ".");
        }
    }

    private DegreeType readDegree() {
        return DegreeType.values()[readInt("Degree (1-first 2-second 3-doctor 4-professor): ", 1, 4) - 1];
    }

    private Lecturer pickLecturer(String prompt) {
        Lecturer lecturer = college.findLecturer(readText(prompt));
        if (lecturer == null) System.out.println("Lecturer not found.");
        return lecturer;
    }

    private Committee pickCommittee() {
        Committee committee = college.findCommittee(readText("Committee name: "));
        if (committee == null) System.out.println("Committee not found.");
        return committee;
    }

    private Department pickDepartment(String prompt) {
        Department department = college.findDepartment(readText(prompt));
        if (department == null) System.out.println("Department not found.");
        return department;
    }

    // ---- output ----

    private void printAll(Collection<?> items) {
        if (items.isEmpty()) System.out.println("Nothing to show.");
        for (Object item : items) {
            System.out.println(item);
        }
    }

    /** Sorts a list and not a TreeSet, because a TreeSet drops items that compare as equal. */
    private <T> void printSorted(Collection<T> items, Comparator<T> order) {
        List<T> sorted = new ArrayList<>(items);
        sorted.sort(order);
        printAll(sorted);
    }

    private void printAverage(double average) {
        System.out.printf("Average salary: %.2f%n", average);
    }

    private void printComparison(String first, int firstValue, String second, int secondValue, String what) {
        if (firstValue == secondValue) {
            System.out.println(first + " and " + second + " have the same number of " + what + ".");
        } else {
            System.out.println((firstValue > secondValue ? first : second) + " has more " + what + ".");
        }
    }
}
