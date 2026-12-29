package college.event;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Observer and Singleton: one log for the whole run. The lazy creation is not
 * thread safe, which is fine because the program has a single thread.
 */
public class ActivityLog implements SystemObserver {
    private static ActivityLog instance;

    private final List<String> entries = new ArrayList<>();

    private ActivityLog() {
    }

    public static ActivityLog getInstance() {
        if (instance == null) {
            instance = new ActivityLog();
        }
        return instance;
    }

    @Override
    public void update(String event) {
        entries.add(event);
    }

    public List<String> getEntries() {
        return Collections.unmodifiableList(entries);
    }
}
