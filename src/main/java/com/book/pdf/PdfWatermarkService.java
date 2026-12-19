package com.book.pdf;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.graphics.state.PDExtendedGraphicsState;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.LocalDate;

/**
 * "Social DRM" : imprime l'identité de l'acheteur en bas de chaque page du PDF téléchargé.
 * Le fichier original n'est jamais modifié : le filigrane est ajouté à la volée sur une copie.
 */
@Service
public class PdfWatermarkService {

    private static final PDType1Font FONT = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
    private static final float FONT_SIZE = 7.5f;

    public byte[] stamp(byte[] pdf, String readerName, String readerEmail) {
        String text = sanitize("Licensed to " + readerName + " <" + readerEmail + "> - " + LocalDate.now()
                + " - Heirloom Kitchen. Personal use only, do not share.");

        try (PDDocument document = Loader.loadPDF(pdf);
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PDExtendedGraphicsState transparency = new PDExtendedGraphicsState();
            transparency.setNonStrokingAlphaConstant(0.55f);

            for (PDPage page : document.getPages()) {
                PDRectangle box = page.getMediaBox();
                try (PDPageContentStream stream = new PDPageContentStream(
                        document, page, PDPageContentStream.AppendMode.APPEND, true, true)) {
                    stream.setGraphicsStateParameters(transparency);
                    stream.setNonStrokingColor(0.4f, 0.4f, 0.4f);
                    stream.beginText();
                    stream.setFont(FONT, FONT_SIZE);
                    float width = FONT.getStringWidth(text) / 1000 * FONT_SIZE;
                    stream.newLineAtOffset(Math.max(12, (box.getWidth() - width) / 2), 14);
                    stream.showText(text);
                    stream.endText();
                }
            }
            document.save(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("Impossible d'ajouter le filigrane au PDF", e);
        }
    }

    /** Les polices standard PDF ne couvrent que le jeu WinAnsi : on remplace les autres caractères. */
    static String sanitize(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        for (char c : text.toCharArray()) sb.append(c >= 32 && c < 127 ? c : '?');
        return sb.toString();
    }
}
