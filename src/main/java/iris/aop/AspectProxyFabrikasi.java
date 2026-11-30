package iris.aop;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

/**
 * AOP'nin çekirdeği: JDK dinamik proxy ile bir nesneyi sarar.
 * Proxy üzerinden yapılan her metod çağrısı önce aspect zincirinden geçer.
 * (Spring AOP de aynı mekanizmayı kullanır.)
 *
 * Aspect sırası (dıştan içe):
 * HataYonetimi > Loglama > Doğrulama > Zamanlama > Metrik > asıl metod
 */
public final class AspectProxyFabrikasi {
    private static final List<Aspect> ASPECTLER = List.of(
            new HataYonetimiAspect(),
            new LoglamaAspect(),
            new DogrulamaAspect(),
            new ZamanlamaAspect(),
            new MetrikAspect());

    private AspectProxyFabrikasi() {
    }

    @SuppressWarnings("unchecked")
    public static <T> T sar(T hedef, Class<T> arayuz) {
        return (T) Proxy.newProxyInstance(arayuz.getClassLoader(),
                new Class<?>[]{arayuz}, new Yonlendirici(hedef));
    }

    private static final class Yonlendirici implements InvocationHandler {
        private final Object hedef;

        Yonlendirici(Object hedef) {
            this.hedef = hedef;
        }

        @Override
        public Object invoke(Object proxy, Method metod, Object[] argumanlar) throws Throwable {
            if (metod.getDeclaringClass() == Object.class) {
                return metod.invoke(hedef, argumanlar);
            }
            Object[] args = argumanlar == null ? new Object[0] : argumanlar;

            List<Aspect> uygulanan = new ArrayList<>();
            for (Aspect a : ASPECTLER) {
                if (a.uygulanirMi(metod)) uygulanan.add(a);
            }

            CagriBaglami baglam = new CagriBaglami(metod);
            int girilen = 0;
            Object sonuc = null;
            Throwable hata = null;

            try {
                for (Aspect a : uygulanan) {
                    a.once(metod, args, baglam);
                    girilen++;
                }
                try {
                    sonuc = metod.invoke(hedef, args);
                } catch (InvocationTargetException e) {
                    throw e.getCause();
                }
            } catch (Throwable t) {
                hata = t;
            }

            if (hata == null) {
                for (int i = girilen - 1; i >= 0; i--) {
                    uygulanan.get(i).basarili(metod, args, sonuc, baglam);
                }
            } else {
                for (int i = girilen - 1; i >= 0 && hata != null; i--) {
                    hata = uygulanan.get(i).hatali(metod, args, hata, baglam);
                }
            }
            for (int i = girilen - 1; i >= 0; i--) {
                uygulanan.get(i).sonunda(metod, args, baglam);
            }

            if (hata != null) {
                throw hata;
            }
            return sonuc == null ? varsayilanDeger(metod.getReturnType()) : sonuc;
        }

        private Object varsayilanDeger(Class<?> tip) {
            if (!tip.isPrimitive() || tip == void.class) return null;
            if (tip == boolean.class) return false;
            if (tip == int.class) return 0;
            if (tip == long.class) return 0L;
            if (tip == double.class) return 0.0;
            return null;
        }
    }
}