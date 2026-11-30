package iris;

import iris.gorsel.GorsellestirmeServisi;
import iris.pca.PcaSonucu;
import iris.pca.PcaSurecYoneticisi;
import iris.veri.IrisVeri;
import iris.veri.VeriServisi;

import java.util.Locale;
import java.util.Map;

public class AnaAkisImpl implements AnaAkis {
    /** scikit-learn (StandardScaler + PCA) ile elde edilen referans varyans oranları. */
    private static final double[] REFERANS_ORANLAR = {
            0.729624454132999, 0.2285076178670174, 0.036689218892828744, 0.005178709107154767};

    private final VeriServisi veri;
    private final PcaSurecYoneticisi pca;
    private final GorsellestirmeServisi gorsel;

    public AnaAkisImpl(VeriServisi veri, PcaSurecYoneticisi pca, GorsellestirmeServisi gorsel) {
        this.veri = veri;
        this.pca = pca;
        this.gorsel = gorsel;
    }

    @Override
    public double[][] calistir(String csvYolu) {
        // 1) Veri yükleme ve tanıtma
        IrisVeri iris = veri.veriYukle(csvYolu);
        veri.veriSetiTanit(iris);

        // 2) Ön işleme
        iris = veri.onIsle(iris);
        double[][] xStd = veri.standartlastir(iris.x);

        // 3) PCA ve doğrulama
        PcaSonucu sonuc = pca.pcaUygula(xStd, 2);
        Map<String, Boolean> dogrulama = pca.sonucuDogrula(xStd, sonuc, REFERANS_ORANLAR);

        System.out.println("\n--- PCA SONUÇLARI ---");
        for (int i = 0; i < sonuc.ozdegerler.length; i++) {
            System.out.println(String.format(Locale.ROOT,
                    "PC%d: özdeğer=%.4f  varyans=%%%.2f  kümülatif=%%%.2f",
                    i + 1, sonuc.ozdegerler[i], sonuc.aciklananOran[i] * 100, sonuc.kumulatif[i] * 100));
        }
        System.out.println("\nDoğrulama testleri:");
        dogrulama.forEach((ad, ok) -> System.out.println("  " + (ok ? "[GEÇTİ] " : "[KALDI] ") + ad));

        // 4) Görselleştirme
        gorsel.dagilimGrafigi(sonuc.izdusum, iris.etiketler, sonuc.aciklananOran);
        gorsel.varyansGrafigi(sonuc.aciklananOran);
        gorsel.yukGrafigi(sonuc.bilesenler, iris.ozellikAdlari);
        return xStd;
    }
}