package iris.pca;

import java.util.Locale;

/** PCA çıktılarını tutar. */
public class PcaSonucu {
    public final double[][] izdusum;      // n x k
    public final double[][] bilesenler;   // p x k (sütunlar özvektör)
    public final double[] ozdegerler;     // p
    public final double[] aciklananOran;  // p
    public final double[] kumulatif;      // p
    public final double[] ortalama;       // p

    public PcaSonucu(double[][] izdusum, double[][] bilesenler, double[] ozdegerler,
                     double[] aciklananOran, double[] kumulatif, double[] ortalama) {
        this.izdusum = izdusum;
        this.bilesenler = bilesenler;
        this.ozdegerler = ozdegerler;
        this.aciklananOran = aciklananOran;
        this.kumulatif = kumulatif;
        this.ortalama = ortalama;
    }

    @Override
    public String toString() {
        int k = bilesenler[0].length;
        return String.format(Locale.ROOT, "PcaSonucu[bileşen=%d, kümülatif varyans=%%%.2f]",
                k, kumulatif[k - 1] * 100);
    }
}