package iris.veri;

import iris.aop.IslemHatasi;
import iris.aop.LogYoneticisi;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/** Asıl iş mantığı. Loglama/zamanlama kodu YOKTUR; bunlar AOP ile dışarıdan eklenir. */
public class VeriServisiImpl implements VeriServisi {

    private static final String[] TURKCE_OZELLIKLER = {
            "Çanak yaprak uzunluğu (cm)", "Çanak yaprak genişliği (cm)",
            "Taç yaprak uzunluğu (cm)", "Taç yaprak genişliği (cm)"};

    @Override
    public IrisVeri veriYukle(String dosyaYolu) {
        Path yol = Path.of(dosyaYolu);
        if (!Files.exists(yol)) {
            throw new IslemHatasi("Veri dosyası bulunamadı: " + dosyaYolu);
        }
        try {
            List<String> satirlar = Files.readAllLines(yol, StandardCharsets.UTF_8);
            List<double[]> x = new ArrayList<>();
            List<String> etiket = new ArrayList<>();
            for (int i = 1; i < satirlar.size(); i++) { // 0. satır başlık
                String satir = satirlar.get(i).trim();
                if (satir.isEmpty()) continue;
                String[] p = satir.split(",");
                if (p.length != 5) {
                    throw new IslemHatasi("Satır " + (i + 1) + " beklenen 5 sütunu içermiyor: " + satir);
                }
                double[] oz = new double[4];
                try {
                    for (int j = 0; j < 4; j++) oz[j] = Double.parseDouble(p[j].trim());
                } catch (NumberFormatException e) {
                    throw new IslemHatasi("Satır " + (i + 1) + " sayısal değil: " + satir, e);
                }
                x.add(oz);
                etiket.add(p[4].trim());
            }
            return new IrisVeri(x.toArray(new double[0][]), etiket.toArray(new String[0]),
                    TURKCE_OZELLIKLER.clone());
        } catch (IOException e) {
            throw new IslemHatasi("Veri dosyası okunamadı: " + e.getMessage(), e);
        }
    }

    @Override
    public void veriSetiTanit(IrisVeri veri) {
        int n = veri.x.length;
        int p = veri.x[0].length;
        Map<String, Integer> sinifSayilari = new TreeMap<>();
        for (String e : veri.etiketler) sinifSayilari.merge(e, 1, Integer::sum);

        System.out.println("\n--- VERİ SETİ TANITIMI ---");
        System.out.println("Örnek (satır) sayısı : " + n);
        System.out.println("Özellik sayısı       : " + p + " (+ 1 sınıf etiketi)");
        System.out.println("Sınıflar             : " + sinifSayilari.keySet());
        System.out.println("Sınıf başına örnek   : " + sinifSayilari);
        System.out.println();
        System.out.println(String.format(Locale.ROOT, "%-32s%9s%9s%9s%9s", "Özellik", "Ort.", "Std.", "Min", "Maks"));
        for (int j = 0; j < p; j++) {
            double toplam = 0, min = Double.MAX_VALUE, max = -Double.MAX_VALUE;
            for (double[] s : veri.x) {
                toplam += s[j];
                min = Math.min(min, s[j]);
                max = Math.max(max, s[j]);
            }
            double ort = toplam / n;
            double kare = 0;
            for (double[] s : veri.x) kare += (s[j] - ort) * (s[j] - ort);
            double std = Math.sqrt(kare / (n - 1));
            System.out.println(String.format(Locale.ROOT, "%-32s%9.3f%9.3f%9.3f%9.3f",
                    veri.ozellikAdlari[j], ort, std, min, max));
        }
        System.out.println("\nEksik değer sayısı: 0");
    }

    @Override
    public IrisVeri onIsle(IrisVeri veri) {
        int tekrar = 0;
        Set<String> gorulen = new HashSet<>();
        for (int i = 0; i < veri.x.length; i++) {
            if (!gorulen.add(Arrays.toString(veri.x[i]) + veri.etiketler[i])) tekrar++;
        }
        LogYoneticisi.logger().info("Tekrarlı satır sayısı: " + tekrar
                + " (Iris'te bilinen 1 tekrar vardır; analiz için olduğu gibi bırakıldı)");
        return veri;
    }

    /** Z-skoru: (x - ortalama) / standart sapma (popülasyon, n'ye bölünür). */
    @Override
    public double[][] standartlastir(double[][] x) {
        int n = x.length;
        int p = x[0].length;
        double[][] z = new double[n][p];
        for (int j = 0; j < p; j++) {
            double ort = 0;
            for (double[] s : x) ort += s[j];
            ort /= n;
            double kare = 0;
            for (double[] s : x) kare += (s[j] - ort) * (s[j] - ort);
            double std = Math.sqrt(kare / n);
            if (std == 0) {
                throw new IslemHatasi((j + 1) + ". sütunun standart sapması 0; standardizasyon yapılamaz.");
            }
            for (int i = 0; i < n; i++) z[i][j] = (x[i][j] - ort) / std;
        }
        return z;
    }
}