package college.model;

public enum DegreeType {
    FIRST("first degree"),
    SECOND("second degree"),
    DOCTOR("doctor"),
    PROFESSOR("professor");

    private final String label;

    DegreeType(String label) {
        this.label = label;
    }

    public boolean canChairCommittee() {
        return this == DOCTOR || this == PROFESSOR;
    }

    @Override
    public String toString() {
        return label;
    }
}
