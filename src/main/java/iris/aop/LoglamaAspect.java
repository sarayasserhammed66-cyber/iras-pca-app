package iris.aop;

import java.lang.reflect.Method;

/** ASPECT 2: İşlem adımlarının başlangıç ve bitişini loglar. */
public class LoglamaAspect implements Aspect {
    @Override
    public boolean uygulanirMi(Method metod) {
        return metod.isAnnotationPresent(Logla.class);
    }

    @Override
    public void once(Method metod, Object[] args, CagriBaglami c) {
        LogYoneticisi.logger().info("[BAŞLA] " + c.ad + "(" + Ozet.argumanlar(args) + ")");
    }

    @Override
    public void basarili(Method metod, Object[] args, Object sonuc, CagriBaglami c) {
        LogYoneticisi.logger().info("[BİTTİ] " + c.ad + " -> "
                + (metod.getReturnType() == void.class ? "void" : Ozet.of(sonuc)));
    }
}