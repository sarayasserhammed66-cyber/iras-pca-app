package iris.veri;

import iris.aop.Dogrula;
import iris.aop.HataYonet;
import iris.aop.Logla;
import iris.aop.MetrikTopla;
import iris.aop.Zamanla;

/** Veri yükleme, tanıtma ve ön işleme işlemleri. AOP annotation'ları "pointcut" görevi görür. */
public interface VeriServisi {

    @HataYonet @Logla @Dogrula @Zamanla @MetrikTopla
    IrisVeri veriYukle(String dosyaYolu);

    @HataYonet @Logla @Dogrula @Zamanla @MetrikTopla
    void veriSetiTanit(IrisVeri veri);

    @HataYonet @Logla @Dogrula @Zamanla @MetrikTopla
    IrisVeri onIsle(IrisVeri veri);

    @HataYonet @Logla @Dogrula @Zamanla @MetrikTopla
    double[][] standartlastir(double[][] x);
}