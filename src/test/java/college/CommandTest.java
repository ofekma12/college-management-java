package college;

import college.command.AddArticleCommand;
import college.command.AddLecturerCommand;
import college.command.AddMemberCommand;
import college.command.Invoker;
import college.event.EventPublisher;
import college.model.College;
import college.model.Committee;
import college.model.DegreeType;
import college.model.Department;
import college.model.Doctor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CommandTest {
    private final College college = new College("Test");
    private final Doctor dana = new Doctor("Dana", 1, "CS", 100);
    private final Doctor yossi = new Doctor("Yossi", 2, "CS", 100);
    private final List<String> events = new ArrayList<>();
    private Invoker invoker;

    @BeforeEach
    void setUp() {
        EventPublisher publisher = new EventPublisher();
        publisher.attach(events::add);
        invoker = new Invoker(publisher);
    }

    @Test
    void undoRunsInReverseOrder() {
        invoker.run(new AddLecturerCommand(college, dana));
        invoker.run(new AddArticleCommand(dana, "Paper"));
        assertTrue(invoker.undo());
        assertEquals(0, dana.getArticleCount());
        assertNotNull(college.findLecturer("Dana"));
        assertTrue(invoker.undo());
        assertNull(college.findLecturer("Dana"));
        assertFalse(invoker.undo());
    }

    @Test
    void undoOfALecturerRemovesThemFromDepartmentsAndCommittees() {
        invoker.run(new AddLecturerCommand(college, dana));
        Department department = new Department("Software", 1);
        college.addDepartment(department);
        department.addLecturer(dana);
        Committee committee = new Committee("Board", dana, DegreeType.DOCTOR);
        college.addCommittee(committee);

        invoker.undo();
        assertEquals(0, department.getLecturerCount());
        assertNull(committee.getChair());
        assertFalse(committee.hasMember(dana));
    }

    @Test
    void aCommandThatChangedNothingIsNotUndone() {
        invoker.run(new AddArticleCommand(dana, "Paper"));
        assertFalse(invoker.run(new AddArticleCommand(dana, "Paper")));
        Committee committee = new Committee("Board", dana, DegreeType.DOCTOR);
        assertFalse(invoker.run(new AddMemberCommand(committee, dana)));

        invoker.undo();
        assertEquals(0, dana.getArticleCount());
        assertSame(dana, committee.getChair());
        assertFalse(invoker.undo());
    }

    @Test
    void observersHearAboutEveryAction() {
        Committee committee = new Committee("Board", dana, DegreeType.DOCTOR);
        invoker.run(new AddMemberCommand(committee, yossi));
        invoker.undo();
        assertEquals(List.of("Add \"Yossi\" to committee \"Board\"",
                "Undo: Add \"Yossi\" to committee \"Board\""), events);
    }
}
