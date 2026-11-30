package iris.aop;

import java.lang.reflect.Method;

/**
 * Tüm aspect'lerin (kesitlerin) uyguladığı arayüz.
 *
 * uygulanirMi : "Pointcut" - aspect hangi metodlara uygulanır?
 * once        : "Before advice"  - metoddan önce
 * basarili    : "AfterReturning" - metod başarıyla bitince
 * hatali      : "AfterThrowing"  - metod hata fırlatınca (null döndürmek hatayı yutar)
 * sonunda     : "After (finally)" - her durumda en son
 */
public interface Aspect {

    boolean uygulanirMi(Method metod);

    default void once(Method metod, Object[] args, CagriBaglami baglam) {
    }

    default void basarili(Method metod, Object[] args, Object sonuc, CagriBaglami baglam) {
    }

    default Throwable hatali(Method metod, Object[] args, Throwable hata, CagriBaglami baglam) {
        return hata;
    }

    default void sonunda(Method metod, Object[] args, CagriBaglami baglam) {
    }
}