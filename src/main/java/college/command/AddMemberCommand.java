package college.command;

import college.model.Committee;
import college.model.Lecturer;

public class AddMemberCommand implements Command {
    private final Committee committee;
    private final Lecturer lecturer;

    public AddMemberCommand(Committee committee, Lecturer lecturer) {
        this.committee = committee;
        this.lecturer = lecturer;
    }

    @Override
    public boolean execute() {
        return committee.addMember(lecturer);
    }

    @Override
    public void undo() {
        committee.removeMember(lecturer);
    }

    @Override
    public String getDescription() {
        return "Add \"" + lecturer.getName() + "\" to committee \"" + committee.getName() + "\"";
    }
}
