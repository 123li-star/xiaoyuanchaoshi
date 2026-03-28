package com.xiaoyuanchaoshi.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
public class SalesData {
    private BigDecimal totalSales;
    private Long totalOrders;
    private List<ProductSales> productSalesList;
    private Map<String, BigDecimal> dailySales;
    private Map<String, BigDecimal> weeklySales;
    private Map<String, BigDecimal> monthlySales;

    @Data
    public static class ProductSales {
        private Long productId;
        private String productName;
        private String productImage;
        private BigDecimal totalAmount;
        private Integer totalQuantity;
    }
}
