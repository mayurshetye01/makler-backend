package com.realestate.v1.domain;

import com.realestate.v1.enums.DocumentStatus;
import com.realestate.v1.enums.DocumentTypeEnum;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "documents")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "property_id", nullable = false)
    private Property property;

    // ── Buyer contact ──────────────────────────────────────────────────────
    @Column(nullable = false)
    private String buyerName;

    @Column(nullable = false)
    private String buyerEmail;

    // ── Buyer address ──────────────────────────────────────────────────────
    private String buyerStrasse;
    private String buyerHausnummer;
    private String buyerPlz;
    private String buyerOrt;

    // ── Pricing & reservation ──────────────────────────────────────────────
    @Column(precision = 12, scale = 2)
    private BigDecimal kaufpreis;

    @Column(precision = 12, scale = 2)
    private BigDecimal reservierungsgebuehr;

    private String gebuehrInWorten;
    private String zahlungsart;
    private LocalDate reservierungVon;
    private LocalDate reservierungBis;


    // ── Generated PDF ──────────────────────────────────────────────────────
    @Column(columnDefinition = "BYTEA")
    private byte[] pdfData;

    // ── Document Type ──────────────────────────────────────────────────────
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private DocumentTypeEnum documentType = DocumentTypeEnum.KAUFABSICHTSERKLAERUNG;

    // ── Status ─────────────────────────────────────────────────────────────
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DocumentStatus status;

    @CreationTimestamp
    private Instant createdAt;
}
