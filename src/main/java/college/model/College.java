package college.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Composite: the root of the organization tree. Names are unique, ignoring case. */
public class College extends UnitGroup {
    private static final long serialVersionUID = 1L;

    private final Set<Lecturer> lecturers = new LinkedHashSet<>();
    private final Set<Department> departments = new LinkedHashSet<>();
    private final Set<Faculty> faculties = new LinkedHashSet<>();
    private final Set<Committee> committees = new LinkedHashSet<>();

    public College(String name) {
        super(name);
    }

    /** Returns false if the name is already taken. The other add methods do the same. */
    public boolean addLecturer(Lecturer lecturer) {
        return findLecturer(lecturer.getName()) == null && lecturers.add(lecturer);
    }

    public boolean addDepartment(Department department) {
        return findDepartment(department.getName()) == null && departments.add(department);
    }

    public boolean addFaculty(Faculty faculty) {
        return findFaculty(faculty.getName()) == null && faculties.add(faculty);
    }

    public boolean addCommittee(Committee committee) {
        return findCommittee(committee.getName()) == null && committees.add(committee);
    }

    /** Removes the lecturer from the college and from everything that refers to them. */
    public void removeLecturer(Lecturer lecturer) {
        if (!lecturers.remove(lecturer)) {
            return;
        }
        if (lecturer.getDepartment() != null) {
            lecturer.getDepartment().removeLecturer(lecturer);
        }
        for (Committee committee : committees) {
            committee.removeMember(lecturer);
        }
    }

    /** Puts a department in a faculty. If it was in another faculty, it is moved. */
    public void assignToFaculty(Department department, Faculty faculty) {
        for (Faculty other : faculties) {
            other.removeUnit(department);
        }
        faculty.addUnit(department);
    }

    public Lecturer findLecturer(String name) {
        for (Lecturer lecturer : lecturers) {
            if (lecturer.getName().equalsIgnoreCase(name)) return lecturer;
        }
        return null;
    }

    public Department findDepartment(String name) {
        for (Department department : departments) {
            if (department.getName().equalsIgnoreCase(name)) return department;
        }
        return null;
    }

    public Faculty findFaculty(String name) {
        for (Faculty faculty : faculties) {
            if (faculty.getName().equalsIgnoreCase(name)) return faculty;
        }
        return null;
    }

    public Committee findCommittee(String name) {
        for (Committee committee : committees) {
            if (committee.getName().equalsIgnoreCase(name)) return committee;
        }
        return null;
    }

    public Set<Lecturer> getLecturers() {
        return Collections.unmodifiableSet(lecturers);
    }

    public Set<Department> getDepartments() {
        return Collections.unmodifiableSet(departments);
    }

    public Set<Committee> getCommittees() {
        return Collections.unmodifiableSet(committees);
    }

    /**
     * The faculties, the departments that are not in a faculty and the lecturers
     * that are not in a department, so that every lecturer is counted once.
     */
    @Override
    protected Collection<OrgUnit> getChildren() {
        List<OrgUnit> children = new ArrayList<>(faculties);
        for (Department department : departments) {
            if (!isInFaculty(department)) children.add(department);
        }
        for (Lecturer lecturer : lecturers) {
            if (lecturer.getDepartment() == null) children.add(lecturer);
        }
        return children;
    }

    private boolean isInFaculty(Department department) {
        for (Faculty faculty : faculties) {
            if (faculty.contains(department)) return true;
        }
        return false;
    }

    @Override
    protected String getTitle() {
        return "College \"" + getName() + "\"";
    }
}
