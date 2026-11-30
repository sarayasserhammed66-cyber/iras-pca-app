package iris.aop;

import java.util.Arrays;

/** Log mesajları için argüman/sonuç değerlerini kısa ve güvenli şekilde özetler. */
final class Ozet {
    private Ozet() {
    }

    static String of(Object d) {
        if (d == null) return "null";
        if (d instanceof double[][]) {
            double[][] m = (double[][]) d;
            return "double[" + m.length + "][" + (m.length > 0 ? m[0].length : 0) + "]";
        }
        if (d instanceof double[]) return "double[" + ((double[]) d).length + "]";
        if (d instanceof String[]) return "String[" + ((String[]) d).length + "]";
        String s = String.valueOf(d);
        return s.length() <= 60 ? s : s.substring(0, 57) + "...";
    }

    static String argumanlar(Object[] args) {
        return Arrays.stream(args).map(Ozet::of).reduce((a, b) -> a + ", " + b).orElse("");
    }
}