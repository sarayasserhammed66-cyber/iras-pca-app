package iris;

import iris.aop.HataYonet;
import iris.aop.Logla;
import iris.aop.MetrikTopla;
import iris.aop.Zamanla;

/** Hata yönetimi aspect'ini göstermek için bilinçli hatalar üretir (firlat=false: hata yutulur). */
public interface HataGosterimi {

    @HataYonet(firlat = false) @Logla @Zamanla @MetrikTopla
    Object nanIcerenVeri();

    @HataYonet(firlat = false) @Logla @Zamanla @MetrikTopla
    Object gecersizBilesenSayisi(double[][] x);

    @HataYonet(firlat = false) @Logla @Zamanla @MetrikTopla
    Object sifiraBolme(int bolen);

    @HataYonet(firlat = false) @Logla @Zamanla @MetrikTopla
    Object olmayanDosya();
}
