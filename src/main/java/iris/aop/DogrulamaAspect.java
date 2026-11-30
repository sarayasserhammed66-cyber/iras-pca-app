package iris.aop;

import java.lang.reflect.Method;

/**
 * ASPECT 3: Metod çalışmadan ÖNCE girdi doğrulaması yapar.
 * Kontroller: null, boş String, boş/dikdörtgen olmayan matris, NaN/Infinity,
 * Dogrulanabilir nesneler ve (matris, bileşen sayısı) aralık kontrolü.
 */
public class DogrulamaAspect implements Aspect {
    @Override
    public boolean uygulanirMi(Method metod) {
        return metod.isAnnotationPresent(Dogrula.class);
    }

    @Override
    public void once(Method metod, Object[] args, CagriBaglami c) {
        for (int i = 0; i < args.length; i++) {
            kontrolEt(args[i], "arg" + (i + 1));
        }
        if (args.length >= 2 && args[0] instanceof double[][] && args[1] instanceof Integer) {
            int sutun = ((double[][]) args[0])[0].length;
            int k = (Integer) args[1];
            if (k < 1 || k > sutun) {
                throw new VeriDogrulamaHatasi("Bileşen sayısı 1 ile " + sutun
                        + " arasında olmalı (verilen: " + k + ").");
            }
        }
        LogYoneticisi.logger().fine("[DOĞRULAMA] " + c.ad + " -> " + args.length + " argüman geçerli");
    }

    private void kontrolEt(Object arg, String ad) {
        if (arg == null) {
            throw new VeriDogrulamaHatasi(ad + " null olamaz.");
        }
        if (arg instanceof String && ((String) arg).isBlank()) {
            throw new VeriDogrulamaHatasi(ad + " boş metin olamaz.");
        }
        if (arg instanceof double[][]) {
            matrisKontrol((double[][]) arg, ad);
        } else if (arg instanceof double[]) {
            vektorKontrol((double[]) arg, ad);
        } else if (arg instanceof String[]) {
            for (String s : (String[]) arg) {
                if (s == null) throw new VeriDogrulamaHatasi(ad + " içinde null eleman var.");
            }
        } else if (arg instanceof Dogrulanabilir) {
            ((Dogrulanabilir) arg).dogrula();
        }
    }

    private void vektorKontrol(double[] v, String ad) {
        if (v.length == 0) throw new VeriDogrulamaHatasi(ad + " boş olamaz.");
        for (double d : v) {
            if (Double.isNaN(d) || Double.isInfinite(d)) {
                throw new VeriDogrulamaHatasi(ad + " NaN veya sonsuz değer içeriyor.");
            }
        }
    }

    private void matrisKontrol(double[][] m, String ad) {
        if (m.length == 0 || m[0] == null || m[0].length == 0) {
            throw new VeriDogrulamaHatasi(ad + " matrisi boş olamaz.");
        }
        int nan = 0;
        for (double[] satir : m) {
            if (satir == null || satir.length != m[0].length) {
                throw new VeriDogrulamaHatasi(ad + " matrisi dikdörtgen (eşit uzunlukta satırlı) olmalı.");
            }
            for (double d : satir) {
                if (Double.isNaN(d) || Double.isInfinite(d)) nan++;
            }
        }
        if (nan > 0) {
            throw new VeriDogrulamaHatasi(ad + " matrisinde " + nan + " adet NaN/sonsuz değer var.");
        }
    }
}