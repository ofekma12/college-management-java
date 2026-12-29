package college.model;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

/** Composite: a group of units, usually departments. */
public class Faculty extends UnitGroup {
    private static final long serialVersionUID = 1L;

    private final Set<OrgUnit> units = new LinkedHashSet<>();

    public Faculty(String name) {
        super(name);
    }

    // Package-private: College.assignToFaculty keeps a unit in one faculty only.
    void addUnit(OrgUnit unit) {
        units.add(unit);
    }

    void removeUnit(OrgUnit unit) {
        units.remove(unit);
    }

    public boolean contains(OrgUnit unit) {
        return units.contains(unit);
    }

    @Override
    protected Collection<OrgUnit> getChildren() {
        return units;
    }

    @Override
    protected String getTitle() {
        return "+ Faculty \"" + getName() + "\"";
    }
}
