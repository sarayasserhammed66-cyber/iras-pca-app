package iris.aop;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;

/** Geçerli iş parçacığının şimdiye kadar ayırdığı toplam bellek (bayt). */
public final class BellekOlcer {
    private BellekOlcer() {
    }

    public static long simdikiBayt() {
        try {
            ThreadMXBean bean = ManagementFactory.getThreadMXBean();
            if (bean instanceof com.sun.management.ThreadMXBean) {
                return ((com.sun.management.ThreadMXBean) bean)
                        .getThreadAllocatedBytes(Thread.currentThread().getId());
            }
        } catch (Throwable ignored) {
            // Desteklenmiyorsa yığın kullanımına geç
        }
        Runtime r = Runtime.getRuntime();
        return r.totalMemory() - r.freeMemory();
    }
}