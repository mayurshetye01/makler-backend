package com.realestate.v1.service;

import com.realestate.v1.domain.Document;
import com.realestate.v1.domain.Property;
import com.realestate.v1.dto.DocumentDto;
import com.realestate.v1.enums.DocumentStatus;
import com.realestate.v1.mapper.DocumentMapper;
import com.realestate.v1.repository.DocumentRepository;
import com.realestate.v1.repository.PropertyRepository;
import com.realestate.v1.tools.EmailSender;
import com.realestate.v1.tools.PdfTemplateService;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.List;

@Service
@Transactional
public class DocumentService {

    private static final Logger log = LoggerFactory.getLogger(DocumentService.class);

    private final PropertyRepository propertyRepository;
    private final DocumentRepository documentRepository;
    private final DocumentMapper documentMapper;
    private final PdfTemplateService pdfTemplateService;
    private final EmailSender emailSender;

    public DocumentService(PropertyRepository propertyRepository,
                           DocumentRepository documentRepository,
                           DocumentMapper documentMapper,
                           PdfTemplateService pdfTemplateService,
                           EmailSender emailSender) {
        this.propertyRepository = propertyRepository;
        this.documentRepository = documentRepository;
        this.documentMapper     = documentMapper;
        this.pdfTemplateService = pdfTemplateService;
        this.emailSender        = emailSender;
    }

    public DocumentDto sendDocument(DocumentDto dto) throws IOException {
        Property property = propertyRepository.findById(dto.getPropertyId())
                .orElseThrow(() -> new EntityNotFoundException("Immobilie nicht gefunden: " + dto.getPropertyId()));

        byte[] filledPdf = pdfTemplateService.fillKaufabsichtserklaerungTemplate(property, dto);

        Document document = documentMapper.toEntity(dto);
        document.setProperty(property);
        document.setPdfData(filledPdf);


        String filename = "kaufabsichtserklaerung-" + property.getAdresseobjekt().replaceAll("\\s+", "-") + ".pdf";
        try {
            String subject = "Kaufabsichtserklärung – " + property.getAdresseobjekt();
            String body    = "Sehr geehrte/r " + dto.getBuyerName() + ",\n\nanbei erhalten Sie die Kaufabsichtserklärung für das Objekt:\n"
                           + property.getAdresseobjekt()
                           + "\n\nBitte drucken Sie das Dokument aus, unterschreiben Sie es und senden Sie es an uns zurück."
                           + "\n\nMit freundlichen Grüßen\nTraum Immobilien Projekt\ninfo@traumimmobilien-projekt.de";
            emailSender.sendWithAttachment(dto.getBuyerEmail(), subject, body, filledPdf, filename);

            // Derive status from signatures
            boolean kaeuferSigned = dto.getKaeuferSignatureBase64() != null;
            document.setStatus(kaeuferSigned ? DocumentStatus.FULLY_SIGNED : DocumentStatus.MAKLER_SIGNED);
            log.info("Email sent to {}", dto.getBuyerEmail());
        } catch (Exception e) {
            log.error("Email sending failed: {}", e.getMessage(), e);
            document.setStatus(DocumentStatus.FAILED);
        }

        document = documentRepository.save(document);
        return documentMapper.toDto(document);
    }

    @Transactional(readOnly = true)
    public List<DocumentDto> getAllDocuments() {
        return documentRepository.findAll().stream().map(documentMapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public byte[] getPdfData(Long id) {
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Dokument nicht gefunden: " + id));
        if (document.getPdfData() == null) {
            throw new EntityNotFoundException("Kein PDF für Dokument: " + id);
        }
        return document.getPdfData();
    }
}
