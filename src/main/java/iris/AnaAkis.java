package iris;

import iris.aop.HataYonet;
import iris.aop.Logla;
import iris.aop.MetrikTopla;
import iris.aop.Zamanla;

/** Tüm uygulama akışı; toplam süre de AOP ile ölçülür. */
public interface AnaAkis {

    @HataYonet @Logla @Zamanla @MetrikTopla
    double[][] calistir(String csvYolu);
}