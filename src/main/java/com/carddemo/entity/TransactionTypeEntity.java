package com.carddemo.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "transaction_types")
public class TransactionTypeEntity {

    @Id
    @Column(name = "type_code", nullable = false, length = 2)
    private String typeCode;

    @Column(name = "description", nullable = false, length = 50)
    private String description;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "transactionType", fetch = FetchType.LAZY)
    private List<TransactionTypeCategoryEntity> categories;

    protected TransactionTypeEntity() {}

    public String getTypeCode() { return typeCode; }
    public void setTypeCode(String typeCode) { this.typeCode = typeCode; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public List<TransactionTypeCategoryEntity> getCategories() { return categories; }
    public void setCategories(List<TransactionTypeCategoryEntity> categories) { this.categories = categories; }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
