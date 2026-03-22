package com.realestate.document;

import com.realestate.property.Property;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "documents")
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "property_id", nullable = false)
    private Property property;

    @Column(nullable = false)
    private String buyerName;

    @Column(nullable = false)
    private String buyerEmail;

    // Buyer address
    private String buyerStrasse;
    private String buyerHausnummer;
    private String buyerPlz;
    private String buyerOrt;

    // Reservation / pricing
    @Column(precision = 12, scale = 2)
    private BigDecimal kaufpreis;

    @Column(precision = 12, scale = 2)
    private BigDecimal reservierungsgebuehr;

    private String gebuehrInWorten;
    private String zahlungsart;
    private LocalDate reservierungVon;
    private LocalDate reservierungBis;

    private String localPdfPath;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SignatureStatus status = SignatureStatus.SENT;

    @CreationTimestamp
    private Instant createdAt;

    // ── Getters & setters ──────────────────────────────────────────────────

    public Long getId() { return id; }

    public Property getProperty() { return property; }
    public void setProperty(Property property) { this.property = property; }

    public String getBuyerName() { return buyerName; }
    public void setBuyerName(String buyerName) { this.buyerName = buyerName; }

    public String getBuyerEmail() { return buyerEmail; }
    public void setBuyerEmail(String buyerEmail) { this.buyerEmail = buyerEmail; }

    public String getBuyerStrasse() { return buyerStrasse; }
    public void setBuyerStrasse(String buyerStrasse) { this.buyerStrasse = buyerStrasse; }

    public String getBuyerHausnummer() { return buyerHausnummer; }
    public void setBuyerHausnummer(String buyerHausnummer) { this.buyerHausnummer = buyerHausnummer; }

    public String getBuyerPlz() { return buyerPlz; }
    public void setBuyerPlz(String buyerPlz) { this.buyerPlz = buyerPlz; }

    public String getBuyerOrt() { return buyerOrt; }
    public void setBuyerOrt(String buyerOrt) { this.buyerOrt = buyerOrt; }

    public BigDecimal getKaufpreis() { return kaufpreis; }
    public void setKaufpreis(BigDecimal kaufpreis) { this.kaufpreis = kaufpreis; }

    public BigDecimal getReservierungsgebuehr() { return reservierungsgebuehr; }
    public void setReservierungsgebuehr(BigDecimal reservierungsgebuehr) { this.reservierungsgebuehr = reservierungsgebuehr; }

    public String getGebuehrInWorten() { return gebuehrInWorten; }
    public void setGebuehrInWorten(String gebuehrInWorten) { this.gebuehrInWorten = gebuehrInWorten; }

    public String getZahlungsart() { return zahlungsart; }
    public void setZahlungsart(String zahlungsart) { this.zahlungsart = zahlungsart; }

    public LocalDate getReservierungVon() { return reservierungVon; }
    public void setReservierungVon(LocalDate reservierungVon) { this.reservierungVon = reservierungVon; }

    public LocalDate getReservierungBis() { return reservierungBis; }
    public void setReservierungBis(LocalDate reservierungBis) { this.reservierungBis = reservierungBis; }

    public String getLocalPdfPath() { return localPdfPath; }
    public void setLocalPdfPath(String localPdfPath) { this.localPdfPath = localPdfPath; }

    public SignatureStatus getStatus() { return status; }
    public void setStatus(SignatureStatus status) { this.status = status; }

    public Instant getCreatedAt() { return createdAt; }
}
