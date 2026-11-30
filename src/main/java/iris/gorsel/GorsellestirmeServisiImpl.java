package iris.gorsel;

import iris.aop.IslemHatasi;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Locale;
import java.util.Map;

/** Java2D (JDK'nın kendi çizim kütüphanesi) ile grafik çizimi; harici kütüphane gerekmez. */
public class GorsellestirmeServisiImpl implements GorsellestirmeServisi {
    public static final String CIKTI_DIZINI = "cikti";
    private static final Map<String, Color> RENKLER = Map.of(
            "setosa", new Color(228, 26, 28),
            "versicolor", new Color(55, 126, 184),
            "virginica", new Color(77, 175, 74));

    private static Graphics2D cizici(BufferedImage img) {
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, img.getWidth(), img.getHeight());
        return g;
    }

    private static String kaydet(BufferedImage img, String ad) {
        try {
            new File(CIKTI_DIZINI).mkdirs();
            File f = new File(CIKTI_DIZINI, ad);
            ImageIO.write(img, "png", f);
            return f.getPath();
        } catch (IOException e) {
            throw new IslemHatasi("Grafik kaydedilemedi: " + e.getMessage(), e);
        }
    }

    private static void ortala(Graphics2D g, String metin, int merkezX, int y) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(metin, merkezX - fm.stringWidth(metin) / 2, y);
    }

    @Override
    public String dagilimGrafigi(double[][] z, String[] etiketler, double[] oranlar) {
        if (z[0].length < 2) throw new IslemHatasi("Dağılım grafiği için en az 2 bileşen gerekir.");
        int W = 900, H = 700, sol = 90, sag = 40, ust = 70, alt = 80;
        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = cizici(img);

        double minX = Double.MAX_VALUE, maxX = -Double.MAX_VALUE, minY = Double.MAX_VALUE, maxY = -Double.MAX_VALUE;
        for (double[] r : z) {
            minX = Math.min(minX, r[0]); maxX = Math.max(maxX, r[0]);
            minY = Math.min(minY, r[1]); maxY = Math.max(maxY, r[1]);
        }
        double px = (maxX - minX) * 0.06, py = (maxY - minY) * 0.06;
        minX -= px; maxX += px; minY -= py; maxY += py;
        int pw = W - sol - sag, ph = H - ust - alt;

        g.setFont(new Font("SansSerif", Font.PLAIN, 13));
        for (int i = 0; i <= 6; i++) {
            double vx = minX + (maxX - minX) * i / 6, vy = minY + (maxY - minY) * i / 6;
            int xx = sol + (int) (pw * i / 6.0), yy = H - alt - (int) (ph * i / 6.0);
            g.setColor(new Color(225, 225, 225));
            g.drawLine(xx, ust, xx, H - alt);
            g.drawLine(sol, yy, W - sag, yy);
            g.setColor(Color.DARK_GRAY);
            ortala(g, String.format(Locale.ROOT, "%.1f", vx), xx, H - alt + 20);
            g.drawString(String.format(Locale.ROOT, "%.1f", vy), sol - 40, yy + 5);
        }
        g.setColor(Color.BLACK);
        g.setStroke(new BasicStroke(1.5f));
        g.drawRect(sol, ust, pw, ph);

        for (int i = 0; i < z.length; i++) {
            int xx = sol + (int) ((z[i][0] - minX) / (maxX - minX) * pw);
            int yy = H - alt - (int) ((z[i][1] - minY) / (maxY - minY) * ph);
            Color c = RENKLER.getOrDefault(etiketler[i], Color.GRAY);
            g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 200));
            g.fillOval(xx - 5, yy - 5, 10, 10);
            g.setColor(Color.BLACK);
            g.setStroke(new BasicStroke(0.8f));
            g.drawOval(xx - 5, yy - 5, 10, 10);
        }

        g.setFont(new Font("SansSerif", Font.BOLD, 18));
        ortala(g, "Iris Veri Seti - PCA (2 Bileşen)", W / 2, 40);
        g.setFont(new Font("SansSerif", Font.PLAIN, 15));
        ortala(g, String.format(Locale.ROOT, "PC1 (%%%.1f varyans)", oranlar[0] * 100), sol + pw / 2, H - 25);
        g.translate(25, ust + ph / 2);
        g.rotate(-Math.PI / 2);
        ortala(g, String.format(Locale.ROOT, "PC2 (%%%.1f varyans)", oranlar[1] * 100), 0, 0);
        g.rotate(Math.PI / 2);
        g.translate(-25, -(ust + ph / 2));

        int ly = ust + 15;
        g.setFont(new Font("SansSerif", Font.PLAIN, 14));
        for (String tur : new String[]{"setosa", "versicolor", "virginica"}) {
            g.setColor(RENKLER.get(tur));
            g.fillOval(sol + pw / 3, ly - 10, 12, 12);
            g.setColor(Color.BLACK);
            g.drawString(tur, sol + pw / 3 + 20, ly);
            ly += 22;
        }
        g.dispose();
        return kaydet(img, "pca_dagilim.png");
    }

    @Override
    public String varyansGrafigi(double[] oranlar) {
        int W = 800, H = 600, sol = 80, sag = 40, ust = 70, alt = 80;
        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = cizici(img);
        int pw = W - sol - sag, ph = H - ust - alt, n = oranlar.length;

        g.setFont(new Font("SansSerif", Font.PLAIN, 13));
        for (int i = 0; i <= 5; i++) {
            int yy = H - alt - ph * i / 5;
            g.setColor(new Color(225, 225, 225));
            g.drawLine(sol, yy, W - sag, yy);
            g.setColor(Color.DARK_GRAY);
            g.drawString((i * 20) + "%", sol - 45, yy + 5);
        }
        g.setColor(Color.BLACK);
        g.drawRect(sol, ust, pw, ph);

        int genislik = pw / n;
        int oncekiX = 0, oncekiY = 0;
        double kum = 0;
        for (int i = 0; i < n; i++) {
            int bx = sol + i * genislik + genislik / 4, bw = genislik / 2;
            int bh = (int) (ph * oranlar[i]);
            g.setColor(new Color(55, 126, 184));
            g.fillRect(bx, H - alt - bh, bw, bh);
            g.setColor(Color.BLACK);
            g.setFont(new Font("SansSerif", Font.PLAIN, 13));
            ortala(g, String.format(Locale.ROOT, "%%%.1f", oranlar[i] * 100), bx + bw / 2, H - alt - bh - 8);
            ortala(g, "PC" + (i + 1), bx + bw / 2, H - alt + 22);

            kum += oranlar[i];
            int cx = bx + bw / 2, cy = H - alt - (int) (ph * kum);
            g.setColor(new Color(228, 26, 28));
            g.setStroke(new BasicStroke(2f));
            if (i > 0) g.drawLine(oncekiX, oncekiY, cx, cy);
            g.fillOval(cx - 5, cy - 5, 10, 10);
            oncekiX = cx;
            oncekiY = cy;
        }
        g.setColor(Color.BLACK);
        g.setFont(new Font("SansSerif", Font.BOLD, 18));
        ortala(g, "Scree Grafiği - Açıklanan Varyans", W / 2, 40);
        g.setFont(new Font("SansSerif", Font.PLAIN, 14));
        g.setColor(new Color(55, 126, 184));
        g.fillRect(sol + 20, ust + 12, 14, 14);
        g.setColor(Color.BLACK);
        g.drawString("Bileşen varyansı", sol + 40, ust + 24);
        g.setColor(new Color(228, 26, 28));
        g.fillOval(sol + 20, ust + 36, 12, 12);
        g.setColor(Color.BLACK);
        g.drawString("Kümülatif varyans", sol + 40, ust + 47);
        ortala(g, "Temel Bileşen", sol + pw / 2, H - 25);
        g.dispose();
        return kaydet(img, "pca_varyans.png");
    }

    @Override
    public String yukGrafigi(double[][] w, String[] ozellikAdlari) {
        int p = w.length, k = w[0].length;
        int hucreW = 150, hucreH = 70, sol = 110, ust = 90, alt = 40, sag = 30;
        int W = sol + hucreW * p + sag, H = ust + hucreH * k + alt;
        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = cizici(img);

        g.setColor(Color.BLACK);
        g.setFont(new Font("SansSerif", Font.BOLD, 18));
        ortala(g, "Bileşen Yükleri (Özvektör Katsayıları)", W / 2, 32);
        for (int j = 0; j < p; j++) {
            g.setFont(new Font("SansSerif", Font.PLAIN, 12));
            String ad = ozellikAdlari[j].replace(" (cm)", "");
            String[] kelimeler = ad.split(" ");
            String satir1 = kelimeler.length > 1 ? kelimeler[0] + " " + kelimeler[1] : ad;
            String satir2 = kelimeler.length > 2 ? kelimeler[2] : "";
            ortala(g, satir1, sol + j * hucreW + hucreW / 2, ust - 28);
            ortala(g, satir2, sol + j * hucreW + hucreW / 2, ust - 12);
        }
        for (int c = 0; c < k; c++) {
            g.setColor(Color.BLACK);
            g.setFont(new Font("SansSerif", Font.BOLD, 15));
            g.drawString("PC" + (c + 1), 40, ust + c * hucreH + hucreH / 2 + 5);
            for (int j = 0; j < p; j++) {
                double v = Math.max(-1, Math.min(1, w[j][c]));
                int guc = (int) (255 - Math.abs(v) * 175);
                g.setColor(v >= 0 ? new Color(255, guc, guc) : new Color(guc, guc, 255));
                g.fillRect(sol + j * hucreW, ust + c * hucreH, hucreW, hucreH);
                g.setColor(Color.WHITE);
                g.drawRect(sol + j * hucreW, ust + c * hucreH, hucreW, hucreH);
                g.setColor(Color.BLACK);
                g.setFont(new Font("SansSerif", Font.PLAIN, 16));
                ortala(g, String.format(Locale.ROOT, "%.2f", w[j][c]),
                        sol + j * hucreW + hucreW / 2, ust + c * hucreH + hucreH / 2 + 6);
            }
        }
        g.dispose();
        return kaydet(img, "pca_yukler.png");
    }
}