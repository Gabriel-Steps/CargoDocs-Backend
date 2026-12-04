package com.company.cargoDocs.models;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "document_versions",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"document_id", "version_number"}
                )
        })
public class DocumentVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "document_id", nullable = false)
    private Document document;

    @Column(nullable = false)
    private Integer versionNumber;

    @Column(nullable = false)
    private String fileName;

    @Column(nullable = false)
    private String filePath;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    public DocumentVersion() { }

    public DocumentVersion(
            Document document,
            Integer versionNumber,
            String fileName,
            String filePath) {
        this.document = document;
        this.versionNumber = versionNumber;
        this.fileName = fileName;
        this.filePath = filePath;
        this.createdAt = LocalDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public Document getDocument() {
        return document;
    }

    public Integer getVersionNumber() {
        return versionNumber;
    }

    public String getFileName() {
        return fileName;
    }

    public String getFilePath() {
        return filePath;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
