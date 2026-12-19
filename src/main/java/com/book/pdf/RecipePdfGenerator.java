package com.book.pdf;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.springframework.stereotype.Component;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Génère un PDF de recette mis en page (couverture + ingrédients + étapes) avec Apache PDFBox.
 * Utilisé pour les cookbooks de démonstration.
 */
@Component
public class RecipePdfGenerator {

    public record Recipe(String title, String author, String description, byte[] coverImage,
                         List<String> ingredients, List<String> steps) {}

    private static final PDRectangle PAGE = PDRectangle.A4;
    private static final float MARGIN = 56;
    private static final PDType1Font SERIF_BOLD = new PDType1Font(Standard14Fonts.FontName.TIMES_BOLD);
    private static final PDType1Font SERIF = new PDType1Font(Standard14Fonts.FontName.TIMES_ROMAN);
    private static final PDType1Font SANS = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
    private static final PDType1Font SANS_BOLD = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
    private static final Color TERRACOTTA = new Color(168, 50, 30);
    private static final Color INK = new Color(43, 36, 32);
    private static final Color CREAM = new Color(246, 241, 234);

    public byte[] generate(Recipe recipe) {
        try (PDDocument doc = new PDDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            writeCoverPage(doc, recipe);
            writeContentPages(doc, recipe);
            doc.save(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("Génération du PDF impossible", e);
        }
    }

    private void writeCoverPage(PDDocument doc, Recipe recipe) throws IOException {
        PDPage page = new PDPage(PAGE);
        doc.addPage(page);
        float w = PAGE.getWidth(), h = PAGE.getHeight();
        try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
            fill(cs, CREAM, 0, 0, w, h);
            if (recipe.coverImage() != null) {
                PDImageXObject img = PDImageXObject.createFromByteArray(doc, recipe.coverImage(), "cover");
                float imgH = h * 0.58f;
                float scale = Math.max(w / img.getWidth(), imgH / img.getHeight());
                // Image recadrée en haut de page (zone de découpe)
                cs.saveGraphicsState();
                cs.addRect(0, h - imgH, w, imgH);
                cs.clip();
                float dw = img.getWidth() * scale, dh = img.getHeight() * scale;
                cs.drawImage(img, (w - dw) / 2, h - imgH - (dh - imgH) / 2, dw, dh);
                cs.restoreGraphicsState();
            }
            fill(cs, TERRACOTTA, MARGIN, h * 0.40f, 60, 4);
            float y = h * 0.40f - 40;
            for (String line : wrap(recipe.title(), SERIF_BOLD, 34, w - 2 * MARGIN)) {
                text(cs, SERIF_BOLD, 34, INK, MARGIN, y, line);
                y -= 40;
            }
            text(cs, SANS_BOLD, 11, TERRACOTTA, MARGIN, y - 4, sanitize("BY " + recipe.author().toUpperCase()));
            y -= 36;
            for (String line : wrap(recipe.description(), SERIF, 13, w - 2 * MARGIN)) {
                text(cs, SERIF, 13, INK, MARGIN, y, line);
                y -= 18;
            }
            text(cs, SANS, 9, new Color(124, 112, 104), MARGIN, 40, "Heirloom Kitchen - Moroccan recipes in Darija");
        }
    }

    private void writeContentPages(PDDocument doc, Recipe recipe) throws IOException {
        Writer writer = new Writer(doc);
        writer.heading("Lmkawnat (Ingredients)");
        for (String ingredient : recipe.ingredients()) writer.bullet(ingredient);
        writer.space(18);
        writer.heading("Tari9a (Steps)");
        int n = 1;
        for (String step : recipe.steps()) writer.numbered(n++, step);
        writer.close();
    }

    /** Écrit du texte en gérant les sauts de page automatiques. */
    private final class Writer {
        private final PDDocument doc;
        private PDPageContentStream cs;
        private float y;

        Writer(PDDocument doc) throws IOException {
            this.doc = doc;
            newPage();
        }

        void heading(String title) throws IOException {
            ensure(50);
            text(cs, SERIF_BOLD, 22, TERRACOTTA, MARGIN, y, sanitize(title));
            y -= 30;
        }

        void bullet(String value) throws IOException {
            List<String> lines = wrap(value, SANS, 11.5f, PAGE.getWidth() - 2 * MARGIN - 18);
            ensure(lines.size() * 16 + 4);
            fill(cs, TERRACOTTA, MARGIN + 2, y + 3, 4, 4);
            for (String line : lines) {
                text(cs, SANS, 11.5f, INK, MARGIN + 18, y, line);
                y -= 16;
            }
            y -= 3;
        }

        void numbered(int number, String value) throws IOException {
            List<String> lines = wrap(value, SERIF, 13, PAGE.getWidth() - 2 * MARGIN - 34);
            ensure(lines.size() * 18 + 12);
            text(cs, SERIF_BOLD, 18, TERRACOTTA, MARGIN, y - 2, String.valueOf(number));
            for (String line : lines) {
                text(cs, SERIF, 13, INK, MARGIN + 34, y, line);
                y -= 18;
            }
            y -= 10;
        }

        void space(float amount) { y -= amount; }

        void close() throws IOException { cs.close(); }

        private void ensure(float needed) throws IOException {
            if (y - needed < MARGIN) {
                cs.close();
                newPage();
            }
        }

        private void newPage() throws IOException {
            PDPage page = new PDPage(PAGE);
            doc.addPage(page);
            cs = new PDPageContentStream(doc, page);
            fill(cs, CREAM, 0, 0, PAGE.getWidth(), PAGE.getHeight());
            y = PAGE.getHeight() - MARGIN - 10;
        }
    }

    // ---------- utilitaires ----------

    private static void fill(PDPageContentStream cs, Color color, float x, float y, float w, float h) throws IOException {
        cs.setNonStrokingColor(color);
        cs.addRect(x, y, w, h);
        cs.fill();
    }

    private static void text(PDPageContentStream cs, PDType1Font font, float size, Color color,
                             float x, float y, String value) throws IOException {
        cs.beginText();
        cs.setFont(font, size);
        cs.setNonStrokingColor(color);
        cs.newLineAtOffset(x, y);
        cs.showText(value);
        cs.endText();
    }

    private static List<String> wrap(String text, PDType1Font font, float size, float maxWidth) throws IOException {
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : sanitize(text).split("\\s+")) {
            String candidate = line.isEmpty() ? word : line + " " + word;
            if (font.getStringWidth(candidate) / 1000 * size > maxWidth && !line.isEmpty()) {
                lines.add(line.toString());
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(candidate);
            }
        }
        if (!line.isEmpty()) lines.add(line.toString());
        return lines;
    }

    private static String sanitize(String text) {
        return PdfWatermarkService.sanitize(text == null ? "" : text);
    }
}
