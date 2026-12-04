package com.company.cargoDocs.models;

import com.company.cargoDocs.dtos.userDtos.request.UpdateUserDto;
import com.company.cargoDocs.models.enums.Role;
import com.company.cargoDocs.models.enums.UserStatus;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserStatus status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public User(){ }

    public User(
            String name,
            String email,
            String password){
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = Role.OPERATOR;
        this.status = UserStatus.ACTIVE;
    }


    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public UUID getId() {
        return id;
    }

    public Role getRole() {
        return role;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }


    public UserStatus getStatus() {
        return status;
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

    public void update(UpdateUserDto dto){
        this.name = dto.name();
        this.email = dto.email();
    }

    public void onUpdateStatus(UserStatus status){
        this.status = status;
    }

    public void onUpdateRole(Role role){
        this.role = role;
    }
}
