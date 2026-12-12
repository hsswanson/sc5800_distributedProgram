package com.marketplace.user.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "users",
        schema = "users"
)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotBlank
    @Column(nullable = false)
    private String name;

    @NotBlank
    @Email
    @Column(nullable = false)
    private String email;

    @Column
    private String phone;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(
            name = "preferred_contact_method",
            nullable = false
    )
    private ContactMethod preferredContactMethod;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(
            name = "preferred_payment_processor",
            nullable = false
    )
    private PaymentProcessor preferredPaymentProcessor;

    @NotNull
    @Column(
            name = "is_admin",
            nullable = false
    )
    private Boolean admin = false;

    @NotNull
    @Column(
            name = "created_at",
            nullable = false
    )
    private OffsetDateTime createdAt;

    protected User() {
        // Required by JPA.
    }

    public User(
            String name,
            String email,
            String phone,
            ContactMethod preferredContactMethod,
            PaymentProcessor preferredPaymentProcessor,
            Boolean admin
    ) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.preferredContactMethod = preferredContactMethod;
        this.preferredPaymentProcessor = preferredPaymentProcessor;
        this.admin = admin != null ? admin : false;
        this.createdAt = OffsetDateTime.now();
    }

    @PrePersist
    private void prepareForInsert() {
        if (admin == null) {
            admin = false;
        }

        if (createdAt == null) {
            createdAt = OffsetDateTime.now();
        }
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public ContactMethod getPreferredContactMethod() {
        return preferredContactMethod;
    }

    public PaymentProcessor getPreferredPaymentProcessor() {
        return preferredPaymentProcessor;
    }

    public Boolean getAdmin() {
        return admin;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}