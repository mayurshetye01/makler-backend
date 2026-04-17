package com.realestate.v1.service;

import com.realestate.v1.domain.Kaufabsichtserklaerung;
import com.realestate.v1.dto.KaufabsichtserklaerungDto;
import com.realestate.v1.enums.DocumentStatus;
import com.realestate.v1.mapper.KaufabsichtserklaerungMapper;
import com.realestate.v1.repository.KaufabsichtserklaerungRepository;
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
public class KaufabsichtserklaerungService {

    private static final Logger log = LoggerFactory.getLogger(KaufabsichtserklaerungService.class);

    private final KaufabsichtserklaerungRepository repository;
    private final KaufabsichtserklaerungMapper mapper;
    private final PdfTemplateService pdfTemplateService;
    private final EmailSender emailSender;

    public KaufabsichtserklaerungDto send(KaufabsichtserklaerungDto dto) throws IOException {
        byte[] filledPdf = pdfTemplateService.fillKaufabsichtserklaerungTemplate(dto);

        String adresseLabel = buildAdresseLabel(dto);
        String filename = "kaufabsichtserklaerung-" + adresseLabel.replaceAll("\\s+", "-") + ".pdf";

        Kaufabsichtserklaerung entity = mapper.toEntity(dto);
        entity.setPdfData(filledPdf);

        boolean kaeuferSigned = dto.getKaeuferSignatureBase64() != null;
        try {
            String subject = "Kaufabsichtserklärung – " + adresseLabel;
            Map<String, Object> model = Map.of(
                    "buyerName",       dto.getBuyerName() != null ? dto.getBuyerName() : "",
                    "propertyAddress", adresseLabel,
                    "fullySigned",     kaeuferSigned
            );
            emailSender.sendWithAttachment(dto.getBuyerEmail(), subject,
                    "email/kaufabsichtserklaerung-email", model, filledPdf, filename);
            entity.setStatus(kaeuferSigned ? DocumentStatus.SENT_FULLY_SIGNED : DocumentStatus.SENT_MAKLER_SIGNED);
            log.info("Kaufabsichtserklärung email sent to {}", dto.getBuyerEmail());
        } catch (Exception e) {
            log.error("Kaufabsichtserklärung email sending failed: {}", e.getMessage(), e);
            entity.setStatus(DocumentStatus.EMAIL_FAILED);
        }

        entity = repository.save(entity);
        return mapper.toDto(entity);
    }

    @Transactional(readOnly = true)
    public List<KaufabsichtserklaerungDto> getAll() {
        return repository.findAll().stream().map(mapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public byte[] getPdfData(Long id) {
        Kaufabsichtserklaerung entity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Kaufabsichtserklärung nicht gefunden: " + id));
        if (entity.getPdfData() == null) {
            throw new EntityNotFoundException("Kein PDF für Kaufabsichtserklärung: " + id);
        }
        return entity.getPdfData();
    }

    /** Build a human-readable address label from the DTO immobilie fields. */
    private String buildAdresseLabel(KaufabsichtserklaerungDto dto) {
        StringBuilder sb = new StringBuilder();
        if (dto.getImmobilieStrasse() != null) sb.append(dto.getImmobilieStrasse());
        if (dto.getImmobilieHausnummer() != null) sb.append(" ").append(dto.getImmobilieHausnummer());
        if (dto.getImmobilieOrt() != null) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(dto.getImmobilieOrt());
        }
        return sb.length() > 0 ? sb.toString().trim() : "Unbekanntes Objekt";
    }
}
