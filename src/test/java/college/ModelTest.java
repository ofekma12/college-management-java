package college;

import college.model.College;
import college.model.Committee;
import college.model.DegreeType;
import college.model.Department;
import college.model.Faculty;
import college.model.Lecturer;
import college.model.LecturerFactory;
import college.model.Professor;
import college.model.Researcher;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ModelTest {
    private final College college = new College("Test");

    private Lecturer lecturer(String name, DegreeType degree, int salary) {
        Lecturer lecturer = LecturerFactory.create(degree, name, 1, "CS", salary, "MIT");
        assertTrue(college.addLecturer(lecturer));
        return lecturer;
    }

    @Test
    void factoryChoosesTheClassByDegree() {
        assertFalse(lecturer("A", DegreeType.SECOND, 1) instanceof Researcher);
        assertInstanceOf(Researcher.class, lecturer("B", DegreeType.DOCTOR, 1));
        assertInstanceOf(Professor.class, lecturer("C", DegreeType.PROFESSOR, 1));
    }

    @Test
    void namesAreUniqueIgnoringCase() {
        lecturer("Dana", DegreeType.FIRST, 1);
        assertFalse(college.addLecturer(new Lecturer("DANA", 2, DegreeType.FIRST, "CS", 1)));
    }

    @Test
    void everyLecturerIsCountedOnceInTheTree() {
        Department software = new Department("Software", 100);
        Department math = new Department("Math", 50);
        Faculty engineering = new Faculty("Engineering");
        college.addDepartment(software);
        college.addDepartment(math);
        college.addFaculty(engineering);
        software.addLecturer(lecturer("InFaculty", DegreeType.FIRST, 100));
        math.addLecturer(lecturer("InDepartment", DegreeType.FIRST, 20));
        lecturer("Alone", DegreeType.FIRST, 3);
        college.assignToFaculty(software, engineering);

        assertEquals(3, college.getLecturerCount());
        assertEquals(123, college.getTotalSalary());
        assertEquals(41, college.getAverageSalary());
        assertEquals(100, engineering.getTotalSalary());
        assertEquals("""
                College "Test"  lecturers=3  salaries=123
                   + Faculty "Engineering"  lecturers=1  salaries=100
                      * Department "Software"  students=100  lecturers=1  salaries=100
                         - InFaculty (id=1, first degree in CS, salary=100)
                   * Department "Math"  students=50  lecturers=1  salaries=20
                      - InDepartment (id=1, first degree in CS, salary=20)
                   - Alone (id=1, first degree in CS, salary=3)
                """, college.toTree(""));
    }

    @Test
    void movingDoesNotLeaveACopyBehind() {
        Department first = new Department("First", 1);
        Department second = new Department("Second", 1);
        Faculty a = new Faculty("A");
        Faculty b = new Faculty("B");
        college.addDepartment(first);
        college.addDepartment(second);
        college.addFaculty(a);
        college.addFaculty(b);
        Lecturer dana = lecturer("Dana", DegreeType.FIRST, 10);

        first.addLecturer(dana);
        second.addLecturer(dana);
        assertEquals(0, first.getLecturerCount());
        assertSame(second, dana.getDepartment());
        assertFalse(second.addLecturer(dana));

        college.assignToFaculty(second, a);
        college.assignToFaculty(second, b);
        assertFalse(a.contains(second));
        assertEquals(1, college.getLecturerCount());
    }

    @Test
    void largeSalariesDoNotOverflow() {
        lecturer("A", DegreeType.FIRST, Integer.MAX_VALUE);
        lecturer("B", DegreeType.FIRST, Integer.MAX_VALUE);
        assertEquals(2L * Integer.MAX_VALUE, college.getTotalSalary());
    }

    @Test
    void onlyDoctorsAndProfessorsChairCommittees() {
        Lecturer first = lecturer("First", DegreeType.FIRST, 1);
        assertThrows(IllegalArgumentException.class, () -> new Committee("C", first, DegreeType.FIRST));
    }

    @Test
    void membersMustHaveTheRightDegree() {
        Committee committee = new Committee("C", lecturer("Chair", DegreeType.DOCTOR, 1), DegreeType.FIRST);
        Lecturer second = lecturer("Second", DegreeType.SECOND, 1);
        assertThrows(IllegalArgumentException.class, () -> committee.addMember(second));
        assertTrue(committee.addMember(lecturer("First", DegreeType.FIRST, 1)));
    }

    @Test
    void newChairBecomesAMemberAndLeavesTheChairWhenRemoved() {
        Committee committee = new Committee("C", lecturer("Old", DegreeType.DOCTOR, 1), DegreeType.DOCTOR);
        Lecturer chair = lecturer("New", DegreeType.PROFESSOR, 1);
        committee.setChair(chair);
        assertTrue(committee.hasMember(chair));
        assertTrue(committee.removeMember(chair));
        assertNull(committee.getChair());
    }

    @Test
    void duplicateIsIndependentAndWorksWithoutAChair() {
        Lecturer chair = lecturer("Chair", DegreeType.DOCTOR, 1);
        Lecturer member = lecturer("Member", DegreeType.DOCTOR, 1);
        Committee committee = new Committee("C", chair, DegreeType.DOCTOR);
        committee.addMember(member);
        committee.removeMember(chair);
        Committee copy = committee.duplicate("new-C");
        committee.removeMember(member);
        assertTrue(copy.hasMember(member));
        assertNull(copy.getChair());
    }
}
