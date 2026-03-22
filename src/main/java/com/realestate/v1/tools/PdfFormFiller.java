package com.realestate.v1.tools;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.interactive.form.PDAcroForm;
import org.apache.pdfbox.pdmodel.interactive.form.PDField;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Map;

@Component
public class PdfFormFiller {

    private static final Logger log = LoggerFactory.getLogger(PdfFormFiller.class);

    /**
     * Loads a PDF AcroForm template from the classpath, sets each field
     * according to the provided map, flattens the form and returns the
     * resulting PDF as a byte array.
     *
     * @param templatePath classpath-relative path to the PDF template
     * @param fields       map of PDF field name → value to set
     * @return filled and flattened PDF bytes
     * @throws IOException              if the template cannot be read or the PDF cannot be written
     * @throws IllegalStateException    if the template contains no AcroForm
     */
    public byte[] fill(String templatePath, Map<String, String> fields) throws IOException {
        try (PDDocument pdf = Loader.loadPDF(new ClassPathResource(templatePath).getContentAsByteArray());
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            PDAcroForm acroForm = pdf.getDocumentCatalog().getAcroForm();
            if (acroForm == null) {
                throw new IllegalStateException("PDF template has no AcroForm fields: " + templatePath);
            }

            for (Map.Entry<String, String> entry : fields.entrySet()) {
                setField(acroForm, entry.getKey(), entry.getValue());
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
}

