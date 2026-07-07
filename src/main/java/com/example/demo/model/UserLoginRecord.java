package com.example.demo.model;

import java.time.LocalDate;
import java.time.Instant;
import java.time.ZoneOffset;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "user_login_record", uniqueConstraints = {
        @UniqueConstraint(name = "uk_user_login_record_user_login_date", columnNames = {"user_id", "login_date"})
}, indexes = {
        @Index(name = "idx_user_login_record_user_logged_in_at", columnList = "user_id, logged_in_at")
})
public class UserLoginRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "login_date", nullable = false, updatable = false)
    private LocalDate loginDate;

    @CreationTimestamp
    @Column(name = "logged_in_at", nullable = false, updatable = false)
    private Instant loggedInAt;

    @PrePersist
    void initializeLoginDate() {
        if (loginDate == null) {
            loginDate = LocalDate.now(ZoneOffset.UTC);
        }
    }
}
