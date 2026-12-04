package com.company.cargoDocs.models;

import com.company.cargoDocs.models.enums.ActionImportProcess;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "import_process_history")
public class ImportProcessHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "import_process_id", nullable = false)
    private ImportProcess importProcess;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ActionImportProcess action;

    @Column
    private String description;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    public ImportProcessHistory() { }

    public ImportProcessHistory(
            ImportProcess importProcess,
            User user,
            ActionImportProcess action,
            String description) {
        this.importProcess = importProcess;
        this.user = user;
        this.action = action;
        this.description = description;
    }

    public UUID getId() {
        return id;
    }

    public ImportProcess getImportProcess() {
        return importProcess;
    }

    public User getUser() {
        return user;
    }

    public ActionImportProcess getAction() {
        return action;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
