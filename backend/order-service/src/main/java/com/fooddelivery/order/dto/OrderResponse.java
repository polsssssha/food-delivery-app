package com.fooddelivery.order.dto;

public class OrderResponse {
    private Long orderId;
    private String status;
    private Double total;

    public OrderResponse() {}

    public OrderResponse(Long orderId, String status, Double total) {
        this.orderId = orderId;
        this.status = status;
        this.total = total;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Double getTotal() {
        return total;
    }

    public void setTotal(Double total) {
        this.total = total;
    }
}