package com.texasbbq.curiosity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "curiosities")
public class Curiosity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    public UUID id;

    @Column(name = "title", nullable = false, length = 180)
    public String title;

    @Column(name = "body", nullable = false, columnDefinition = "TEXT")
    public String body;

    @Column(name = "category", nullable = false, length = 80)
    public String category;

    @Column(name = "icon", nullable = false, length = 20)
    public String icon;

    @Column(name = "created_at", nullable = false)
    public OffsetDateTime createdAt;
}
