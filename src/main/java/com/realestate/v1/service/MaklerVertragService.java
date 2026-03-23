package com.realestate.v1.service;

import com.realestate.v1.domain.Property;
import com.realestate.v1.domain.MaklerVertrag;
import com.realestate.v1.dto.MaklerVertragDto;
import com.realestate.v1.mapper.MaklerVertragMapper;
import com.realestate.v1.repository.PropertyRepository;
import com.realestate.v1.repository.MaklerVertragRepository;
import com.realestate.v1.enums.VertragStatus;
import com.realestate.v1.tools.EmailSender;
import com.realestate.v1.tools.PdfTemplateService;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class MaklerVertragService {

    private static final Logger log = LoggerFactory.getLogger(MaklerVertragService.class);

    private final PropertyRepository propertyRepository;
    private final MaklerVertragRepository vertragRepository;
    private final MaklerVertragMapper vertragMapper;
    private final PdfTemplateService pdfTemplateService;
    private final EmailSender emailSender;

    public MaklerVertragService(PropertyRepository propertyRepository,
                                MaklerVertragRepository vertragRepository,
                                MaklerVertragMapper vertragMapper,
                                PdfTemplateService pdfTemplateService,
                                EmailSender emailSender) {
        this.propertyRepository = propertyRepository;
        this.vertragRepository  = vertragRepository;
        this.vertragMapper      = vertragMapper;
        this.pdfTemplateService = pdfTemplateService;
        this.emailSender        = emailSender;
    }

    /**
     * Workflow:
     * 1. Load property from DB
     * 2. Fill the Maklervertrag PDF template via PdfTemplateService
     * 3. Store filled PDF as blob in DB
     * 4. Send PDF as email attachment to the seller (Auftraggeber)
     * 5. Persist MaklerVertrag entity with status SENT_MAKLER_SIGNED / SENT_FULLY_SIGNED / EMAIL_FAILED
     */
    public MaklerVertragDto sendVertrag(MaklerVertragDto dto) throws IOException {
        Property property = null;
        if (dto.getPropertyId() != null) {
            property = propertyRepository.findById(dto.getPropertyId())
                    .orElseThrow(() -> new EntityNotFoundException("Immobilie nicht gefunden: " + dto.getPropertyId()));
        }

        byte[] filledPdf = pdfTemplateService.fillMaklervertragTemplate(property, dto);
        String objektLabel = dto.getObjektAdresse() != null ? dto.getObjektAdresse()
                : (property != null ? property.getAdresseobjekt() : "Unbekanntes Objekt");
        String filename = "maklervertrag-" + objektLabel.replaceAll("\\s+", "-") + ".pdf";

        MaklerVertrag vertrag = vertragMapper.toEntity(dto);
        vertrag.setProperty(property);
        vertrag.setPdfData(filledPdf);

        boolean verkaeuferSigned = dto.getVerkaeuferSignatureBase64() != null;

        try {
            String subject = "Maklervertrag – " + objektLabel;
            Map<String, Object> model = Map.of(
                    "verkaeuferNameFirma", dto.getVerkaeuferNameFirma() != null ? dto.getVerkaeuferNameFirma() : "",
                    "propertyAddress",     objektLabel,
                    "vertragEnde",         dto.getVertragEnde() != null ? dto.getVertragEnde() : "",
                    "objektVerkaufspreis", dto.getObjektVerkaufspreis() != null ? dto.getObjektVerkaufspreis() : "",
                    "fullySigned",         verkaeuferSigned
            );
            emailSender.sendWithAttachment(dto.getVerkaeuferEmail(), subject,
                    "email/maklervertrag-email", model, filledPdf, filename);
            vertrag.setStatus(verkaeuferSigned ? VertragStatus.SENT_FULLY_SIGNED : VertragStatus.SENT_MAKLER_SIGNED);
            log.info("Maklervertrag email sent to {}", dto.getVerkaeuferEmail());
        } catch (Exception e) {
            log.error("Email sending failed: {}", e.getMessage(), e);
            vertrag.setStatus(VertragStatus.EMAIL_FAILED);
        }

        vertrag = vertragRepository.save(vertrag);
        log.info("MaklerVertrag id={} persisted with status={}", vertrag.getId(), vertrag.getStatus());
        return vertragMapper.toDto(vertrag);
    }

    @Transactional(readOnly = true)
    public List<MaklerVertragDto> getAll() {
        return vertragRepository.findAll().stream().map(vertragMapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<MaklerVertragDto> getByProperty(Long propertyId) {
        return vertragRepository.findByPropertyId(propertyId).stream()
                .map(vertragMapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public byte[] getPdfData(Long id) {
        MaklerVertrag vertrag = vertragRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Vertrag nicht gefunden: " + id));
        if (vertrag.getPdfData() == null) {
            throw new EntityNotFoundException("Kein PDF für Vertrag: " + id);
        }
        return vertrag.getPdfData();
    }
}
