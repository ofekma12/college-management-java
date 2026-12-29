package college.model;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

/** Composite: a group of lecturers. */
public class Department extends UnitGroup {
    private static final long serialVersionUID = 1L;

    private final int studentCount;
    private final Set<Lecturer> lecturers = new LinkedHashSet<>();

    public Department(String name, int studentCount) {
        super(name);
        this.studentCount = studentCount;
    }

    /**
     * A lecturer belongs to one department, so they are moved out of the previous one.
     * Returns false if they were already here.
     */
    public boolean addLecturer(Lecturer lecturer) {
        if (!lecturers.add(lecturer)) {
            return false;
        }
        if (lecturer.getDepartment() != null) {
            lecturer.getDepartment().lecturers.remove(lecturer);
        }
        lecturer.setDepartment(this);
        return true;
    }

    public void removeLecturer(Lecturer lecturer) {
        if (lecturers.remove(lecturer)) {
            lecturer.setDepartment(null);
        }
    }

    public int getArticleCount() {
        int count = 0;
        for (Lecturer lecturer : lecturers) {
            if (lecturer instanceof Researcher researcher) {
                count += researcher.getArticleCount();
            }
        }
        return count;
    }

    @Override
    protected Collection<Lecturer> getChildren() {
        return lecturers;
    }

    @Override
    protected String getTitle() {
        return "* Department \"" + getName() + "\"  students=" + studentCount;
    }
}
