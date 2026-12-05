package com.moove.crane.services.pdf;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.net.URL;
import java.nio.file.Files;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import com.openhtmltopdf.util.XRLog;

/**
 * Renderizador OpenHTMLtoPDF responsável exclusivamente por converter o HTML final
 * do plano de rigging em arquivo PDF, configurando fontes e cache de renderização.
 */
public final class PdfRenderizadorHtml {

    static {
        desativarLogsOpenHtmlToPdf();
    }

    private PdfRenderizadorHtml() {}

    public static void desativarLogsOpenHtmlToPdf() {
        try {
            XRLog.setLoggingEnabled(false);
            for (String loggerName : XRLog.listRegisteredLoggers()) {
                XRLog.setLevel(loggerName, Level.OFF);
            }
            Logger.getLogger("com.openhtmltopdf").setLevel(Level.OFF);
            Logger.getLogger("com.openhtmltopdf.load").setLevel(Level.OFF);
            Logger.getLogger("com.openhtmltopdf.css-parse").setLevel(Level.OFF);
            Logger.getLogger("com.openhtmltopdf.match").setLevel(Level.OFF);
            Logger.getLogger("com.openhtmltopdf.general").setLevel(Level.OFF);
            Logger.getLogger("com.openhtmltopdf.init").setLevel(Level.OFF);
            Logger.getLogger("com.openhtmltopdf.render").setLevel(Level.OFF);
            Logger.getLogger("com.openhtmltopdf.layout").setLevel(Level.OFF);
        } catch (Throwable ignored) {}
    }

    public static void renderizarHtmlParaArquivo(String htmlFinal, File arquivoFinalPdf) throws Exception {
        if (arquivoFinalPdf.getParentFile() != null) {
            Files.createDirectories(arquivoFinalPdf.getParentFile().toPath());
        }

        try (OutputStream os = new BufferedOutputStream(new FileOutputStream(arquivoFinalPdf))) {
            desativarLogsOpenHtmlToPdf();

            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            URL baseUrl = PdfRenderizadorHtml.class.getResource("/templates/pdf/");
            builder.withHtmlContent(htmlFinal, baseUrl != null ? baseUrl.toExternalForm() : null);

            registrarFontes(builder);

            builder.toStream(os);
            builder.run();
        }
    }

    private static void registrarFontes(PdfRendererBuilder builder) {
        File arialTtf = PdfFonteHelper.getSystemFontFile("arial.ttf");
        if (arialTtf != null && arialTtf.exists()) {
            builder.useFont(arialTtf, "Arial");
        }
        File arialBdTtf = PdfFonteHelper.getSystemFontFile("arialbd.ttf");
        if (arialBdTtf != null && arialBdTtf.exists()) {
            builder.useFont(arialBdTtf, "Arial", 700, PdfRendererBuilder.FontStyle.NORMAL, true);
        }

        File fontNovaBold = PdfFonteHelper.obterArquivoFonte("arial-narrow-bold.ttf");
        if (fontNovaBold == null || !fontNovaBold.exists()) {
            fontNovaBold = PdfFonteHelper.getSystemFontFile("ARIALNB.TTF");
        }
        if (fontNovaBold == null || !fontNovaBold.exists()) {
            fontNovaBold = arialBdTtf;
        }

        File fontNova = PdfFonteHelper.obterArquivoFonte("arial-nova-cond-light.ttf");
        if (fontNova == null || !fontNova.exists()) {
            fontNova = PdfFonteHelper.getSystemFontFile("ARIALN.TTF");
        }
        if (fontNova != null && fontNova.exists()) {
            builder.useFont(fontNova, "Arial Nova Condensed Light", 400, PdfRendererBuilder.FontStyle.NORMAL, true);
            builder.useFont(fontNova, "Arial Nova Cond Light", 400, PdfRendererBuilder.FontStyle.NORMAL, true);
            builder.useFont(fontNova, "Arial Narrow", 400, PdfRendererBuilder.FontStyle.NORMAL, true);

            if (fontNovaBold != null && fontNovaBold.exists()) {
                builder.useFont(fontNovaBold, "Arial Nova Condensed Light", 700, PdfRendererBuilder.FontStyle.NORMAL, true);
                builder.useFont(fontNovaBold, "Arial Nova Cond Light", 700, PdfRendererBuilder.FontStyle.NORMAL, true);
                builder.useFont(fontNovaBold, "Arial Narrow", 700, PdfRendererBuilder.FontStyle.NORMAL, true);
            }
        }

        File fontNovaItalic = PdfFonteHelper.getSystemFontFile("ARIALNI.TTF");
        if (fontNovaItalic != null && fontNovaItalic.exists()) {
            builder.useFont(fontNovaItalic, "Arial Nova Condensed Light", 400, PdfRendererBuilder.FontStyle.ITALIC, true);
            builder.useFont(fontNovaItalic, "Arial Nova Cond Light", 400, PdfRendererBuilder.FontStyle.ITALIC, true);
            builder.useFont(fontNovaItalic, "Arial Narrow", 400, PdfRendererBuilder.FontStyle.ITALIC, true);
        }

        File fontNovaBoldItalic = PdfFonteHelper.getSystemFontFile("ARIALNBI.TTF");
        if (fontNovaBoldItalic != null && fontNovaBoldItalic.exists()) {
            builder.useFont(fontNovaBoldItalic, "Arial Nova Condensed Light", 700, PdfRendererBuilder.FontStyle.ITALIC, true);
            builder.useFont(fontNovaBoldItalic, "Arial Nova Cond Light", 700, PdfRendererBuilder.FontStyle.ITALIC, true);
            builder.useFont(fontNovaBoldItalic, "Arial Narrow", 700, PdfRendererBuilder.FontStyle.ITALIC, true);
        }

        File fontBahn = PdfFonteHelper.obterArquivoFonte("bahnschrift.ttf");
        if (fontBahn == null || !fontBahn.exists()) {
            fontBahn = PdfFonteHelper.getSystemFontFile("bahnschrift.ttf");
        }
        if (fontBahn != null && fontBahn.exists()) {
            builder.useFont(fontBahn, "Bahnschrift");
            builder.useFont(fontBahn, "Bahnschrift", 700, PdfRendererBuilder.FontStyle.NORMAL, true);
        }
    }
}
