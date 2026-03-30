package com.excel.ai.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 电商数据模型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ECommerceData {
    private String orderId;
    private String userId;
    private String userName;
    private BigDecimal amount;
    private Integer quantity;
    private String productCategory;
    private String productName;
    private LocalDateTime orderTime;
    private String orderStatus;
    private String paymentMethod;
    private String region;
    private BigDecimal discount;
    private BigDecimal shippingFee;
}
