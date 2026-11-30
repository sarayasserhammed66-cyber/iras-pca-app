package iris;

import iris.pca.PcaSurecYoneticisi;
import iris.veri.VeriServisi;

public class HataGosterimiImpl implements HataGosterimi {
    private final PcaSurecYoneticisi pca;
    private final VeriServisi veri;

    public HataGosterimiImpl(PcaSurecYoneticisi pcaProxy, VeriServisi veriProxy) {
        this.pca = pcaProxy;
        this.veri = veriProxy;
    }

    @Override
    public Object nanIcerenVeri() {
        double[][] bozuk = {{1.0, 2.0}, {Double.NaN, 4.0}, {5.0, 6.0}};
        return pca.pcaUygula(bozuk, 1); // Doğrulama aspect'i NaN'ı yakalar
    }

    @Override
    public Object gecersizBilesenSayisi(double[][] x) {
        return pca.pcaUygula(x, 10); // Doğrulama aspect'i aralık hatasını yakalar
    }

    @Override
    public Object sifiraBolme(int bolen) {
        return 1 / bolen; // Beklenmeyen çalışma zamanı hatası (ArithmeticException)
    }

    @Override
    public Object olmayanDosya() {
        return veri.veriYukle("veri/yok.csv"); // İşlem hatası
    }
}