package com.carddemo.batch.model;

/**
 * Domain model representing a multi-record export record.
 * Maps to EXPORT-OUTPUT in CBEXPORT.cbl.
 * Record types: CUST, ACCT, XREF, TRAN, CARD
 */
public class ExportRecord {

    private int sequenceNumber;
    private String recordType;
    private String customerId;
    private String data;

    public ExportRecord() {
    }

    public int getSequenceNumber() {
        return sequenceNumber;
    }

    public void setSequenceNumber(int sequenceNumber) {
        this.sequenceNumber = sequenceNumber;
    }

    public String getRecordType() {
        return recordType;
    }

    public void setRecordType(String recordType) {
        this.recordType = recordType;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }
}
