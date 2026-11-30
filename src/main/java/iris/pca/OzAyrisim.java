package iris.pca;

/** Özdeğer ayrışımı sonucu: büyükten küçüğe sıralı özdeğerler ve sütun özvektörler. */
public class OzAyrisim {
    public final double[] degerler;
    public final double[][] vektorler; // vektorler[satir][sutun], sütun = özvektör

    public OzAyrisim(double[] degerler, double[][] vektorler) {
        this.degerler = degerler;
        this.vektorler = vektorler;
    }

    @Override
    public String toString() {
        return "OzAyrisim[" + degerler.length + " özdeğer]";
    }
}