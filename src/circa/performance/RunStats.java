package circa.performance;

import java.util.Locale;

  
public final class RunStats {
    private static final RunStats NONE = new RunStats("", null, -1, 0, 0, true, false);

    private final String operation;
    private final OperationComplexity complexity;
    private final int results;
    private final long nanos;
    private final long bytes;
    private final boolean exactMemory;
    private final boolean measured;

    RunStats(String operation, OperationComplexity complexity, int results, long nanos, long bytes,
             boolean exactMemory, boolean measured) {
        this.operation = operation;
        this.complexity = complexity;
        this.results = results;
        this.nanos = nanos;
        this.bytes = bytes;
        this.exactMemory = exactMemory;
        this.measured = measured;
    }

      
    public static RunStats none() {
        return NONE;
    }

    public boolean isMeasured() {
        return measured;
    }

    public String getOperation() {
        return operation;
    }

    public long getNanos() {
        return nanos;
    }

    public long getBytes() {
        return bytes;
    }

    public String timeText() {
        if (nanos < 1_000) {
            return nanos + " ns";
        }
        if (nanos < 1_000_000_000L) {
            return String.format(Locale.ROOT, "%.3f ms", nanos / 1_000_000.0);
        }
        return String.format(Locale.ROOT, "%.2f s", nanos / 1_000_000_000.0);
    }

    public String memoryText() {
        String size;
        if (bytes < 1024) {
            size = bytes + " B";
        } else if (bytes < 1024 * 1024) {
            size = String.format(Locale.ROOT, "%.1f KB", bytes / 1024.0);
        } else {
            size = String.format(Locale.ROOT, "%.2f MB", bytes / (1024.0 * 1024.0));
        }
        return exactMemory ? size : "~" + size;
    }

      
    public String summary() {
        if (!measured) {
            return "Time: - | Memory: -";
        }
        StringBuilder line = new StringBuilder(operation);
        if (results >= 0) {
            line.append(" | ").append(results).append(results == 1 ? " result" : " results");
        }
        line.append(" | Time: ").append(timeText()).append(" | Memory: ").append(memoryText());
        if (complexity != null) {
            line.append(" | Complexity: ").append(complexity.getNotation());
        }
        return line.toString();
    }

      
    public String details() {
        if (!measured) {
            return "Run a search, sort or filter to see how long it takes and how much memory it uses.";
        }
        String estimate = complexity == null ? ""
                : "<br>Estimated time complexity: " + complexity.getNotation()
                + "<br>" + complexity.getExplanation()
                + (results >= 0 ? "<br>This run: k = " + results : "");
        return "<html>" + operation + "<br>Execution time: " + timeText() + " (" + nanos + " ns)"
                + "<br>Memory: " + memoryText() + " (" + bytes + " bytes) "
                + (exactMemory ? "allocated by this operation"
                : "estimated from the heap size, because exact counting is not available in this Java")
                + estimate + "</html>";
    }
}
