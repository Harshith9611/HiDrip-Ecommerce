package com.hidrip.model;

public class OrderItem {

    private int orderItemId;

    private int orderId;

    private int productId;

    private int quantity;

    private double unitPrice;

    private Product product;

    private String sizeLabel;



    // =========================================
    // DEFAULT CONSTRUCTOR
    // =========================================

    public OrderItem() {

    }



    // =========================================
    // GETTERS & SETTERS
    // =========================================

    public int getOrderItemId() {

        return orderItemId;
    }

    public void setOrderItemId(int orderItemId) {

        this.orderItemId = orderItemId;
    }



    public int getOrderId() {

        return orderId;
    }

    public void setOrderId(int orderId) {

        this.orderId = orderId;
    }



    public int getProductId() {

        return productId;
    }

    public void setProductId(int productId) {

        this.productId = productId;
    }



    public int getQuantity() {

        return quantity;
    }

    public void setQuantity(int quantity) {

        this.quantity = quantity;
    }



    public double getUnitPrice() {

        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {

        this.unitPrice = unitPrice;
    }



    public Product getProduct() {

        return product;
    }

    public void setProduct(Product product) {

        this.product = product;
    }



    // =========================================
    // TOTAL PRICE
    // =========================================

    public double getTotalPrice() {

        return unitPrice * quantity;
    }

    public String getSizeLabel() {
        return sizeLabel;
    }

    public void setSizeLabel(String sizeLabel) {
        this.sizeLabel = sizeLabel;
    }

}
