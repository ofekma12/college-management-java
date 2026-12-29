package college.model;

/** Factory: the one place that chooses the class of a lecturer by degree. */
public class LecturerFactory {
    private LecturerFactory() {
    }

    /** {@code institution} is used only for a professor. */
    public static Lecturer create(DegreeType type, String name, int id,
                                  String degreeName, int salary, String institution) {
        return switch (type) {
            case FIRST, SECOND -> new Lecturer(name, id, type, degreeName, salary);
            case DOCTOR -> new Doctor(name, id, degreeName, salary);
            case PROFESSOR -> new Professor(name, id, degreeName, salary, institution);
        };
    }
}
