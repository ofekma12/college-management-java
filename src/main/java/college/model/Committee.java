package college.model;

import java.io.Serializable;
import java.util.LinkedHashSet;
import java.util.Set;

/** The chair is always one of the members. */
public class Committee implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String name;
    private final DegreeType memberDegree;
    private final Set<Lecturer> members = new LinkedHashSet<>();
    private Lecturer chair;

    public Committee(String name, Lecturer chair, DegreeType memberDegree) {
        this.name = name;
        this.memberDegree = memberDegree;
        setChair(chair);
    }

    public String getName() {
        return name;
    }

    public DegreeType getMemberDegree() {
        return memberDegree;
    }

    public int getMemberCount() {
        return members.size();
    }

    public boolean hasMember(Lecturer lecturer) {
        return members.contains(lecturer);
    }

    /** Null if the chair was removed and nobody replaced them. */
    public Lecturer getChair() {
        return chair;
    }

    /** The chair may have a different degree from the other members. */
    public final void setChair(Lecturer lecturer) {
        if (!lecturer.getDegreeType().canChairCommittee()) {
            throw new IllegalArgumentException("Only a doctor or a professor can chair a committee");
        }
        members.add(lecturer);
        chair = lecturer;
    }

    /** Returns false if the lecturer was already a member. */
    public boolean addMember(Lecturer lecturer) {
        if (members.contains(lecturer)) {
            return false;
        }
        if (lecturer.getDegreeType() != memberDegree) {
            throw new IllegalArgumentException("Members of this committee must have the degree: " + memberDegree);
        }
        return members.add(lecturer);
    }

    /** Returns false if the lecturer was not a member. */
    public boolean removeMember(Lecturer lecturer) {
        if (lecturer == chair) {
            chair = null;
        }
        return members.remove(lecturer);
    }

    public Committee duplicate(String newName) {
        return new Committee(newName, this);
    }

    private Committee(String name, Committee source) {
        this.name = name;
        this.memberDegree = source.memberDegree;
        this.members.addAll(source.members);
        this.chair = source.chair;
    }

    @Override
    public String toString() {
        String chairName = chair == null ? "none" : chair.getName();
        return "Committee \"" + name + "\"  chair=" + chairName + "  members=" + members.size();
    }
}
