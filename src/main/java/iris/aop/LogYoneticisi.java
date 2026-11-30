package iris.aop;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.FileHandler;
import java.util.logging.Formatter;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import java.util.logging.StreamHandler;

/**
 * Log yönetimi: hem konsola (INFO ve üstü) hem dosyaya (tüm seviyeler) yazar.
 * Dosya dönüşümlüdür (rotating): 1 MB dolunca yeni dosyaya geçer, en fazla 3 dosya tutulur.
 */
public final class LogYoneticisi {
    public static final String LOG_DIZINI = "loglar";
    private static final Logger LOGGER = Logger.getLogger("AOP");
    private static final DateTimeFormatter ZAMAN = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    static {
        kur();
    }

    private LogYoneticisi() {
    }

    public static Logger logger() {
        return LOGGER;
    }

    private static String seviyeAdi(Level seviye) {
        if (seviye == Level.SEVERE) return "HATA    ";
        if (seviye == Level.WARNING) return "UYARI   ";
        if (seviye == Level.INFO) return "BİLGİ   ";
        return "DEBUG   ";
    }

    private static void kur() {
        LOGGER.setUseParentHandlers(false);
        LOGGER.setLevel(Level.ALL);

        Formatter bicim = new Formatter() {
            @Override
            public String format(LogRecord kayit) {
                StringBuilder sb = new StringBuilder();
                sb.append(LocalDateTime.now().format(ZAMAN)).append(" | ")
                        .append(seviyeAdi(kayit.getLevel())).append("| ")
                        .append(formatMessage(kayit)).append(System.lineSeparator());
                if (kayit.getThrown() != null) {
                    StringWriter sw = new StringWriter();
                    kayit.getThrown().printStackTrace(new PrintWriter(sw));
                    sb.append(sw);
                }
                return sb.toString();
            }
        };

        try {
            Files.createDirectories(Path.of(LOG_DIZINI));
            FileHandler dosya = new FileHandler(LOG_DIZINI + "/pca_uygulama_%g.log", 1_000_000, 3, true);
            dosya.setEncoding("UTF-8");
            dosya.setFormatter(bicim);
            dosya.setLevel(Level.ALL);
            LOGGER.addHandler(dosya);
        } catch (IOException e) {
            System.err.println("Log dosyası açılamadı: " + e.getMessage());
        }

        PrintStream cikis = new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8);
        StreamHandler konsol = new StreamHandler(cikis, bicim) {
            @Override
            public synchronized void publish(LogRecord kayit) {
                super.publish(kayit);
                flush();
            }
        };
        konsol.setLevel(Level.INFO);
        LOGGER.addHandler(konsol);
    }
}