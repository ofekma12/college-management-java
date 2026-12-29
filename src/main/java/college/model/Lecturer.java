package college.model;

import java.io.Serializable;

/** Composite: a leaf of the organization tree. */
public class Lecturer implements OrgUnit, Serializable {
    private static final long serialVersionUID = 1L;

    private final String name;
    private final int id;
    private final DegreeType degreeType;
    private final String degreeName;
    private final int salary;
    private Department department;

    public Lecturer(String name, int id, DegreeType degreeType, String degreeName, int salary) {
        this.name = name;
        this.id = id;
        this.degreeType = degreeType;
        this.degreeName = degreeName;
        this.salary = salary;
    }

    @Override
    public String getName() {
        return name;
    }

    public int getId() {
        return id;
    }

    public DegreeType getDegreeType() {
        return degreeType;
    }

    public int getSalary() {
        return salary;
    }

    public Department getDepartment() {
        return department;
    }

    // Package-private: only Department changes it, to keep both sides consistent.
    void setDepartment(Department department) {
        this.department = department;
    }

    @Override
    public long getTotalSalary() {
        return salary;
    }

    @Override
    public int getLecturerCount() {
        return 1;
    }

    @Override
    public String toTree(String indent) {
        return indent + "- " + this + "\n";
    }

    @Override
    public String toString() {
        return name + " (id=" + id + ", " + degreeType + " in " + degreeName + ", salary=" + salary + ")";
    }
}
