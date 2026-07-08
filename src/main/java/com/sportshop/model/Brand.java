package com.sportshop.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "brands")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Brand {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    // URL thân thiện, vd /brands/nike
    @Column(unique = true, length = 180)
    private String slug;

    @Column(length = 500)
    private String description;

    private String website;

    private String logoUrl; // đường dẫn ảnh logo

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private BrandStatus status = BrandStatus.ACTIVE;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        if (this.status == null) this.status = BrandStatus.ACTIVE;
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public enum BrandStatus {
        ACTIVE, INACTIVE
    }
}