package college.event;

import java.util.LinkedHashSet;
import java.util.Set;

/** Observer: the subject. It does not know the concrete observers. */
public class EventPublisher {
    private final Set<SystemObserver> observers = new LinkedHashSet<>();

    public void attach(SystemObserver observer) {
        observers.add(observer);
    }

    public void detach(SystemObserver observer) {
        observers.remove(observer);
    }

    public void notifyObservers(String event) {
        for (SystemObserver observer : observers) {
            observer.update(event);
        }
    }
}
