package com.realestate.document;

import com.realestate.property.Property;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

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

    /** Absolute or relative path of the filled PDF on the local filesystem (MVP) */
    private String localPdfPath;

    /** Document ID returned by Skribble after creating a signature request */
    private String skribbleDocumentId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SignatureStatus status = SignatureStatus.PENDING;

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

    public String getLocalPdfPath() { return localPdfPath; }
    public void setLocalPdfPath(String localPdfPath) { this.localPdfPath = localPdfPath; }

    public String getSkribbleDocumentId() { return skribbleDocumentId; }
    public void setSkribbleDocumentId(String skribbleDocumentId) { this.skribbleDocumentId = skribbleDocumentId; }

    public SignatureStatus getStatus() { return status; }
    public void setStatus(SignatureStatus status) { this.status = status; }

    public Instant getCreatedAt() { return createdAt; }
}

