package com.carddemo.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "disclosure_groups")
@IdClass(DisclosureGroupEntity.DisclosureGroupId.class)
public class DisclosureGroupEntity {

    @Id
    @Column(name = "account_group_id", nullable = false, length = 10)
    private String accountGroupId;

    @Id
    @Column(name = "transaction_type_code", nullable = false, length = 2)
    private String transactionTypeCode;

    @Id
    @Column(name = "transaction_category_code", nullable = false)
    private Short transactionCategoryCode;

    @Column(name = "interest_rate", nullable = false, precision = 6, scale = 2)
    private BigDecimal interestRate;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction_type_code", insertable = false, updatable = false)
    private TransactionTypeEntity transactionType;

    protected DisclosureGroupEntity() {}

    public String getAccountGroupId() { return accountGroupId; }
    public void setAccountGroupId(String accountGroupId) { this.accountGroupId = accountGroupId; }
    public String getTransactionTypeCode() { return transactionTypeCode; }
    public void setTransactionTypeCode(String transactionTypeCode) { this.transactionTypeCode = transactionTypeCode; }
    public Short getTransactionCategoryCode() { return transactionCategoryCode; }
    public void setTransactionCategoryCode(Short transactionCategoryCode) { this.transactionCategoryCode = transactionCategoryCode; }
    public BigDecimal getInterestRate() { return interestRate; }
    public void setInterestRate(BigDecimal interestRate) { this.interestRate = interestRate; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public TransactionTypeEntity getTransactionType() { return transactionType; }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public static class DisclosureGroupId implements Serializable {
        private String accountGroupId;
        private String transactionTypeCode;
        private Short transactionCategoryCode;

        public DisclosureGroupId() {}

        public DisclosureGroupId(String accountGroupId, String transactionTypeCode, Short transactionCategoryCode) {
            this.accountGroupId = accountGroupId;
            this.transactionTypeCode = transactionTypeCode;
            this.transactionCategoryCode = transactionCategoryCode;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof DisclosureGroupId that)) return false;
            return Objects.equals(accountGroupId, that.accountGroupId)
                    && Objects.equals(transactionTypeCode, that.transactionTypeCode)
                    && Objects.equals(transactionCategoryCode, that.transactionCategoryCode);
        }

        @Override
        public int hashCode() {
            return Objects.hash(accountGroupId, transactionTypeCode, transactionCategoryCode);
        }
    }
}
