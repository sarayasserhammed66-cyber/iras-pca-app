package iris.veri;

import iris.aop.Dogrulanabilir;
import iris.aop.VeriDogrulamaHatasi;

/** Iris veri setini temsil eder: özellik matrisi, tür etiketleri ve özellik adları. */
public class IrisVeri implements Dogrulanabilir {
    public final double[][] x;
    public final String[] etiketler;
    public final String[] ozellikAdlari;

    public IrisVeri(double[][] x, String[] etiketler, String[] ozellikAdlari) {
        this.x = x;
        this.etiketler = etiketler;
        this.ozellikAdlari = ozellikAdlari;
    }

    @Override
    public void dogrula() {
        if (x == null || x.length == 0) {
            throw new VeriDogrulamaHatasi("Iris veri matrisi boş.");
        }
        if (etiketler == null || etiketler.length != x.length) {
            throw new VeriDogrulamaHatasi("Etiket sayısı örnek sayısıyla eşleşmiyor.");
        }
        if (ozellikAdlari == null || ozellikAdlari.length != x[0].length) {
            throw new VeriDogrulamaHatasi("Özellik adı sayısı sütun sayısıyla eşleşmiyor.");
        }
    }

    @Override
    public String toString() {
        return "IrisVeri(" + x.length + "x" + (x.length > 0 ? x[0].length : 0) + ")";
    }
}