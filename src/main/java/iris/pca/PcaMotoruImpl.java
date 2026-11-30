package iris.pca;

import iris.aop.IslemHatasi;

import java.util.Arrays;
import java.util.Comparator;
import java.util.stream.IntStream;

/** PCA'nın sıfırdan (harici kütüphane kullanmadan) gerçeklenmesi. */
public class PcaMotoruImpl implements PcaMotoru {

    @Override
    public double[] ortalama(double[][] x) {
        int n = x.length, p = x[0].length;
        double[] o = new double[p];
        for (double[] s : x) for (int j = 0; j < p; j++) o[j] += s[j];
        for (int j = 0; j < p; j++) o[j] /= n;
        return o;
    }

    /** C = (1/(n-1)) * Xc^T * Xc */
    @Override
    public double[][] kovaryansMatrisi(double[][] x) {
        int n = x.length, p = x[0].length;
        if (n < 2) throw new IslemHatasi("Kovaryans için en az 2 örnek gerekir.");
        double[] o = ortalama(x);
        double[][] c = new double[p][p];
        for (double[] s : x) {
            for (int i = 0; i < p; i++) {
                for (int j = i; j < p; j++) {
                    c[i][j] += (s[i] - o[i]) * (s[j] - o[j]);
                }
            }
        }
        for (int i = 0; i < p; i++) {
            for (int j = i; j < p; j++) {
                c[i][j] /= (n - 1);
                c[j][i] = c[i][j];
            }
        }
        return c;
    }

    /** Simetrik matris için Jacobi özdeğer algoritması. */
    @Override
    public OzAyrisim ozdegerAyristirmasi(double[][] kovaryans) {
        int n = kovaryans.length;
        if (kovaryans[0].length != n) throw new IslemHatasi("Kovaryans matrisi kare olmalı.");
        double[][] a = new double[n][];
        for (int i = 0; i < n; i++) a[i] = kovaryans[i].clone();
        double[][] v = new double[n][n];
        for (int i = 0; i < n; i++) v[i][i] = 1.0;

        boolean yakinsadi = false;
        for (int tur = 0; tur < 100 && !yakinsadi; tur++) {
            double disKare = 0;
            for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) disKare += a[i][j] * a[i][j];
            if (disKare < 1e-24) {
                yakinsadi = true;
                break;
            }
            for (int p = 0; p < n - 1; p++) {
                for (int q = p + 1; q < n; q++) {
                    if (Math.abs(a[p][q]) < 1e-300) continue;
                    double teta = (a[q][q] - a[p][p]) / (2.0 * a[p][q]);
                    double t = teta >= 0
                            ? 1.0 / (teta + Math.sqrt(teta * teta + 1.0))
                            : -1.0 / (-teta + Math.sqrt(teta * teta + 1.0));
                    double cs = 1.0 / Math.sqrt(t * t + 1.0);
                    double sn = t * cs;
                    for (int k = 0; k < n; k++) {
                        double akp = a[k][p], akq = a[k][q];
                        a[k][p] = cs * akp - sn * akq;
                        a[k][q] = sn * akp + cs * akq;
                    }
                    for (int k = 0; k < n; k++) {
                        double apk = a[p][k], aqk = a[q][k];
                        a[p][k] = cs * apk - sn * aqk;
                        a[q][k] = sn * apk + cs * aqk;
                    }
                    for (int k = 0; k < n; k++) {
                        double vkp = v[k][p], vkq = v[k][q];
                        v[k][p] = cs * vkp - sn * vkq;
                        v[k][q] = sn * vkp + cs * vkq;
                    }
                }
            }
        }

        Integer[] sira = IntStream.range(0, n).boxed().toArray(Integer[]::new);
        final double[][] aSon = a;
        Arrays.sort(sira, Comparator.comparingDouble((Integer i) -> aSon[i][i]).reversed());

        double[] degerler = new double[n];
        double[][] vektorler = new double[n][n];
        for (int k = 0; k < n; k++) {
            int kaynak = sira[k];
            degerler[k] = a[kaynak][kaynak];
            // İşaret kuralı: mutlak değeri en büyük katsayı pozitif olsun (sonuç tekrarlanabilir olur)
            int enBuyuk = 0;
            for (int i = 1; i < n; i++) if (Math.abs(v[i][kaynak]) > Math.abs(v[enBuyuk][kaynak])) enBuyuk = i;
            double isaret = v[enBuyuk][kaynak] < 0 ? -1.0 : 1.0;
            for (int i = 0; i < n; i++) vektorler[i][k] = isaret * v[i][kaynak];
        }
        return new OzAyrisim(degerler, vektorler);
    }

    /** Z = (X - ortalama) * W */
    @Override
    public double[][] izdusum(double[][] x, double[][] bilesenler) {
        int n = x.length, p = x[0].length, k = bilesenler[0].length;
        if (bilesenler.length != p) throw new IslemHatasi("Bileşen satır sayısı özellik sayısına eşit olmalı.");
        double[] o = ortalama(x);
        double[][] z = new double[n][k];
        for (int i = 0; i < n; i++) {
            for (int c = 0; c < k; c++) {
                double t = 0;
                for (int j = 0; j < p; j++) t += (x[i][j] - o[j]) * bilesenler[j][c];
                z[i][c] = t;
            }
        }
        return z;
    }
}