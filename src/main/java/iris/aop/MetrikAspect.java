package iris.aop;

import java.lang.reflect.Method;

/** ASPECT 5: Süre ve bellek ölçümünü MetrikToplayici'ya kaydeder. */
public class MetrikAspect implements Aspect {
    @Override
    public boolean uygulanirMi(Method metod) {
        return metod.isAnnotationPresent(MetrikTopla.class);
    }

    @Override
    public void once(Method metod, Object[] args, CagriBaglami c) {
        c.metrikBaslangicBayt = BellekOlcer.simdikiBayt();
        c.metrikBaslangicNs = System.nanoTime();
    }

    @Override
    public void sonunda(Method metod, Object[] args, CagriBaglami c) {
        long sure = System.nanoTime() - c.metrikBaslangicNs;
        long bayt = Math.max(0, BellekOlcer.simdikiBayt() - c.metrikBaslangicBayt);
        MetrikToplayici.ornek().kaydet(c.ad, sure, bayt);
    }
}
