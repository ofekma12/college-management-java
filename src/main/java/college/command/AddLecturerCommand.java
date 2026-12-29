package college.command;

import college.model.College;
import college.model.Lecturer;

public class AddLecturerCommand implements Command {
    private final College college;
    private final Lecturer lecturer;

    public AddLecturerCommand(College college, Lecturer lecturer) {
        this.college = college;
        this.lecturer = lecturer;
    }

    @Override
    public boolean execute() {
        return college.addLecturer(lecturer);
    }

    @Override
    public void undo() {
        college.removeLecturer(lecturer);
    }

    @Override
    public String getDescription() {
        return "Add lecturer \"" + lecturer.getName() + "\"";
    }
}
