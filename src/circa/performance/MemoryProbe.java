package circa.performance;

import java.lang.management.ManagementFactory;

 



 
final class MemoryProbe {
    private static final boolean EXACT;
    private static final Reader READER;

    private interface Reader {
        long now();
    }

    static {
        Reader reader = null;
        try {
            reader = Precise.create();
        } catch (Throwable unavailable) {
            
        }
        EXACT = reader != null;
        READER = reader != null ? reader : () -> {
            Runtime runtime = Runtime.getRuntime();
            return runtime.totalMemory() - runtime.freeMemory();
        };
    }

      
    private static final class Precise {
        static Reader create() {
            java.lang.management.ThreadMXBean base = ManagementFactory.getThreadMXBean();
            if (base instanceof com.sun.management.ThreadMXBean) {
                com.sun.management.ThreadMXBean bean = (com.sun.management.ThreadMXBean) base;
                if (bean.isThreadAllocatedMemorySupported() && bean.isThreadAllocatedMemoryEnabled()) {
                    return bean::getCurrentThreadAllocatedBytes;
                }
            }
            return null;
        }
    }

    private MemoryProbe() {
    }

    static long now() {
        return READER.now();
    }

    static boolean isExact() {
        return EXACT;
    }
}
