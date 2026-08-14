package com.lottery.admin.user.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "users", uniqueConstraints = {
        @UniqueConstraint(name = "uk_users_username", columnNames = "username"),
        @UniqueConstraint(name = "uk_users_phone", columnNames = "phone")
})
public class UserEntity {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false, length = 50) private String username;
    @Column(nullable = false, length = 20) private String phone;
    @JsonIgnore @Column(name = "password_hash", nullable = false, length = 100) private String passwordHash;
    @Column(length = 80) private String nickname;
    @Column(name = "avatar_url", length = 500) private String avatarUrl;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30) private UserRole role;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30) private UserStatus status;
    @Column(name = "token_version", nullable = false) private Integer tokenVersion = 0;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;
    @Version @Column(nullable = false) private Long version;

    @PrePersist void onCreate() { if (createdAt == null) createdAt = Instant.now(); if (updatedAt == null) updatedAt = createdAt; if (tokenVersion == null) tokenVersion = 0; }
    @PreUpdate void onUpdate() { updatedAt = Instant.now(); }

    public UUID getId() { return id; } public String getUsername() { return username; } public void setUsername(String v) { username = v; }
    public String getPhone() { return phone; } public void setPhone(String v) { phone = v; } public String getPasswordHash() { return passwordHash; } public void setPasswordHash(String v) { passwordHash = v; }
    public String getNickname() { return nickname; } public void setNickname(String v) { nickname = v; } public String getAvatarUrl() { return avatarUrl; } public void setAvatarUrl(String v) { avatarUrl = v; }
    public UserRole getRole() { return role; } public void setRole(UserRole v) { role = v; } public UserStatus getStatus() { return status; } public void setStatus(UserStatus v) { status = v; }
    public Integer getTokenVersion() { return tokenVersion; } public void setTokenVersion(Integer v) { tokenVersion = v; }
    public Instant getCreatedAt() { return createdAt; } public Instant getUpdatedAt() { return updatedAt; } public Long getVersion() { return version; }
}
