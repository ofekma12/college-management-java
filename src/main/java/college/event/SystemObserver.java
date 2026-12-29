package college.event;

/** Observer: implemented by anyone who wants to know when something happens. */
public interface SystemObserver {
    void update(String event);
}
