package college.model;

public class Professor extends Doctor {
    private static final long serialVersionUID = 1L;

    private final String institution;

    public Professor(String name, int id, String degreeName, int salary, String institution) {
        super(name, id, DegreeType.PROFESSOR, degreeName, salary);
        this.institution = institution;
    }

    @Override
    public String toString() {
        return super.toString() + " institution=" + institution;
    }
}
