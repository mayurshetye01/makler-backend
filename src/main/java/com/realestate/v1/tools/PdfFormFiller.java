package com.realestate.v1.tools;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.cos.COSName;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.PDResources;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.pdmodel.interactive.annotation.PDAnnotationWidget;
import org.apache.pdfbox.pdmodel.interactive.form.PDAcroForm;
import org.apache.pdfbox.pdmodel.interactive.form.PDField;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@Component
public class PdfFormFiller {

    private static final Logger log = LoggerFactory.getLogger(PdfFormFiller.class);
    private static final String UNICODE_FONT_PATH = "fonts/LiberationSans-Regular.ttf";

    /**
     * Loads a PDF AcroForm template from the classpath, sets text fields,
     * stamps signature images, flattens and returns the PDF bytes.
     *
     * @param templatePath classpath-relative path to the PDF template
     * @param fields       map of PDF field name → text value
     * @param signatures   map of PDF field name → raw PNG bytes (may be null/empty)
     * @return filled and flattened PDF bytes
     */
    public byte[] fill(String templatePath, Map<String, String> fields, Map<String, byte[]> signatures) throws IOException {
        try (PDDocument pdf = Loader.loadPDF(new ClassPathResource(templatePath).getContentAsByteArray());
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            PDAcroForm acroForm = pdf.getDocumentCatalog().getAcroForm();
            if (acroForm == null) {
                throw new IllegalStateException("PDF template has no AcroForm fields: " + templatePath);
            }

            // Embed a Unicode-capable font so German umlauts (ü, ä, ö, ß) work on any OS/container
            PDType0Font font = PDType0Font.load(pdf,
                    new ClassPathResource(UNICODE_FONT_PATH).getInputStream(), false);
            PDResources defaultResources = acroForm.getDefaultResources();
            if (defaultResources == null) {
                defaultResources = new PDResources();
                acroForm.setDefaultResources(defaultResources);
            }
            COSName fontName = defaultResources.add(font);
            acroForm.setDefaultAppearance("/" + fontName.getName() + " 0 Tf 0 g");

            // Set text fields
            for (Map.Entry<String, String> entry : fields.entrySet()) {
                setField(acroForm, entry.getKey(), entry.getValue());
            }

            // Stamp signature images onto the field widget bounding boxes
            if (signatures != null) {
                for (Map.Entry<String, byte[]> entry : signatures.entrySet()) {
                    if (entry.getValue() != null && entry.getValue().length > 0) {
                        stampSignature(pdf, acroForm, entry.getKey(), entry.getValue());
                    }
                }
            }

            acroForm.flatten();
            pdf.save(out);
            return out.toByteArray();
        }
    }

    private void setField(PDAcroForm form, String name, String value) {
        PDField field = form.getField(name);
        if (field != null) {
            try {
                field.setValue(value != null ? value : "");
            } catch (IOException e) {
                log.warn("Could not set field '{}': {}", name, e.getMessage());
            }
        } else {
            log.warn("Field not found in PDF template: '{}'", name);
        }
    }

    private void stampSignature(PDDocument pdf, PDAcroForm acroForm, String fieldName, byte[] pngBytes) {
        PDField field = acroForm.getField(fieldName);
        if (field == null) {
            log.warn("Signature field not found: '{}'", fieldName);
            return;
        }
        List<PDAnnotationWidget> widgets = field.getWidgets();
        if (widgets == null || widgets.isEmpty()) {
            log.warn("No widgets for signature field: '{}'", fieldName);
            return;
        }
        try {
            PDRectangle rect = widgets.get(0).getRectangle();
            PDPage page = widgets.get(0).getPage();
            if (page == null) {
                // Fallback: search all pages
                for (PDPage p : pdf.getPages()) {
                    if (p.getAnnotations().contains(widgets.get(0))) { page = p; break; }
                }
            }
            if (page == null) { log.warn("Could not find page for signature field: '{}'", fieldName); return; }

            PDImageXObject image = PDImageXObject.createFromByteArray(pdf, pngBytes, fieldName);
            try (PDPageContentStream cs = new PDPageContentStream(
                    pdf, page, PDPageContentStream.AppendMode.APPEND, true, true)) {
                cs.drawImage(image, rect.getLowerLeftX(), rect.getLowerLeftY(),
                        rect.getWidth(), rect.getHeight());
            }
        } catch (IOException e) {
            log.warn("Could not stamp signature for field '{}': {}", fieldName, e.getMessage());
        }
    }
}
