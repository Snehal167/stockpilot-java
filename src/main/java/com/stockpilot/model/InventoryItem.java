package com.stockpilot.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class InventoryItem {
    private long id;
    private String itemName;
    private String category;
    private int quantity;
    private BigDecimal unitPrice;
    private int minStock;
    private Timestamp createdAt;

    public InventoryItem(long id, String itemName, String category, int quantity,
                         BigDecimal unitPrice, int minStock, Timestamp createdAt) {
        this.id = id; this.itemName = itemName; this.category = category;
        this.quantity = quantity; this.unitPrice = unitPrice;
        this.minStock = minStock; this.createdAt = createdAt;
    }
    public long getId() { return id; }
    public String getItemName() { return itemName; }
    public String getCategory() { return category; }
    public int getQuantity() { return quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public int getMinStock() { return minStock; }
    public Timestamp getCreatedAt() { return createdAt; }
}
