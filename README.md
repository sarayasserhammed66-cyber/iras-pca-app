# Iris Veri Seti Üzerinde PCA ve AOP ile İzleme, Loglama ve Performans Analizi (Java)

Bu proje, Iris veri setine **Temel Bileşenler Analizi (PCA)** uygular. Uygulama sürecini **Aspect Oriented Programming (AOP)** yaklaşımıyla izler, loglar ve performans açısından analiz eder. Proje **Java 17+** ile yazılmıştır ve **harici kütüphane gerektirmez**.

**Grup Üyeleri:** Sara Yasser Hammed Helmmy - 5240505092 · (Ad Soyad - No) · (Ad Soyad - No)

## Özellikler

- Iris veri setinin yüklenmesi (`veri/iris.csv`), tanıtılması ve ön işlenmesi (Z-skoru standardizasyonu)
- PCA'nın sıfırdan gerçeklenmesi: kovaryans matrisi, Jacobi özdeğer algoritması, izdüşüm
- Sonucun otomatik doğrulanması (özdeğer denklemi, ortonormallik, iz, scikit-learn referans oranları)
- Görselleştirme (Java2D): dağılım grafiği, scree grafiği, bileşen yükleri ısı haritası
- AOP (JDK dinamik proxy + annotation) ile:
    - Metod çağrılarının zamanlaması
    - Veri doğrulama kontrolleri
    - İşlem adımlarının loglanması (konsol + dönüşümlü log dosyası)
    - Hata yönetimi
    - Performans metriklerinin toplanması (süre, bellek, çağrı ve hata sayısı)

## Proje Yapısı

```
iris-pca-aop/
├── pom.xml
├── veri/iris.csv
└── src/main/java/iris/
    ├── Main.java, AnaAkis*.java, HataGosterimi*.java
    ├── aop/       # Aspect'ler, annotation'lar, proxy fabrikası, log ve metrik
    ├── veri/      # Veri yükleme, tanıtma, ön işleme
    ├── pca/       # PCA motoru ve süreç yöneticisi
    └── gorsel/    # Grafikler
```

## Kurulum ve Çalıştırma

**Gereksinim:** JDK 17 veya üstü.

Maven ile:

```bash
mvn compile exec:java
```

Maven olmadan (Linux/macOS):

```bash
mkdir out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out iris.Main
```

Maven olmadan (Windows PowerShell):

```powershell
mkdir out
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out iris.Main
```

Çalışınca `cikti/` klasöründe grafikler ve `performans_metrikleri.csv`, `loglar/` klasöründe log dosyası oluşur.

## AOP Mimarisi

`AspectProxyFabrikasi.sar(nesne, Arayuz.class)` bir nesneyi JDK dinamik proxy ile sarar. Arayüz metodlarındaki annotation'lar **pointcut** görevi görür. Aspect'ler şu sırayla (dıştan içe) çalışır:

`HataYonetimi → Loglama → Doğrulama → Zamanlama → Metrik → asıl metod`

| Annotation | Aspect | Görev |
|---|---|---|
| `@Zamanla` | `ZamanlamaAspect` | Çağrı süresini ölçer ve loglar |
| `@Dogrula` | `DogrulamaAspect` | null, boş, NaN, dikdörtgen olmayan matris, bileşen sayısı aralığı kontrolü |
| `@Logla` | `LoglamaAspect` | Başlangıç, bitiş ve sonuç özetini kaydeder |
| `@HataYonet` | `HataYonetimiAspect` | Hatayı yakalar, loglar, sayar; `firlat` ile iletir veya yutar |
| `@MetrikTopla` | `MetrikAspect` | Süre ve bellek ölçer, özet tablo ve CSV üretir |

Aspect arayüzündeki `once`, `basarili`, `hatali` ve `sonunda` metodları sırasıyla Before, AfterReturning, AfterThrowing ve After advice karşılığıdır.

## Sonuçlar

| Bileşen | Özdeğer | Açıklanan Varyans | Kümülatif |
|---|---|---|---|
| PC1 | 2.9381 | %72.96 | %72.96 |
| PC2 | 0.9202 | %22.85 | %95.81 |
| PC3 | 0.1477 | %3.67 | %99.48 |
| PC4 | 0.0209 | %0.52 | %100.00 |

İlk iki bileşen toplam varyansın yaklaşık %95.8'ini açıklar. Setosa türü diğerlerinden net biçimde ayrışır.