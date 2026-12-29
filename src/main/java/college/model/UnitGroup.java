package college.model;

import java.io.Serializable;
import java.util.Collection;

/** Composite: the shared behaviour of every unit that is made of smaller units. */
abstract class UnitGroup implements OrgUnit, Serializable {
    private static final long serialVersionUID = 1L;

    private final String name;

    protected UnitGroup(String name) {
        this.name = name;
    }

    protected abstract Collection<? extends OrgUnit> getChildren();

    /** The start of this unit's line in the tree, for example {@code * Department "Math"}. */
    protected abstract String getTitle();

    @Override
    public String getName() {
        return name;
    }

    @Override
    public long getTotalSalary() {
        long sum = 0;
        for (OrgUnit unit : getChildren()) {
            sum += unit.getTotalSalary();
        }
        return sum;
    }

    @Override
    public int getLecturerCount() {
        int count = 0;
        for (OrgUnit unit : getChildren()) {
            count += unit.getLecturerCount();
        }
        return count;
    }

    public double getAverageSalary() {
        int count = getLecturerCount();
        return count == 0 ? 0 : (double) getTotalSalary() / count;
    }

    @Override
    public String toTree(String indent) {
        StringBuilder text = new StringBuilder(indent + this + "\n");
        for (OrgUnit unit : getChildren()) {
            text.append(unit.toTree(indent + "   "));
        }
        return text.toString();
    }

    @Override
    public String toString() {
        return getTitle() + "  lecturers=" + getLecturerCount() + "  salaries=" + getTotalSalary();
    }
}
