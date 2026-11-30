package iris.gorsel;

import iris.aop.Dogrula;
import iris.aop.HataYonet;
import iris.aop.Logla;
import iris.aop.MetrikTopla;
import iris.aop.Zamanla;

/** PCA sonuçlarının grafiklerini PNG olarak üretir. Dönen değer: dosya yolu. */
public interface GorsellestirmeServisi {

    @HataYonet @Logla @Dogrula @Zamanla @MetrikTopla
    String dagilimGrafigi(double[][] izdusum, String[] etiketler, double[] oranlar);

    @HataYonet @Logla @Dogrula @Zamanla @MetrikTopla
    String varyansGrafigi(double[] oranlar);

    @HataYonet @Logla @Dogrula @Zamanla @MetrikTopla
    String yukGrafigi(double[][] bilesenler, String[] ozellikAdlari);
}