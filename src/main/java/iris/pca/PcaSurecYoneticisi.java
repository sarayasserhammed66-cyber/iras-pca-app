package iris.pca;

import iris.aop.Dogrula;
import iris.aop.HataYonet;
import iris.aop.Logla;
import iris.aop.MetrikTopla;
import iris.aop.Zamanla;

import java.util.Map;

/** PCA sürecini baştan sona yöneten ve sonucu doğrulayan servis. */
public interface PcaSurecYoneticisi {

    @HataYonet @Logla @Dogrula @Zamanla @MetrikTopla
    PcaSonucu pcaUygula(double[][] x, int bilesenSayisi);

    @HataYonet @Logla @Dogrula @Zamanla @MetrikTopla
    Map<String, Boolean> sonucuDogrula(double[][] x, PcaSonucu sonuc, double[] referansOranlar);
}