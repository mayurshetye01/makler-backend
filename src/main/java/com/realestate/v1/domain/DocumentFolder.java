package com.realestate.v1.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "document_folders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentFolder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Null if not (yet) linked to a Property. */
    private Long propertyId;

    /** Freeform name used when propertyId is null. */
    @Column(columnDefinition = "TEXT")
    private String label;

    @Column(nullable = false, unique = true)
    private String token;

    @Column(nullable = false)
    private boolean active;

    @CreationTimestamp
    private Instant createdAt;
}
