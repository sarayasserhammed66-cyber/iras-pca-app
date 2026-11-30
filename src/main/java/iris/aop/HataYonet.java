package iris.aop;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Hata yönetimi aspect'i için pointcut.
 * firlat=true  : hata loglanır ve yukarı iletilir (IslemHatasi / VeriDogrulamaHatasi)
 * firlat=false : hata loglanır ve yutulur, metod null (veya 0/false) döner
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface HataYonet {
    boolean firlat() default true;
}