package com.moove.crane.services.pdf;

import java.awt.Font;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import com.moove.crane.utils.GerenciadorArquivosUtils;

/**
 * Utilitário especializado em localização, extração e registro de fontes de sistema e embutidas
 * para uso na renderização de PDFs pelo OpenHtmlToPdf.
 */
public final class PdfFonteHelper {

    static {
        try {
            Path pastaCache = GerenciadorArquivosUtils.CAMINHO_BASE.resolve("temp");
            if (!Files.exists(pastaCache)) {
                Files.createDirectories(pastaCache);
            }
            System.setProperty("pdfbox.fontcache", pastaCache.toString());
        } catch (Throwable ignored) {
            try {
                System.setProperty("pdfbox.fontcache", System.getProperty("java.io.tmpdir"));
            } catch (Throwable ignored2) {}
        }
    }

    private PdfFonteHelper() {}

    public static File getWindowsFontsDir() {
        String sysRoot = System.getenv("SystemRoot");
        if (sysRoot == null || sysRoot.trim().isEmpty()) {
            sysRoot = System.getenv("windir");
        }
        if (sysRoot != null && !sysRoot.trim().isEmpty()) {
            File fonts = new File(sysRoot, "Fonts");
            if (fonts.isDirectory()) {
                return fonts;
            }
        }
        for (String drive : new String[]{"C", "D", "E", "F"}) {
            File fonts = new File(drive + ":/Windows/Fonts");
            if (fonts.isDirectory()) {
                return fonts;
            }
        }
        return null;
    }

    public static File getUserFontsDir() {
        String localAppData = System.getenv("LOCALAPPDATA");
        if (localAppData != null && !localAppData.trim().isEmpty()) {
            File fonts = new File(localAppData, "Microsoft/Windows/Fonts");
            if (fonts.isDirectory()) {
                return fonts;
            }
        }
        String userHome = System.getProperty("user.home");
        if (userHome != null) {
            File fonts = new File(userHome, "AppData/Local/Microsoft/Windows/Fonts");
            if (fonts.isDirectory()) {
                return fonts;
            }
        }
        return null;
    }

    public static File getSystemFontFile(String fileName) {
        File winFonts = getWindowsFontsDir();
        if (winFonts != null) {
            File f = new File(winFonts, fileName);
            if (f.exists()) return f;
            File fUpper = new File(winFonts, fileName.toUpperCase());
            if (fUpper.exists()) return fUpper;
            File fLower = new File(winFonts, fileName.toLowerCase());
            if (fLower.exists()) return fLower;
        }
        File userFonts = getUserFontsDir();
        if (userFonts != null) {
            File f = new File(userFonts, fileName);
            if (f.exists()) return f;
            File fLower = new File(userFonts, fileName.toLowerCase());
            if (fLower.exists()) return fLower;
        }
        return null;
    }

    public static File obterArquivoFonte(String nomeArquivoFonte) {
        File fonteSistema = getSystemFontFile(nomeArquivoFonte);
        if (fonteSistema != null && fonteSistema.exists()) {
            return fonteSistema;
        }

        try (InputStream in = PdfFonteHelper.class.getResourceAsStream("/templates/pdf/assets/fonts/" + nomeArquivoFonte)) {
            if (in == null) {
                return null;
            }
            File tempFont = File.createTempFile("font_" + nomeArquivoFonte, ".ttf");
            tempFont.deleteOnExit();
            Files.copy(in, tempFont.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return tempFont;
        } catch (Exception e) {
            return null;
        }
    }

    public static Font getFontArialNovaCond(float fontSizePt) {
        String[] possiveisNomes = {
            "arial-nova-cond-light.ttf",
            "ArialNovaCond-Light.ttf",
            "arial-nova-cond.ttf",
            "ArialNovaCond.ttf",
            "ArialNova-Light.ttf",
            "arial.ttf"
        };

        for (String nomeFonte : possiveisNomes) {
            File arquivo = obterArquivoFonte(nomeFonte);
            if (arquivo != null && arquivo.exists()) {
                try {
                    Font baseFont = Font.createFont(Font.TRUETYPE_FONT, arquivo);
                    return baseFont.deriveFont(fontSizePt);
                } catch (Exception ignored) {
                }
            }
        }

        return new Font("Arial", Font.PLAIN, Math.round(fontSizePt));
    }
}
