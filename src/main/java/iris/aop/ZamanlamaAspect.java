package iris.aop;

import java.lang.reflect.Method;
import java.util.Locale;

/** ASPECT 1: Metod çağrılarının süresini ölçer ve loglar. */
public class ZamanlamaAspect implements Aspect {
    @Override
    public boolean uygulanirMi(Method metod) {
        return metod.isAnnotationPresent(Zamanla.class);
    }

    @Override
    public void once(Method metod, Object[] args, CagriBaglami c) {
        c.zamanlamaBaslangicNs = System.nanoTime();
    }

    @Override
    public void sonunda(Method metod, Object[] args, CagriBaglami c) {
        double ms = (System.nanoTime() - c.zamanlamaBaslangicNs) / 1_000_000.0;
        LogYoneticisi.logger().fine(String.format(Locale.ROOT, "[ZAMANLAMA] %s -> %.3f ms", c.ad, ms));
    }
}