package com.carddemo.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "transaction_type_categories")
@IdClass(TransactionTypeCategoryEntity.TransactionTypeCategoryId.class)
public class TransactionTypeCategoryEntity {

    @Id
    @Column(name = "type_code", nullable = false, length = 2)
    private String typeCode;

    @Id
    @Column(name = "category_code", nullable = false)
    private Short categoryCode;

    @Column(name = "description", nullable = false, length = 50)
    private String description;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "type_code", insertable = false, updatable = false)
    private TransactionTypeEntity transactionType;

    protected TransactionTypeCategoryEntity() {}

    public String getTypeCode() { return typeCode; }
    public void setTypeCode(String typeCode) { this.typeCode = typeCode; }
    public Short getCategoryCode() { return categoryCode; }
    public void setCategoryCode(Short categoryCode) { this.categoryCode = categoryCode; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public TransactionTypeEntity getTransactionType() { return transactionType; }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public static class TransactionTypeCategoryId implements Serializable {
        private String typeCode;
        private Short categoryCode;

        public TransactionTypeCategoryId() {}

        public TransactionTypeCategoryId(String typeCode, Short categoryCode) {
            this.typeCode = typeCode;
            this.categoryCode = categoryCode;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof TransactionTypeCategoryId that)) return false;
            return Objects.equals(typeCode, that.typeCode) && Objects.equals(categoryCode, that.categoryCode);
        }

        @Override
        public int hashCode() {
            return Objects.hash(typeCode, categoryCode);
        }
    }
}
