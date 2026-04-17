package com.realestate.v1.service;

import com.realestate.v1.domain.MaklerVertrag;
import com.realestate.v1.dto.MaklerVertragDto;
import com.realestate.v1.mapper.MaklerVertragMapper;
import com.realestate.v1.repository.MaklerVertragRepository;
import com.realestate.v1.enums.DocumentStatus;
import com.realestate.v1.tools.EmailSender;
import com.realestate.v1.tools.PdfTemplateService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Service
@Transactional
@RequiredArgsConstructor
public class MaklerVertragService {

    private static final Logger log = LoggerFactory.getLogger(MaklerVertragService.class);

    private final MaklerVertragRepository vertragRepository;
    private final MaklerVertragMapper vertragMapper;
    private final PdfTemplateService pdfTemplateService;
    private final EmailSender emailSender;

    /**
     * Workflow:
     * 1. Fill the Maklervertrag PDF template via PdfTemplateService
     * 2. Store filled PDF as blob in DB
     * 3. Send PDF as an email attachment to the seller (Auftraggeber)
     * 4. Persist MaklerVertrag entity with status SENT_MAKLER_SIGNED / SENT_FULLY_SIGNED / EMAIL_FAILED
     */
    public MaklerVertragDto sendVertrag(MaklerVertragDto dto) throws IOException {
        byte[] filledPdf = pdfTemplateService.fillMaklervertragTemplate(dto);
        String objektLabel = dto.getObjektAdresse() != null ? dto.getObjektAdresse() : "Unbekanntes Objekt";
        String filename = "maklervertrag-" + objektLabel.replaceAll("\\s+", "-") + ".pdf";

        MaklerVertrag vertrag = vertragMapper.toEntity(dto);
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
            vertrag.setStatus(verkaeuferSigned ? DocumentStatus.SENT_FULLY_SIGNED : DocumentStatus.SENT_MAKLER_SIGNED);
            log.info("Maklervertrag email sent to {}", dto.getVerkaeuferEmail());
        } catch (Exception e) {
            log.error("Email sending failed: {}", e.getMessage(), e);
            vertrag.setStatus(DocumentStatus.EMAIL_FAILED);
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
    public byte[] getPdfData(Long id) {
        MaklerVertrag vertrag = vertragRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Vertrag nicht gefunden: " + id));
        if (vertrag.getPdfData() == null) {
            throw new EntityNotFoundException("Kein PDF für Vertrag: " + id);
        }
        return vertrag.getPdfData();
    }
}
