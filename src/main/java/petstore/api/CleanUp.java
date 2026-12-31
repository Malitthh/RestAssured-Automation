package petstore.api;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

/** Remembers how to delete what the tests made, because the Petstore is shared with everybody. */
public final class CleanUp {

    private final Queue<Runnable> steps = new ConcurrentLinkedQueue<>();

    void add(Runnable step) {
        steps.add(step);
    }

    public void run() {
        steps.forEach(Runnable::run);
        steps.clear();
    }
}
