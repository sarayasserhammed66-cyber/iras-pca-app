package iris.pca;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * PCA sürecini yönetir. İç adımlar için PcaMotoru'nun PROXY'sini kullanır;
 * böylece her alt adım da aspect'lerle (zaman, log, metrik) izlenir.
 */
public class PcaSurecYoneticisiImpl implements PcaSurecYoneticisi {
    private final PcaMotoru motor;

    public PcaSurecYoneticisiImpl(PcaMotoru motorProxy) {
        this.motor = motorProxy;
    }

    @Override
    public PcaSonucu pcaUygula(double[][] x, int bilesenSayisi) {
        double[] ortalama = motor.ortalama(x);
        double[][] c = motor.kovaryansMatrisi(x);
        OzAyrisim oz = motor.ozdegerAyristirmasi(c);

        int p = x[0].length;
        double[][] w = new double[p][bilesenSayisi];
        for (int i = 0; i < p; i++) for (int j = 0; j < bilesenSayisi; j++) w[i][j] = oz.vektorler[i][j];

        double[][] z = motor.izdusum(x, w);

        double toplam = 0;
        for (double d : oz.degerler) toplam += d;
        double[] oran = new double[p];
        double[] kum = new double[p];
        double birikim = 0;
        for (int i = 0; i < p; i++) {
            oran[i] = oz.degerler[i] / toplam;
            birikim += oran[i];
            kum[i] = birikim;
        }
        return new PcaSonucu(z, w, oz.degerler, oran, kum, ortalama);
    }

    /**
     * Doğruluk testleri:
     * 1) C·v = λ·v (özdeğer denklemi)  2) bileşenler ortonormal  3) iz(C) = Σλ
     * 4) açıklanan varyans oranları scikit-learn referansıyla aynı
     * 5) izdüşümün varyansı = özdeğer
     */
    @Override
    public Map<String, Boolean> sonucuDogrula(double[][] x, PcaSonucu s, double[] referansOranlar) {
        double[][] c = motor.kovaryansMatrisi(x);
        int p = c.length, k = s.bilesenler[0].length;
        Map<String, Boolean> rapor = new LinkedHashMap<>();

        double enBuyukHata = 0;
        for (int j = 0; j < k; j++) {
            for (int i = 0; i < p; i++) {
                double cv = 0;
                for (int m = 0; m < p; m++) cv += c[i][m] * s.bilesenler[m][j];
                enBuyukHata = Math.max(enBuyukHata, Math.abs(cv - s.ozdegerler[j] * s.bilesenler[i][j]));
            }
        }
        rapor.put("ozdeger_denklemi_Cv=lv", enBuyukHata < 1e-9);

        boolean ortonormal = true;
        for (int a = 0; a < k; a++) {
            for (int b = 0; b < k; b++) {
                double nokta = 0;
                for (int i = 0; i < p; i++) nokta += s.bilesenler[i][a] * s.bilesenler[i][b];
                if (Math.abs(nokta - (a == b ? 1.0 : 0.0)) > 1e-9) ortonormal = false;
            }
        }
        rapor.put("bilesenler_ortonormal", ortonormal);

        double iz = 0, ozToplam = 0;
        for (int i = 0; i < p; i++) iz += c[i][i];
        for (double d : s.ozdegerler) ozToplam += d;
        rapor.put("iz(C)=ozdegerler_toplami", Math.abs(iz - ozToplam) < 1e-9);

        boolean referansAyni = referansOranlar.length == s.aciklananOran.length;
        for (int i = 0; referansAyni && i < referansOranlar.length; i++) {
            if (Math.abs(referansOranlar[i] - s.aciklananOran[i]) > 1e-9) referansAyni = false;
        }
        rapor.put("varyans_orani_scikit-learn_ile_ayni", referansAyni);

        boolean varyansUyumlu = true;
        int n = s.izdusum.length;
        for (int j = 0; j < k; j++) {
            double ort = 0, kare = 0;
            for (double[] r : s.izdusum) ort += r[j];
            ort /= n;
            for (double[] r : s.izdusum) kare += (r[j] - ort) * (r[j] - ort);
            if (Math.abs(kare / (n - 1) - s.ozdegerler[j]) > 1e-9) varyansUyumlu = false;
        }
        rapor.put("izdusum_varyansi=ozdeger", varyansUyumlu);
        return rapor;
    }
}