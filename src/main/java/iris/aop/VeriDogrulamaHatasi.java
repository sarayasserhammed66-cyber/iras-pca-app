package iris.aop;

/** Girdi verisi doğrulama kontrolünden geçemediğinde fırlatılır. */
public class VeriDogrulamaHatasi extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public VeriDogrulamaHatasi(String mesaj) {
        super(mesaj);
    }
}