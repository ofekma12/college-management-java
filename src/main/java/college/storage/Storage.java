package college.storage;

import college.model.College;

import java.io.IOException;

/** The UI depends on this and not on files. */
public interface Storage {
    /** Returns null if nothing was saved yet. */
    College load() throws IOException;

    void save(College college) throws IOException;
}
