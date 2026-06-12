package com.carddemo.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "pending_auth_summary")
public class PendingAuthSummaryEntity {

    @Id
    @Column(name = "account_id", nullable = false)
    private Long accountId;

    @Column(name = "pending_auth_count", nullable = false)
    private Integer pendingAuthCount;

    @Column(name = "total_pending_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalPendingAmount;

    @Column(name = "oldest_pending_amount", precision = 15, scale = 2)
    private BigDecimal oldestPendingAmount;

    @Column(name = "oldest_pending_date")
    private LocalDate oldestPendingDate;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", insertable = false, updatable = false)
    private AccountEntity account;

    @OneToMany(mappedBy = "pendingAuthSummary", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<PendingAuthDetailEntity> details;

    protected PendingAuthSummaryEntity() {}

    public Long getAccountId() { return accountId; }
    public void setAccountId(Long accountId) { this.accountId = accountId; }
    public Integer getPendingAuthCount() { return pendingAuthCount; }
    public void setPendingAuthCount(Integer pendingAuthCount) { this.pendingAuthCount = pendingAuthCount; }
    public BigDecimal getTotalPendingAmount() { return totalPendingAmount; }
    public void setTotalPendingAmount(BigDecimal totalPendingAmount) { this.totalPendingAmount = totalPendingAmount; }
    public BigDecimal getOldestPendingAmount() { return oldestPendingAmount; }
    public void setOldestPendingAmount(BigDecimal oldestPendingAmount) { this.oldestPendingAmount = oldestPendingAmount; }
    public LocalDate getOldestPendingDate() { return oldestPendingDate; }
    public void setOldestPendingDate(LocalDate oldestPendingDate) { this.oldestPendingDate = oldestPendingDate; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public AccountEntity getAccount() { return account; }
    public List<PendingAuthDetailEntity> getDetails() { return details; }
    public void setDetails(List<PendingAuthDetailEntity> details) { this.details = details; }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
