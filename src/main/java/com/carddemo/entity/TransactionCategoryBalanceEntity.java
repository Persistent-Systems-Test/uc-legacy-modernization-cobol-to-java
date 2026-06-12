package com.carddemo.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "transaction_category_balances")
@IdClass(TransactionCategoryBalanceEntity.TransactionCategoryBalanceId.class)
public class TransactionCategoryBalanceEntity {

    @Id
    @Column(name = "account_id", nullable = false)
    private Long accountId;

    @Id
    @Column(name = "type_code", nullable = false, length = 2)
    private String typeCode;

    @Id
    @Column(name = "category_code", nullable = false)
    private Short categoryCode;

    @Column(name = "balance", nullable = false, precision = 15, scale = 2)
    private BigDecimal balance;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", insertable = false, updatable = false)
    private AccountEntity account;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "type_code", insertable = false, updatable = false)
    private TransactionTypeEntity transactionType;

    protected TransactionCategoryBalanceEntity() {}

    public Long getAccountId() { return accountId; }
    public void setAccountId(Long accountId) { this.accountId = accountId; }
    public String getTypeCode() { return typeCode; }
    public void setTypeCode(String typeCode) { this.typeCode = typeCode; }
    public Short getCategoryCode() { return categoryCode; }
    public void setCategoryCode(Short categoryCode) { this.categoryCode = categoryCode; }
    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public AccountEntity getAccount() { return account; }
    public TransactionTypeEntity getTransactionType() { return transactionType; }

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public static class TransactionCategoryBalanceId implements Serializable {
        private Long accountId;
        private String typeCode;
        private Short categoryCode;

        public TransactionCategoryBalanceId() {}

        public TransactionCategoryBalanceId(Long accountId, String typeCode, Short categoryCode) {
            this.accountId = accountId;
            this.typeCode = typeCode;
            this.categoryCode = categoryCode;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof TransactionCategoryBalanceId that)) return false;
            return Objects.equals(accountId, that.accountId)
                    && Objects.equals(typeCode, that.typeCode)
                    && Objects.equals(categoryCode, that.categoryCode);
        }

        @Override
        public int hashCode() {
            return Objects.hash(accountId, typeCode, categoryCode);
        }
    }
}
