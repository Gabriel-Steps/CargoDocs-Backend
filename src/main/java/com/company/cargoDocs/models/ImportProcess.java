package com.company.cargoDocs.models;

import com.company.cargoDocs.dtos.importProcessDtos.request.UpdateImportProcessDto;
import com.company.cargoDocs.exceptions.customExceptions.InvalidStatusException;
import com.company.cargoDocs.models.enums.ImportProcessStatus;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "import_process")
public class ImportProcess {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 50)
    private String processNumber;

    @Column
    private String description;

    @Column(nullable = false)
    private String importerName;

    @Column(nullable = false)
    private String exporterName;

    @Column(nullable = false)
    private String originCountry;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ImportProcessStatus status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public ImportProcess() { }

    public ImportProcess(
            String processNumber,
            String description,
            String importerName,
            String exporterName,
            String originCountry) {
        this.processNumber = processNumber;
        this.description = description;
        this.importerName = importerName;
        this.exporterName = exporterName;
        this.originCountry = originCountry;
        this.status = ImportProcessStatus.IN_PROGRESS;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    public UUID getId() {
        return id;
    }

    public String getProcessNumber() {
        return processNumber;
    }

    public void setProcessNumber(String processNumber) {
        this.processNumber = processNumber;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImporterName() {
        return importerName;
    }

    public void setImporterName(String importerName) {
        this.importerName = importerName;
    }

    public String getExporterName() {
        return exporterName;
    }

    public void setExporterName(String exporterName) {
        this.exporterName = exporterName;
    }

    public String getOriginCountry() {
        return originCountry;
    }

    public void setOriginCountry(String originCountry) {
        this.originCountry = originCountry;
    }

    public ImportProcessStatus getStatus() {
        return status;
    }

    public void setStatus(ImportProcessStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public void onComplete(){
        this.status = ImportProcessStatus.COMPLETED;
        this.updatedAt = LocalDateTime.now();
    }

    public void onCancel(){
        this.status = ImportProcessStatus.CANCELLED;
        this.updatedAt = LocalDateTime.now();
    }

    public void onUpdate(UpdateImportProcessDto dto){
        this.description = dto.description();
        this.importerName = dto.importerName();
        this.exporterName = dto.exporterName();
        this.originCountry = dto.originCountry();
        this.updatedAt = LocalDateTime.now();
    }

    public void updateStatus(ImportProcessStatus newStatus) {
        if (this.status != ImportProcessStatus.IN_PROGRESS) {
            throw new InvalidStatusException(
                    "Não é possível alterar o status atual do processo."
            );
        }

        switch (newStatus) {
            case COMPLETED -> onComplete();
            case CANCELLED -> onCancel();
            default -> throw new InvalidStatusException(
                    "Transição de status inválida."
            );
        }
    }
}
