package com.example.auth2.model;

import jakarta.persistence.*;

@Entity
@Table(name = "auth_providers")
public class AuthProvider {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Provider provider;

    @Column(nullable = false)
    private String providerUserId;
    private String providerEmail;

    public enum Provider {
        GOOGLE, GITHUB
    }

    // Getters and setters omitted for brevity
}
