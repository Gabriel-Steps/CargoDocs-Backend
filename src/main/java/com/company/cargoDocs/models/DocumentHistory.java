package com.company.cargoDocs.models;

import com.company.cargoDocs.models.enums.ActionDocument;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "document_history")
public class DocumentHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "document_id", nullable = false)
    private Document document;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ActionDocument action;

    @Column
    private String description;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    public DocumentHistory() { }

    public DocumentHistory(
            Document document,
            User user,
            ActionDocument action,
            String description) {
        this.document = document;
        this.user = user;
        this.action = action;
        this.description = description;
    }

    public UUID getId() {
        return id;
    }

    public Document getDocument() {
        return document;
    }

    public User getUser() {
        return user;
    }

    public ActionDocument getAction() {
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
