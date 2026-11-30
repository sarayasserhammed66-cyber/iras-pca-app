package iris.aop;

/** Bir işlem adımı başarısız olduğunda fırlatılır. */
public class IslemHatasi extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public IslemHatasi(String mesaj, Throwable neden) {
        super(mesaj, neden);
    }

    public IslemHatasi(String mesaj) {
        super(mesaj);
    }
}
