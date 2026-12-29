package college;

import college.model.College;
import college.model.Committee;
import college.model.DegreeType;
import college.model.Department;
import college.model.Doctor;
import college.model.Faculty;
import college.storage.FileStorage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class FileStorageTest {
    @TempDir
    Path folder;

    @Test
    void nothingSavedYet() throws IOException {
        assertNull(new FileStorage(folder.resolve("none.bin").toString()).load());
    }

    @Test
    void savedCollegeIsTheSameAfterLoading() throws IOException {
        College college = new College("Test");
        Doctor dana = new Doctor("Dana", 1, "CS", 100);
        Department department = new Department("Software", 10);
        Faculty faculty = new Faculty("Engineering");
        college.addLecturer(dana);
        college.addDepartment(department);
        college.addFaculty(faculty);
        department.addLecturer(dana);
        college.assignToFaculty(department, faculty);
        college.addCommittee(new Committee("Board", dana, DegreeType.DOCTOR));

        FileStorage storage = new FileStorage(folder.resolve("data.bin").toString());
        storage.save(college);
        College loaded = storage.load();
        assertEquals(college.toTree(""), loaded.toTree(""));

        // The references between the objects still work, and not only the text.
        loaded.removeLecturer(loaded.findLecturer("Dana"));
        assertEquals(0, loaded.getLecturerCount());
        assertNull(loaded.findCommittee("Board").getChair());
    }

    @Test
    void unreadableFileIsKept() throws IOException {
        Path file = folder.resolve("data.bin");
        Files.writeString(file, "not a college");
        assertThrows(IOException.class, () -> new FileStorage(file.toString()).load());
        assertFalse(Files.exists(file));
        assertEquals("not a college", Files.readString(folder.resolve("data.bin.unreadable")));
    }
}
