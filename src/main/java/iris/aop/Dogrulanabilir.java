package iris.aop;

/** Kendi geçerliliğini kontrol edebilen veri nesneleri için arayüz. */
public interface Dogrulanabilir {
    /** Geçersizse VeriDogrulamaHatasi fırlatmalıdır. */
    void dogrula();
}