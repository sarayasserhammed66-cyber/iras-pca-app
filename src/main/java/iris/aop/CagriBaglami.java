package iris.aop;

import java.lang.reflect.Method;

/** Tek bir metod çağrısına ait bilgileri aspect'ler arasında taşır. */
public class CagriBaglami {
    public final String ad;
    public long zamanlamaBaslangicNs;
    public long metrikBaslangicNs;
    public long metrikBaslangicBayt;

    public CagriBaglami(Method metod) {
        this.ad = metod.getDeclaringClass().getSimpleName() + "." + metod.getName();
    }
}