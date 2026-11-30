package iris;

import iris.aop.AspectProxyFabrikasi;
import iris.aop.LogYoneticisi;
import iris.aop.MetrikToplayici;
import iris.gorsel.GorsellestirmeServisi;
import iris.gorsel.GorsellestirmeServisiImpl;
import iris.pca.PcaMotoru;
import iris.pca.PcaMotoruImpl;
import iris.pca.PcaSurecYoneticisi;
import iris.pca.PcaSurecYoneticisiImpl;
import iris.veri.VeriServisi;
import iris.veri.VeriServisiImpl;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/** Iris + PCA + AOP uygulamasının giriş noktası. */
public class Main {
    public static void main(String[] args) {
        System.setProperty("java.awt.headless", "true");
        System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8));
        String csv = args.length > 0 ? args[0] : "veri/iris.csv";

        // Her servis, aspect'lerle dolu bir PROXY ile sarılır.
        VeriServisi veri = AspectProxyFabrikasi.sar(new VeriServisiImpl(), VeriServisi.class);
        PcaMotoru motor = AspectProxyFabrikasi.sar(new PcaMotoruImpl(), PcaMotoru.class);
        PcaSurecYoneticisi pca = AspectProxyFabrikasi.sar(new PcaSurecYoneticisiImpl(motor), PcaSurecYoneticisi.class);
        GorsellestirmeServisi gorsel = AspectProxyFabrikasi.sar(new GorsellestirmeServisiImpl(), GorsellestirmeServisi.class);
        AnaAkis akis = AspectProxyFabrikasi.sar(new AnaAkisImpl(veri, pca, gorsel), AnaAkis.class);
        HataGosterimi hatalar = AspectProxyFabrikasi.sar(new HataGosterimiImpl(pca, veri), HataGosterimi.class);

        try {
            double[][] xStd = akis.calistir(csv);

            System.out.println("\n--- HATA YÖNETİMİ GÖSTERİMİ (bilinçli hatalar) ---");
            hatalar.nanIcerenVeri();
            hatalar.gecersizBilesenSayisi(xStd);
            hatalar.sifiraBolme(0);
            hatalar.olmayanDosya();

            MetrikToplayici.ornek().tabloYazdir();
            MetrikToplayici.ornek().csvKaydet("cikti/performans_metrikleri.csv");
            System.out.println("\nGrafikler 'cikti/', loglar 'loglar/' klasörüne kaydedildi.");
        } catch (RuntimeException e) {
            LogYoneticisi.logger().severe("Uygulama sonlandı: " + e.getMessage());
            System.exit(1);
        }
    }
}