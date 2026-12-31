package petstore.data;

import java.util.concurrent.ThreadLocalRandom;

/** Everybody shares the Petstore, so each test uses a random id that nobody else is likely to have. */
public final class Ids {

    // Above 2^53 many JSON tools round a number, and the API would then answer with a different id.
    private static final long LARGEST_SAFE_ID = 9_007_199_254_740_991L;
    private static final long SMALLEST_ID = 1_000_000_000_000L;

    private Ids() {}

    public static long newId() {
        return ThreadLocalRandom.current().nextLong(SMALLEST_ID, LARGEST_SAFE_ID);
    }
}
