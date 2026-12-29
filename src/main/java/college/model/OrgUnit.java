package college.model;

/**
 * Composite: the common interface of the organization tree. A lecturer (leaf),
 * a department, a faculty and the college all implement it, so code that prints
 * or sums does not care which level it is holding.
 */
public interface OrgUnit {
    String getName();

    long getTotalSalary();

    int getLecturerCount();

    /** The text of this unit and of everything under it. */
    String toTree(String indent);
}
