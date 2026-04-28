package com.traffic.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

// ═══════════════════════════════════════════════════════════════════════
//  OOP — INHERITANCE:
//  BaseEntity holds id + registeredAt so Vehicle (and any future entity)
//  doesn't duplicate those fields — promotes DRY and reuse.
// ═══════════════════════════════════════════════════════════════════════
@MappedSuperclass
public abstract class BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "registered_at", nullable = false, updatable = false)
    private LocalDateTime registeredAt = LocalDateTime.now();

    public Long          getId()                          { return id; }
    public LocalDateTime getRegisteredAt()                { return registeredAt; }
    public void          setRegisteredAt(LocalDateTime v) { this.registeredAt = v; }
}
