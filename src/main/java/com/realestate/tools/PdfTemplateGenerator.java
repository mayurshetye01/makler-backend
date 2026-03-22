package com.realestate.tools;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.interactive.annotation.PDAnnotationWidget;
import org.apache.pdfbox.pdmodel.interactive.form.*;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Generates both PDF templates with AcroForm fields.
 *
 * Run once:
 *   mvn compile exec:java -Dexec.mainClass=com.realestate.tools.PdfTemplateGenerator
 *
 * Output:
 *   src/main/resources/templates/kaufvertrag_template.pdf   (Kaufabsichtserklärung)
 *   src/main/resources/templates/maklervertrag_template.pdf (Maklervertrag)
 */
public class PdfTemplateGenerator {


    // TODO: Remove this class
    public static void main(String[] args) throws IOException {
        String baseDir = "src/main/resources/templates/";
        new File(baseDir).mkdirs();
        generateKaufabsicht(baseDir + "kaufvertrag_template.pdf");
        generateMaklervertrag(baseDir + "maklervertrag_template.pdf");
        System.out.println("Templates written to: " + baseDir);
    }

    // ── Kaufabsichtserklärung ─────────────────────────────────────────────

    public static void generateKaufabsicht(String outputPath) throws IOException {
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);

            PDFont bold  = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
            PDFont plain = new PDType1Font(Standard14Fonts.FontName.HELVETICA);

            float M = 60f, W = PDRectangle.A4.getWidth();
            float lw = 130f, fx = M + lw, fw = W - M * 2 - lw;
            float rh = 28f, fh = 18f;
            float y = PDRectangle.A4.getHeight() - M;

            PDAcroForm acro = new PDAcroForm(doc);
            doc.getDocumentCatalog().setAcroForm(acro);
            List<PDField> fields = new ArrayList<>();

            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                cs.beginText(); cs.setFont(bold, 16); cs.newLineAtOffset(M, y);
                cs.showText("Kaufabsichtserklärung"); cs.endText();
                y -= 8;
                cs.setLineWidth(0.8f); cs.moveTo(M, y); cs.lineTo(W - M, y); cs.stroke();
                y -= 16;
                cs.beginText(); cs.setFont(plain, 9); cs.newLineAtOffset(M, y);
                cs.showText("Hiermit erkläre ich die ernsthafte Kaufabsicht für folgende Immobilie:"); cs.endText();
                y -= 22;

                y = section(cs, bold, M, y, "1. Immobilie");
                y = label(cs, plain, M, y, "Objektart:");
                fields.add(tf(doc, acro, page, "objektart", fx, y, fw * 0.5f, fh)); y -= rh;
                y = label(cs, plain, M, y, "Adresse:");
                fields.add(tf(doc, acro, page, "adresseobjekt", fx, y, fw, fh)); y -= rh;
                y = label(cs, plain, M, y, "Wohnfläche (m²):");
                fields.add(tf(doc, acro, page, "wohnflache", fx, y, fw * 0.35f, fh)); y -= rh;
                y = label(cs, plain, M, y, "Grundstück (m²):");
                fields.add(tf(doc, acro, page, "grundstuckgrosse", fx, y, fw * 0.35f, fh)); y -= rh;
                y = label(cs, plain, M, y, "Zimmer / Bäder:");
                fields.add(tf(doc, acro, page, "anzahizimmer",    fx,           y, fw * 0.2f, fh));
                fields.add(tf(doc, acro, page, "anzahlbadezimmer", fx + fw * 0.22f, y, fw * 0.2f, fh)); y -= rh;
                y = label(cs, plain, M, y, "Baujahr:");
                fields.add(tf(doc, acro, page, "baujahr", fx, y, fw * 0.25f, fh)); y -= rh;
                y = label(cs, plain, M, y, "Etage / Gesamt:");
                fields.add(tf(doc, acro, page, "etage",            fx,            y, fw * 0.2f, fh));
                fields.add(tf(doc, acro, page, "etagenzahigesamt", fx + fw * 0.22f, y, fw * 0.2f, fh)); y -= rh;
                y = label(cs, plain, M, y, "Zustand:");
                fields.add(tf(doc, acro, page, "zustand", fx, y, fw * 0.5f, fh)); y -= rh;
                y = label(cs, plain, M, y, "Heizung:");
                fields.add(tf(doc, acro, page, "heizung", fx, y, fw * 0.5f, fh)); y -= rh;
                y = label(cs, plain, M, y, "Kaufpreis:");
                fields.add(tf(doc, acro, page, "eigentumers", fx, y, fw * 0.5f, fh)); y -= rh + 8;

                y = section(cs, bold, M, y, "2. Käufer");
                y = label(cs, plain, M, y, "Name:");
                fields.add(tf(doc, acro, page, "buyerName", fx, y, fw, fh)); y -= rh;
                y = label(cs, plain, M, y, "E-Mail:");
                fields.add(tf(doc, acro, page, "buyerEmail", fx, y, fw, fh)); y -= rh + 14;

                cs.beginText(); cs.setFont(plain, 7.5f); cs.setLeading(12f); cs.newLineAtOffset(M, y);
                cs.showText("Diese Erklärung ist rechtlich nicht bindend im Sinne des § 311b BGB. Sie dient der");
                cs.newLine();
                cs.showText("Dokumentation des Kaufinteresses. Signatur auf AES-Niveau gemäß eIDAS-Verordnung.");
                cs.endText(); y -= 36;

                cs.beginText(); cs.setFont(plain, 9); cs.newLineAtOffset(M, y);
                cs.showText("Ort, Datum: ____________________        Unterschrift Käufer: ____________________");
                cs.endText();
            }
            acro.setFields(fields);
            doc.save(outputPath);
            System.out.println("  ✓ " + outputPath);
        }
    }

    // ── Maklervertrag ─────────────────────────────────────────────────────

    public static void generateMaklervertrag(String outputPath) throws IOException {
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);

            PDFont bold  = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
            PDFont plain = new PDType1Font(Standard14Fonts.FontName.HELVETICA);

            float M = 55f, W = PDRectangle.A4.getWidth();
            float lw = 145f, fx = M + lw, fw = W - M * 2 - lw;
            float rh = 26f, fh = 17f;
            float y = PDRectangle.A4.getHeight() - M;

            PDAcroForm acro = new PDAcroForm(doc);
            doc.getDocumentCatalog().setAcroForm(acro);
            List<PDField> fields = new ArrayList<>();

            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                cs.beginText(); cs.setFont(bold, 15); cs.newLineAtOffset(M, y);
                cs.showText("Maklervertrag"); cs.endText();
                y -= 8;
                cs.setLineWidth(0.8f); cs.moveTo(M, y); cs.lineTo(W - M, y); cs.stroke();
                y -= 16;
                cs.beginText(); cs.setFont(plain, 8); cs.newLineAtOffset(M, y);
                cs.showText("Traum Immobilien Projekt — Alleinauftrag"); cs.endText();
                y -= 20;

                y = section(cs, bold, M, y, "1. Auftraggeber");
                y = label(cs, plain, M, y, "Vor/Zuname / Firma:");
                fields.add(tfa(doc, acro, page, "vor", fx, y - fh, fw, fh * 2.5f)); y -= rh * 2;
                y = label(cs, plain, M, y, "Straße, Hausnummer:");
                fields.add(tf(doc, acro, page, "strasse", fx, y, fw, fh)); y -= rh;
                y = label(cs, plain, M, y, "Postleitzahl:");
                fields.add(tf(doc, acro, page, "postleitzahl", fx, y, fw * 0.35f, fh)); y -= rh;
                y = label(cs, plain, M, y, "Ort:");
                fields.add(tf(doc, acro, page, "ort", fx, y, fw * 0.6f, fh)); y -= rh;
                y = label(cs, plain, M, y, "Legitimationsdokument:");
                fields.add(tf(doc, acro, page, "legitimationsdokument", fx, y, fw, fh)); y -= rh;
                y = label(cs, plain, M, y, "Geburtsdatum / -ort:");
                fields.add(tf(doc, acro, page, "geburtsdatum", fx, y, fw, fh)); y -= rh;
                y = label(cs, plain, M, y, "Staatsangehörigkeit:");
                fields.add(tf(doc, acro, page, "staatsangehorigkeit", fx, y, fw * 0.5f, fh)); y -= rh + 6;

                y = section(cs, bold, M, y, "2. Objekt");
                y = label(cs, plain, M, y, "Objektart:");
                fields.add(tf(doc, acro, page, "objektart", fx, y, fw * 0.5f, fh)); y -= rh;
                y = label(cs, plain, M, y, "PLZ, Str., Hausnr.:");
                fields.add(tf(doc, acro, page, "hausnummer", fx, y, fw, fh)); y -= rh;
                y = label(cs, plain, M, y, "Grundbuch / Blatt:");
                fields.add(tf(doc, acro, page, "grandbuch", fx, y, fw, fh)); y -= rh + 6;

                y = section(cs, bold, M, y, "3. Konditionen");
                y = label(cs, plain, M, y, "Angestrebter Preis:");
                fields.add(tf(doc, acro, page, "angestrebter", fx, y, fw * 0.5f, fh)); y -= rh;
                y = label(cs, plain, M, y, "Vertragslaufzeit bis:");
                fields.add(tf(doc, acro, page, "vertragslaufzeit", fx, y, fw * 0.5f, fh)); y -= rh + 6;

                y = section(cs, bold, M, y, "4. Zusätzliche Vereinbarungen");
                fields.add(tfa(doc, acro, page, "zusatzliche", M, y - fh, W - M * 2, fh * 2.5f)); y -= rh * 2 + 6;

                y = label(cs, plain, M, y, "Ort, Datum:");
                fields.add(tf(doc, acro, page, "ortdatum", fx, y, fw * 0.5f, fh)); y -= rh;
                y = label(cs, plain, M, y, "E-Mail Adresse:");
                fields.add(tf(doc, acro, page, "email", fx, y, fw, fh)); y -= rh + 4;

                cs.beginText(); cs.setFont(plain, 8); cs.newLineAtOffset(M, y);
                cs.showText("Unterschrift Verkäufer: _______________________   Unterschrift Traum Immobilien Projekt: _______________________");
                cs.endText(); y -= 30;

                y = section(cs, bold, M, y, "5. Anmerkungen");
                fields.add(tfa(doc, acro, page, "anmerkungen", M, y - fh, W - M * 2, fh * 2f)); y -= rh * 2 + 4;

                y = label(cs, plain, M, y, "Name Verbraucher:");
                fields.add(tf(doc, acro, page, "namedesverbrauchers", fx, y, fw, fh)); y -= rh;
                y = label(cs, plain, M, y, "Anschrift:");
                fields.add(tfa(doc, acro, page, "anschriftdesverbrauchers", fx, y - fh, fw, fh * 2f)); y -= rh * 2;
                y = label(cs, plain, M, y, "Bestellt am:");
                fields.add(tf(doc, acro, page, "bestelltam", fx, y, fw * 0.4f, fh)); y -= rh;
                y = label(cs, plain, M, y, "Handelsregister:");
                fields.add(tf(doc, acro, page, "eintragung", fx, y, fw, fh)); y -= rh;
                y = label(cs, plain, M, y, "Berufshaftpflicht:");
                fields.add(tf(doc, acro, page, "berufshaftpflichtversicherung", fx, y, fw, fh));
            }
            acro.setFields(fields);
            doc.save(outputPath);
            System.out.println("  ✓ " + outputPath);
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────

    private static float section(PDPageContentStream cs, PDFont f, float x, float y, String t) throws IOException {
        cs.beginText(); cs.setFont(f, 10); cs.newLineAtOffset(x, y); cs.showText(t); cs.endText();
        return y - 18;
    }

    private static float label(PDPageContentStream cs, PDFont f, float x, float y, String t) throws IOException {
        cs.beginText(); cs.setFont(f, 9); cs.newLineAtOffset(x, y + 4); cs.showText(t); cs.endText();
        return y;
    }

    /** Single-line text field */
    private static PDTextField tf(PDDocument doc, PDAcroForm acro, PDPage page,
                                   String name, float x, float y, float w, float h) throws IOException {
        PDTextField tf = new PDTextField(acro);
        tf.setPartialName(name);
        tf.setDefaultAppearance("/Helv 9 Tf 0 g");
        PDAnnotationWidget widget = tf.getWidgets().get(0);
        widget.setRectangle(new PDRectangle(x, y, w, h));
        widget.setPage(page);
        page.getAnnotations().add(widget);
        return tf;
    }

    /** Multi-line textarea field */
    private static PDTextField tfa(PDDocument doc, PDAcroForm acro, PDPage page,
                                    String name, float x, float y, float w, float h) throws IOException {
        PDTextField tf = new PDTextField(acro);
        tf.setPartialName(name);
        tf.setDefaultAppearance("/Helv 9 Tf 0 g");
        tf.setMultiline(true);
        PDAnnotationWidget widget = tf.getWidgets().get(0);
        widget.setRectangle(new PDRectangle(x, y, w, h));
        widget.setPage(page);
        page.getAnnotations().add(widget);
        return tf;
    }
}
