package com.hidrip.model;

import java.sql.Timestamp;

public class InventoryHistory {
    private int historyId;
    private int productId;
    private String sizeLabel;
    private int oldQty;
    private int newQty;
    private String actionBy;
    private String adjustmentType;
    private String remarks;
    private Timestamp createdAt;

    public InventoryHistory() {}

    public InventoryHistory(int historyId, int productId, String sizeLabel, int oldQty, int newQty, String actionBy, String adjustmentType, String remarks, Timestamp createdAt) {
        this.historyId = historyId;
        this.productId = productId;
        this.sizeLabel = sizeLabel;
        this.oldQty = oldQty;
        this.newQty = newQty;
        this.actionBy = actionBy;
        this.adjustmentType = adjustmentType;
        this.remarks = remarks;
        this.createdAt = createdAt;
    }

    public int getHistoryId() {
        return historyId;
    }

    public void setHistoryId(int historyId) {
        this.historyId = historyId;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getSizeLabel() {
        return sizeLabel;
    }

    public void setSizeLabel(String sizeLabel) {
        this.sizeLabel = sizeLabel;
    }

    public int getOldQty() {
        return oldQty;
    }

    public void setOldQty(int oldQty) {
        this.oldQty = oldQty;
    }

    public int getNewQty() {
        return newQty;
    }

    public void setNewQty(int newQty) {
        this.newQty = newQty;
    }

    public String getActionBy() {
        return actionBy;
    }

    public void setActionBy(String actionBy) {
        this.actionBy = actionBy;
    }

    public String getAdjustmentType() {
        return adjustmentType;
    }

    public void setAdjustmentType(String adjustmentType) {
        this.adjustmentType = adjustmentType;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
