package com.pos.model;

import java.util.ArrayList;
import java.util.List;

public class Transaction {
    private int transactionId;
    private int cashierId;
    private String cashierName;
    private String transactionDate;
    private double subtotal;
    private double tax;
    private double total;
    private String paymentMethod;
    private String status;
    private List<TransactionItem> items;

    public Transaction() {
        this.items = new ArrayList<>();
    }

    public Transaction(int transactionId, int cashierId, String cashierName, String transactionDate,
                       double subtotal, double tax, double total, String paymentMethod, String status) {
        this.transactionId = transactionId;
        this.cashierId = cashierId;
        this.cashierName = cashierName;
        this.transactionDate = transactionDate;
        this.subtotal = subtotal;
        this.tax = tax;
        this.total = total;
        this.paymentMethod = paymentMethod;
        this.status = status;
        this.items = new ArrayList<>();
    }

    // Getters and Setters
    public int getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(int transactionId) {
        this.transactionId = transactionId;
    }

    public int getCashierId() {
        return cashierId;
    }

    public void setCashierId(int cashierId) {
        this.cashierId = cashierId;
    }

    public String getCashierName() {
        return cashierName;
    }

    public void setCashierName(String cashierName) {
        this.cashierName = cashierName;
    }

    public String getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(String transactionDate) {
        this.transactionDate = transactionDate;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    public double getTax() {
        return tax;
    }

    public void setTax(double tax) {
        this.tax = tax;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<TransactionItem> getItems() {
        return items;
    }

    public void setItems(List<TransactionItem> items) {
        this.items = items;
    }

    public void addItem(TransactionItem item) {
        this.items.add(item);
    }
}
