package com.realestate.v1.service;

import com.realestate.v1.domain.Property;
import com.realestate.v1.domain.Ubergabeprotokoll;
import com.realestate.v1.dto.UbergabeprotokollDto;
import com.realestate.v1.enums.DocumentStatus;
import com.realestate.v1.mapper.UbergabeprotokollMapper;
import com.realestate.v1.repository.PropertyRepository;
import com.realestate.v1.repository.UbergabeprotokollRepository;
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
public class UbergabeprotokollService {

    private static final Logger log = LoggerFactory.getLogger(UbergabeprotokollService.class);

    private final PropertyRepository propertyRepository;
    private final UbergabeprotokollRepository repository;
    private final UbergabeprotokollMapper mapper;
    private final PdfTemplateService pdfTemplateService;
    private final EmailSender emailSender;

    public UbergabeprotokollDto send(UbergabeprotokollDto dto) throws IOException {
        Property property = propertyRepository.findById(dto.getPropertyId())
                .orElseThrow(() -> new EntityNotFoundException("Immobilie nicht gefunden: " + dto.getPropertyId()));

        byte[] filledPdf = pdfTemplateService.fillUbergabeprotokollTemplate(property, dto);
        String filename = "ubergabeprotokoll-" + property.getAdresseobjekt().replaceAll("\\s+", "-") + ".pdf";

        Ubergabeprotokoll entity = mapper.toEntity(dto);
        entity.setProperty(property);
        entity.setPdfData(filledPdf);

        boolean uebernehmerSigned = dto.getUebernehmERSignatureBase64() != null;
        try {
            String subject = "Übergabeprotokoll – " + property.getAdresseobjekt();
            Map<String, Object> model = Map.of(
                    "uebergeberName",  dto.getUebergeberName() != null ? dto.getUebergeberName() : "",
                    "propertyAddress", property.getAdresseobjekt(),
                    "fullySigned",     uebernehmerSigned
            );
            emailSender.sendWithAttachment(dto.getRecipientEmail(), subject,
                    "email/ubergabeprotokoll-email", model, filledPdf, filename);
            entity.setStatus(uebernehmerSigned ? DocumentStatus.SENT_FULLY_SIGNED : DocumentStatus.SENT_MAKLER_SIGNED);
            log.info("Übergabeprotokoll email sent to {}", dto.getRecipientEmail());
        } catch (Exception e) {
            log.error("Übergabeprotokoll email sending failed: {}", e.getMessage(), e);
            entity.setStatus(DocumentStatus.EMAIL_FAILED);
        }

        entity = repository.save(entity);
        return mapper.toDto(entity);
    }

    @Transactional(readOnly = true)
    public List<UbergabeprotokollDto> getAll() {
        return repository.findAll().stream().map(mapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<UbergabeprotokollDto> getByProperty(Long propertyId) {
        return repository.findByPropertyId(propertyId).stream().map(mapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public byte[] getPdfData(Long id) {
        Ubergabeprotokoll entity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Übergabeprotokoll nicht gefunden: " + id));
        if (entity.getPdfData() == null) {
            throw new EntityNotFoundException("Kein PDF für Übergabeprotokoll: " + id);
        }
        return entity.getPdfData();
    }
}

