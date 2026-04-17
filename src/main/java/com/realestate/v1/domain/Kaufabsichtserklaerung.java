package com.realestate.v1.domain;

import com.realestate.v1.enums.DocumentStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "kaufabsichtserklaerungen")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Kaufabsichtserklaerung {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "BYTEA")
    private byte[] pdfData;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DocumentStatus status;

    @CreationTimestamp
    private Instant createdAt;

    // ── Immobilie address ──────────────────────────────────────────────────
    private String immobilieStrasse;
    private String immobilieHausnummer;
    private String immobiliePlz;
    private String immobilieOrt;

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
}
