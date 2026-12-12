package circa.performance;

import java.util.function.Supplier;
import java.util.function.ToIntFunction;

  
public final class PerformanceTracker {
    private RunStats last = RunStats.none();

      
    public <T> T measure(String operation, Supplier<T> action, ToIntFunction<T> count) {
        return measure(operation, null, action, count);
    }

    public <T> T measure(String operation, OperationComplexity complexity, Supplier<T> action,
                         ToIntFunction<T> count) {
        long memoryBefore = MemoryProbe.now();
        long start = System.nanoTime();
        T result = action.get();
        long nanos = System.nanoTime() - start;
        long bytes = Math.max(0, MemoryProbe.now() - memoryBefore);
        last = new RunStats(operation, complexity, count == null ? -1 : count.applyAsInt(result), nanos, bytes,
                MemoryProbe.isExact(), true);
        return result;
    }

    public RunStats last() {
        return last;
    }
}
