package iris.aop;

import java.lang.reflect.Method;

/** ASPECT 4: Hataları yakalar, loglar, sayar ve kontrollü şekilde iletir veya yutar. */
public class HataYonetimiAspect implements Aspect {
    @Override
    public boolean uygulanirMi(Method metod) {
        return metod.isAnnotationPresent(HataYonet.class);
    }

    @Override
    public Throwable hatali(Method metod, Object[] args, Throwable hata, CagriBaglami c) {
        MetrikToplayici.ornek().hataSay(c.ad);
        boolean firlat = metod.getAnnotation(HataYonet.class).firlat();

        if (hata instanceof VeriDogrulamaHatasi) {
            LogYoneticisi.logger().severe("[DOĞRULAMA HATASI] " + c.ad + ": " + hata.getMessage());
        } else if (hata instanceof IslemHatasi) {
            LogYoneticisi.logger().severe("[İŞLEM HATASI] " + c.ad + ": " + hata.getMessage());
        } else {
            java.util.logging.LogRecord kayit = new java.util.logging.LogRecord(
                    java.util.logging.Level.SEVERE,
                    "[BEKLENMEYEN HATA] " + c.ad + ": " + hata.getClass().getSimpleName() + ": " + hata.getMessage());
            kayit.setThrown(hata);
            LogYoneticisi.logger().log(kayit);
        }

        if (!firlat) {
            return null; // Hata yutuldu
        }
        if (hata instanceof VeriDogrulamaHatasi || hata instanceof IslemHatasi) {
            return hata;
        }
        return new IslemHatasi(c.ad + " başarısız: " + hata.getMessage(), hata);
    }
}