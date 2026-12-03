package com.ndaganiagrovet.pos.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a point-of-sale transaction mapped to the sales table.
 */
public class Sale {

    private int saleId;
    private int userId;
    private LocalDateTime saleTime;
    private PaymentMethod paymentMethod;
    private String mpesaCode;
    private BigDecimal total;
    private List<SaleItem> items = new ArrayList<>();

    public Sale() {
    }

    public Sale(int saleId, int userId, LocalDateTime saleTime, PaymentMethod paymentMethod,
                String mpesaCode, BigDecimal total) {
        this.saleId = saleId;
        this.userId = userId;
        this.saleTime = saleTime;
        this.paymentMethod = paymentMethod;
        this.mpesaCode = mpesaCode;
        this.total = total;
    }

    public Sale(int userId, LocalDateTime saleTime, PaymentMethod paymentMethod,
                String mpesaCode, BigDecimal total, List<SaleItem> items) {
        this.userId = userId;
        this.saleTime = saleTime;
        this.paymentMethod = paymentMethod;
        this.mpesaCode = mpesaCode;
        this.total = total;
        if (items != null) {
            this.items = new ArrayList<>(items);
        }
    }

    public int getSaleId() {
        return saleId;
    }

    public void setSaleId(int saleId) {
        this.saleId = saleId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public LocalDateTime getSaleTime() {
        return saleTime;
    }

    public void setSaleTime(LocalDateTime saleTime) {
        this.saleTime = saleTime;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getMpesaCode() {
        return mpesaCode;
    }

    public void setMpesaCode(String mpesaCode) {
        this.mpesaCode = mpesaCode;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public List<SaleItem> getItems() {
        return items;
    }

    public void setItems(List<SaleItem> items) {
        this.items = items == null ? new ArrayList<>() : new ArrayList<>(items);
    }

    @Override
    public String toString() {
        return "Sale{"
                + "saleId=" + saleId
                + ", userId=" + userId
                + ", saleTime=" + saleTime
                + ", paymentMethod=" + paymentMethod
                + ", mpesaCode='" + mpesaCode + '\''
                + ", total=" + total
                + ", itemCount=" + items.size()
                + '}';
    }
}
