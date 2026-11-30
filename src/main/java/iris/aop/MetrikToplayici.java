package iris.aop;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/** Her metod için çağrı sayısı, süre, bellek ve hata sayılarını toplar (singleton). */
public final class MetrikToplayici {
    private static final MetrikToplayici ORNEK = new MetrikToplayici();

    private static final class Metrik {
        long cagri;
        long hata;
        long toplamNs;
        long minNs = Long.MAX_VALUE;
        long maxNs;
        long toplamBayt;
    }

    private final Map<String, Metrik> metrikler = new TreeMap<>();

    private MetrikToplayici() {
    }

    public static MetrikToplayici ornek() {
        return ORNEK;
    }

    private Metrik al(String ad) {
        return metrikler.computeIfAbsent(ad, k -> new Metrik());
    }

    public synchronized void kaydet(String ad, long sureNs, long bayt) {
        Metrik m = al(ad);
        m.cagri++;
        m.toplamNs += sureNs;
        m.minNs = Math.min(m.minNs, sureNs);
        m.maxNs = Math.max(m.maxNs, sureNs);
        m.toplamBayt += bayt;
    }

    public synchronized void hataSay(String ad) {
        al(ad).hata++;
    }

    private static double ms(long ns) {
        return ns / 1_000_000.0;
    }

    public synchronized void tabloYazdir() {
        String cizgi = "=".repeat(112);
        System.out.println("\n" + cizgi);
        System.out.println(String.format(Locale.ROOT, "%-42s%7s%13s%13s%13s%14s%6s",
                "METOD", "ÇAĞRI", "TOPLAM(ms)", "ORT(ms)", "MAX(ms)", "BELLEK(KB)", "HATA"));
        System.out.println("-".repeat(112));
        for (Map.Entry<String, Metrik> e : metrikler.entrySet()) {
            Metrik m = e.getValue();
            double ort = m.cagri == 0 ? 0 : ms(m.toplamNs) / m.cagri;
            double bellek = m.cagri == 0 ? 0 : m.toplamBayt / 1024.0 / m.cagri;
            System.out.println(String.format(Locale.ROOT, "%-42s%7d%13.3f%13.3f%13.3f%14.2f%6d",
                    e.getKey(), m.cagri, ms(m.toplamNs), ort, ms(m.maxNs), bellek, m.hata));
        }
        System.out.println(cizgi);
        System.out.println("Not: Süre ve bellek değerleri iç içe çağrıları da kapsar (kapsayıcı ölçüm).");
    }

    public synchronized void csvKaydet(String yol) {
        try {
            Path p = Path.of(yol);
            if (p.getParent() != null) Files.createDirectories(p.getParent());
            try (PrintWriter w = new PrintWriter(Files.newBufferedWriter(p, StandardCharsets.UTF_8))) {
                w.println("metod,cagri_sayisi,toplam_sure_ms,ortalama_sure_ms,min_sure_ms,max_sure_ms,ortalama_bellek_kb,hata_sayisi");
                for (Map.Entry<String, Metrik> e : metrikler.entrySet()) {
                    Metrik m = e.getValue();
                    double ort = m.cagri == 0 ? 0 : ms(m.toplamNs) / m.cagri;
                    double min = m.cagri == 0 ? 0 : ms(m.minNs);
                    double bellek = m.cagri == 0 ? 0 : m.toplamBayt / 1024.0 / m.cagri;
                    w.println(String.format(Locale.ROOT, "%s,%d,%.3f,%.3f,%.3f,%.3f,%.2f,%d",
                            e.getKey(), m.cagri, ms(m.toplamNs), ort, min, ms(m.maxNs), bellek, m.hata));
                }
            }
        } catch (IOException ex) {
            throw new IslemHatasi("Metrik CSV dosyası yazılamadı: " + ex.getMessage(), ex);
        }
    }
}