package com.company.cargoDocs.models;

import com.company.cargoDocs.models.enums.DocumentType;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "documents")
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "import_process_id")
    private ImportProcess importProcess;

    @Column(nullable = false)
    private String name;

    @Column
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DocumentType documentType;

    @Column(nullable = false)
    private String fileName;

    @Column(nullable = false)
    private String filePath;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "document")
    private List<DocumentVersion> versions = new ArrayList<>();

    public Document() { }

    public Document(
            ImportProcess importProcess,
            String name,
            String description,
            DocumentType documentType,
            String fileName,
            String filePath) {
        this.importProcess = importProcess;
        this.name = name;
        this.description = description;
        this.documentType = documentType;
        this.fileName = fileName;
        this.filePath = filePath;
    }

    public UUID getId() {
        return id;
    }

    public ImportProcess getImportProcess() {
        return importProcess;
    }

    public void setImportProcess(ImportProcess importProcess) {
        this.importProcess = importProcess;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public DocumentType getDocumentType() {
        return documentType;
    }

    public void setDocumentType(DocumentType documentType) {
        this.documentType = documentType;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }


    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public void updateFile(String newStoredFileName){
        this.fileName = newStoredFileName;
        this.filePath = newStoredFileName;
    }
}
