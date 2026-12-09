package com.cranesystem.crane.services.pdf;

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
        File libSansRegular = PdfFonteHelper.obterArquivoFonte("LiberationSans-Regular.ttf");
        if (libSansRegular != null && libSansRegular.exists()) {
            builder.useFont(libSansRegular, "Liberation Sans", 400, PdfRendererBuilder.FontStyle.NORMAL, true);
            builder.useFont(libSansRegular, "Arial", 400, PdfRendererBuilder.FontStyle.NORMAL, true);
            builder.useFont(libSansRegular, "Bahnschrift", 400, PdfRendererBuilder.FontStyle.NORMAL, true);
        }

        File libSansBold = PdfFonteHelper.obterArquivoFonte("LiberationSans-Bold.ttf");
        if (libSansBold != null && libSansBold.exists()) {
            builder.useFont(libSansBold, "Liberation Sans", 700, PdfRendererBuilder.FontStyle.NORMAL, true);
            builder.useFont(libSansBold, "Arial", 700, PdfRendererBuilder.FontStyle.NORMAL, true);
            builder.useFont(libSansBold, "Bahnschrift", 700, PdfRendererBuilder.FontStyle.NORMAL, true);
        }

        File libNarrowRegular = PdfFonteHelper.obterArquivoFonte("LiberationSansNarrow-Regular.ttf");
        if (libNarrowRegular != null && libNarrowRegular.exists()) {
            builder.useFont(libNarrowRegular, "Liberation Sans Narrow", 400, PdfRendererBuilder.FontStyle.NORMAL, true);
            builder.useFont(libNarrowRegular, "Arial Nova Condensed Light", 400, PdfRendererBuilder.FontStyle.NORMAL, true);
            builder.useFont(libNarrowRegular, "Arial Nova Cond Light", 400, PdfRendererBuilder.FontStyle.NORMAL, true);
            builder.useFont(libNarrowRegular, "Arial Narrow", 400, PdfRendererBuilder.FontStyle.NORMAL, true);
        }

        File libNarrowBold = PdfFonteHelper.obterArquivoFonte("LiberationSansNarrow-Bold.ttf");
        if (libNarrowBold != null && libNarrowBold.exists()) {
            builder.useFont(libNarrowBold, "Liberation Sans Narrow", 700, PdfRendererBuilder.FontStyle.NORMAL, true);
            builder.useFont(libNarrowBold, "Arial Nova Condensed Light", 700, PdfRendererBuilder.FontStyle.NORMAL, true);
            builder.useFont(libNarrowBold, "Arial Nova Cond Light", 700, PdfRendererBuilder.FontStyle.NORMAL, true);
            builder.useFont(libNarrowBold, "Arial Narrow", 700, PdfRendererBuilder.FontStyle.NORMAL, true);
        }
    }
}
