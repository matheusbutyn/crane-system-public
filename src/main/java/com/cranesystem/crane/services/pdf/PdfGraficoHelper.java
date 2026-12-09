package com.cranesystem.crane.services.pdf;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Area;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.imageio.ImageIO;

import com.cranesystem.crane.utils.ConversorNumericoUtils;

import javafx.embed.swing.SwingFXUtils;
import javafx.scene.image.Image;

/**
 * Utilitário especializado na geração vetorial e matricial de componentes gráficos para o PDF,
 * incluindo textos verticais em alta resolução, medidor gauge de limiar de segurança e conversão de imagens.
 */
public final class PdfGraficoHelper {

    public static final String PIXEL_TRANSPARENTE = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNkYAAAAAYAAjCB0C8AAAAASUVORK5CYII=";
    private static final Map<String, String> CACHE_TEXTO_VERTICAL = new ConcurrentHashMap<>();
    private static final Map<Image, byte[]> CACHE_PNG = Collections.synchronizedMap(new java.util.WeakHashMap<>());

    private PdfGraficoHelper() {}

    public static String gerarImagemTextoVertical(String texto, int larguraMm, int alturaMm, float fontSizePt) {
        if (texto == null || texto.isEmpty()) {
            return PIXEL_TRANSPARENTE;
        }

        String chave = texto + "_" + larguraMm + "_" + alturaMm + "_" + fontSizePt;
        String emCache = CACHE_TEXTO_VERTICAL.get(chave);
        if (emCache != null) {
            return emCache;
        }

        try {
            double dpiFactor = 300.0 / 25.4;
            int wPx = Math.max(1, (int) Math.round(larguraMm * dpiFactor));
            int hPx = Math.max(1, (int) Math.round(alturaMm * dpiFactor));

            BufferedImage img = new BufferedImage(wPx, hPx, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            float fontSizePx = fontSizePt * (300.0f / 72.0f);
            Font font = PdfFonteHelper.getFontArialNovaCond(fontSizePx);
            font = font.deriveFont(Font.BOLD, fontSizePx);
            g.setFont(font);

            FontMetrics fm = g.getFontMetrics();
            int textWidth = fm.stringWidth(texto);
            int maxTextWidth = (int) Math.round(hPx * 0.92);
            if (textWidth > maxTextWidth && textWidth > 0) {
                fontSizePx = fontSizePx * ((float) maxTextWidth / textWidth);
                font = font.deriveFont(Font.BOLD, fontSizePx);
                g.setFont(font);
                fm = g.getFontMetrics();
                textWidth = fm.stringWidth(texto);
            }

            g.translate(wPx / 2.0, hPx / 2.0);
            g.rotate(-Math.PI / 2.0);
            g.setColor(Color.BLACK);
            int yOffset = (fm.getAscent() - fm.getDescent()) / 2;
            g.drawString(texto, (float) (-textWidth / 2.0), (float) yOffset);
            g.dispose();

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(img, "png", baos);
            img.flush();
            String dataUri = "data:image/png;base64," + Base64.getEncoder().encodeToString(baos.toByteArray());
            CACHE_TEXTO_VERTICAL.put(chave, dataUri);
            return dataUri;
        } catch (Exception e) {
            return PIXEL_TRANSPARENTE;
        }
    }

    public static String gerarImagemMedidorLimiar(double limiarSeguranca) {
        int width = 500;
        int height = 320;
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        double cx = width / 2.0;
        double cy = 280.0;
        double rExt = 240.0;
        double rInt = 140.0;

        double limiarClamped = Math.max(0.0, Math.min(120.0, limiarSeguranca));

        Color corVerde = new Color(0, 168, 89);
        Color corAmarelo = new Color(255, 230, 0);
        Color corVermelho = new Color(225, 0, 0);

        double gap = 1.4;

        for (int i = 0; i < 12; i++) {
            Color cor = i < 9 ? corVerde : (i == 9 ? corAmarelo : corVermelho);

            double endAngle = 180.0 - (i + 1) * 15.0 + (gap / 2.0);
            double extent = 15.0 - gap;

            Arc2D.Double outerArc = new Arc2D.Double(cx - rExt, cy - rExt, 2 * rExt, 2 * rExt, endAngle, extent, Arc2D.PIE);
            Area blockArea = new Area(outerArc);
            Arc2D.Double innerArc = new Arc2D.Double(cx - rInt, cy - rInt, 2 * rInt, 2 * rInt, endAngle - 1.0, extent + 2.0, Arc2D.PIE);
            blockArea.subtract(new Area(innerArc));

            g.setColor(cor);
            g.fill(blockArea);
        }

        double angPonteiroGraus = 180.0 - ((limiarClamped / 120.0) * 180.0);
        double rad = Math.toRadians(angPonteiroGraus);
        double radPerp = rad + (Math.PI / 2.0);

        double rPonta = rExt - 16.0;
        double rBase = 46.0;
        double largBase = 4.0;

        double pontaX = cx + rPonta * Math.cos(rad);
        double pontaY = cy - rPonta * Math.sin(rad);

        double base1X = cx + rBase * Math.cos(rad) + largBase * Math.cos(radPerp);
        double base1Y = cy - rBase * Math.sin(rad) - largBase * Math.sin(radPerp);

        double base2X = cx + rBase * Math.cos(rad) - largBase * Math.cos(radPerp);
        double base2Y = cy - rBase * Math.sin(rad) + largBase * Math.sin(radPerp);

        Path2D.Double needle = new Path2D.Double();
        needle.moveTo(pontaX, pontaY);
        needle.lineTo(base1X, base1Y);
        needle.lineTo(base2X, base2Y);
        needle.closePath();

        g.setColor(Color.BLACK);
        g.fill(needle);

        double lineStart = 55.0;
        double lineEnd = rPonta - 16.0;
        double lx1 = cx + lineStart * Math.cos(rad);
        double ly1 = cy - lineStart * Math.sin(rad);
        double lx2 = cx + lineEnd * Math.cos(rad);
        double ly2 = cy - lineEnd * Math.sin(rad);

        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(1.2f));
        g.draw(new Line2D.Double(lx1, ly1, lx2, ly2));

        String texto = ConversorNumericoUtils.formatarDoubleParaBr(limiarSeguranca) + "%";
        Font font = new Font("Arial", Font.BOLD, 36);
        g.setFont(font);
        g.setColor(Color.BLACK);
        FontMetrics fm = g.getFontMetrics();
        int tw = fm.stringWidth(texto);
        g.drawString(texto, (float)(cx - tw / 2.0), (float)(cy - 8));

        g.dispose();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            ImageIO.write(img, "png", baos);
            img.flush();
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(baos.toByteArray());
        } catch (Exception e) {
            return PIXEL_TRANSPARENTE;
        }
    }

    public static byte[] converterImagemParaPngBytes(Image fxImage) {
        if (fxImage == null) return null;
        byte[] emCache = CACHE_PNG.get(fxImage);
        if (emCache != null) return emCache;

        try {
            BufferedImage bImage = SwingFXUtils.fromFXImage(fxImage, null);
            if (bImage == null) return null;

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(bImage, "png", baos);
            bImage.flush();
            byte[] bytes = baos.toByteArray();
            CACHE_PNG.put(fxImage, bytes);
            return bytes;
        } catch (Exception e) {
            System.err.println("Erro ao converter imagem FX para PNG: " + e.getMessage());
            return null;
        }
    }

    public static byte[] converterImagemAssinaturaParaPngBytes(Image fxImage) {
        if (fxImage == null) return null;
        try {
            BufferedImage src = SwingFXUtils.fromFXImage(fxImage, null);
            if (src == null) return null;

            int w = src.getWidth();
            int h = src.getHeight();
            int minX = w, minY = h, maxX = -1, maxY = -1;

            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    int argb = src.getRGB(x, y);
                    int a = (argb >>> 24) & 0xFF;
                    int r = (argb >>> 16) & 0xFF;
                    int g = (argb >>> 8) & 0xFF;
                    int b = argb & 0xFF;
                    if (a > 25 && (r < 245 || g < 245 || b < 245)) {
                        if (x < minX) minX = x;
                        if (x > maxX) maxX = x;
                        if (y < minY) minY = y;
                        if (y > maxY) maxY = y;
                    }
                }
            }

            if (maxX < minX || maxY < minY) {
                return converterImagemParaPngBytes(fxImage);
            }

            int cropW = maxX - minX + 1;
            int cropH = maxY - minY + 1;

            int[] inkPerRow = new int[cropH];
            long totalInk = 0;
            for (int y = minY; y <= maxY; y++) {
                int rowCount = 0;
                for (int x = minX; x <= maxX; x++) {
                    int argb = src.getRGB(x, y);
                    int a = (argb >>> 24) & 0xFF;
                    int r = (argb >>> 16) & 0xFF;
                    int g = (argb >>> 8) & 0xFF;
                    int b = argb & 0xFF;
                    if (a > 25 && (r < 245 || g < 245 || b < 245)) {
                        rowCount++;
                    }
                }
                inkPerRow[y - minY] = rowCount;
                totalInk += rowCount;
            }

            int y90Offset = cropH - 1;
            long acum = 0;
            long limiar90 = (long) (totalInk * 0.90);
            for (int i = 0; i < cropH; i++) {
                acum += inkPerRow[i];
                if (acum >= limiar90) {
                    y90Offset = i;
                    break;
                }
            }

            int canvasW = 620;
            int canvasH = 230;
            double targetArea = 450.0 * 195.0;

            double scaleByArea = Math.sqrt(targetArea / ((double) cropW * cropH));
            double scaleByBounds = Math.min((double) canvasW / cropW, (double) canvasH / cropH);
            double scale = Math.min(scaleByArea, scaleByBounds);

            int drawW = Math.max(1, (int) Math.round(cropW * scale));
            int drawH = Math.max(1, (int) Math.round(cropH * scale));
            int drawX = (canvasW - drawW) / 2;

            int baselineY = canvasH - 30;
            int scaledY90 = (int) Math.round(y90Offset * scale);
            int drawY = Math.max(0, Math.min(canvasH - drawH, baselineY - scaledY90));

            BufferedImage out = new BufferedImage(canvasW, canvasH, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = out.createGraphics();
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2d.drawImage(src, drawX, drawY, drawX + drawW, drawY + drawH,
                    minX, minY, maxX + 1, maxY + 1, null);
            g2d.dispose();

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(out, "png", baos);
            out.flush();
            src.flush();
            return baos.toByteArray();
        } catch (Exception e) {
            return converterImagemParaPngBytes(fxImage);
        }
    }

    public static byte[] converterImagemGuindasteParaPngBytes(Image fxImage) {
        if (fxImage == null) return null;
        try {
            BufferedImage src = SwingFXUtils.fromFXImage(fxImage, null);
            if (src == null) return null;

            int w = src.getWidth();
            int h = src.getHeight();
            BufferedImage cleanSrc = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            int minX = w, minY = h, maxX = -1, maxY = -1;
            int marginIgnore = (w > 20 && h > 20) ? 2 : 0;

            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    int argb = src.getRGB(x, y);
                    int a = (argb >>> 24) & 0xFF;
                    int r = (argb >>> 16) & 0xFF;
                    int g = (argb >>> 8) & 0xFF;
                    int b = argb & 0xFF;
                    boolean bordaExterna = (x < marginIgnore || x >= w - marginIgnore || y < marginIgnore || y >= h - marginIgnore);
                    if (bordaExterna || a <= 25 || (r >= 242 && g >= 242 && b >= 242)) {
                        cleanSrc.setRGB(x, y, 0xFFFFFFFF);
                    } else {
                        if (a < 255) {
                            r = (r * a + 255 * (255 - a)) / 255;
                            g = (g * a + 255 * (255 - a)) / 255;
                            b = (b * a + 255 * (255 - a)) / 255;
                        }
                        cleanSrc.setRGB(x, y, (0xFF << 24) | (r << 16) | (g << 8) | b);
                        if (r < 235 || g < 235 || b < 235) {
                            if (x < minX) minX = x;
                            if (x > maxX) maxX = x;
                            if (y < minY) minY = y;
                            if (y > maxY) maxY = y;
                        }
                    }
                }
            }

            if (maxX < minX || maxY < minY) {
                return converterImagemParaPngBytes(fxImage);
            }

            int cropW = maxX - minX + 1;
            int cropH = maxY - minY + 1;

            int canvasW = 880;
            int canvasH = 420;
            double scale = Math.min((canvasW * 0.94) / cropW, (canvasH * 0.94) / cropH);

            int drawW = Math.max(1, (int) Math.round(cropW * scale));
            int drawH = Math.max(1, (int) Math.round(cropH * scale));
            int drawX = (canvasW - drawW) / 2;
            int drawY = (canvasH - drawH) / 2;

            BufferedImage out = new BufferedImage(canvasW, canvasH, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = out.createGraphics();
            g2d.setColor(Color.WHITE);
            g2d.fillRect(0, 0, canvasW, canvasH);
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2d.drawImage(cleanSrc, drawX, drawY, drawX + drawW, drawY + drawH,
                    minX, minY, maxX + 1, maxY + 1, null);
            g2d.dispose();

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(out, "png", baos);
            out.flush();
            cleanSrc.flush();
            src.flush();
            return baos.toByteArray();
        } catch (Exception e) {
            return converterImagemParaPngBytes(fxImage);
        }
    }
}

