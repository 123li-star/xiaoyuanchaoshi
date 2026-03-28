package com.xiaoyuanchaoshi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xiaoyuanchaoshi.dto.SalesData;
import com.xiaoyuanchaoshi.entity.Order;
import com.xiaoyuanchaoshi.entity.OrderItem;
import com.xiaoyuanchaoshi.mapper.OrderItemMapper;
import com.xiaoyuanchaoshi.mapper.OrderMapper;
import com.xiaoyuanchaoshi.service.SalesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SalesServiceImpl implements SalesService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM");

    @Override
    public SalesData getSalesStatistics() {
        SalesData salesData = new SalesData();

        LambdaQueryWrapper<Order> orderWrapper = new LambdaQueryWrapper<>();
        orderWrapper.eq(Order::getStatus, 3);
        List<Order> completedOrders = orderMapper.selectList(orderWrapper);

        BigDecimal totalSales = completedOrders.stream()
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        salesData.setTotalSales(totalSales);
        salesData.setTotalOrders((long) completedOrders.size());

        List<Long> orderIds = completedOrders.stream().map(Order::getId).collect(Collectors.toList());
        if (!orderIds.isEmpty()) {
            LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
            itemWrapper.in(OrderItem::getOrderId, orderIds);
            List<OrderItem> orderItems = orderItemMapper.selectList(itemWrapper);

            Map<Long, List<OrderItem>> productGroup = orderItems.stream()
                    .collect(Collectors.groupingBy(OrderItem::getProductId));

            List<SalesData.ProductSales> productSalesList = new ArrayList<>();
            for (Map.Entry<Long, List<OrderItem>> entry : productGroup.entrySet()) {
                SalesData.ProductSales productSales = new SalesData.ProductSales();
                List<OrderItem> items = entry.getValue();
                OrderItem firstItem = items.get(0);
                productSales.setProductId(firstItem.getProductId());
                productSales.setProductName(firstItem.getProductName());
                productSales.setProductImage(firstItem.getProductImage());
                productSales.setTotalQuantity(items.stream().mapToInt(OrderItem::getQuantity).sum());
                productSales.setTotalAmount(items.stream()
                        .map(OrderItem::getTotalPrice)
                        .reduce(BigDecimal.ZERO, BigDecimal::add));
                productSalesList.add(productSales);
            }
            productSalesList.sort((a, b) -> b.getTotalAmount().compareTo(a.getTotalAmount()));
            salesData.setProductSalesList(productSalesList);
        } else {
            salesData.setProductSalesList(new ArrayList<>());
        }

        salesData.setDailySales(getDailySales(completedOrders));
        salesData.setWeeklySales(getWeeklySales(completedOrders));
        salesData.setMonthlySales(getMonthlySales(completedOrders));

        return salesData;
    }

    private Map<String, BigDecimal> getDailySales(List<Order> orders) {
        Map<String, BigDecimal> result = new LinkedHashMap<>();
        LocalDate today = LocalDate.now();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            String dateStr = date.format(DATE_FORMATTER);
            BigDecimal total = orders.stream()
                    .filter(o -> o.getCreateTime() != null &&
                            o.getCreateTime().toLocalDate().equals(date))
                    .map(Order::getTotalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            result.put(dateStr, total);
        }
        return result;
    }

    private Map<String, BigDecimal> getWeeklySales(List<Order> orders) {
        Map<String, BigDecimal> result = new LinkedHashMap<>();
        LocalDate today = LocalDate.now();
        for (int i = 3; i >= 0; i--) {
            LocalDate weekStart = today.minusWeeks(i).with(TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY));
            LocalDate weekEnd = weekStart.plusDays(6);
            String weekLabel = weekStart.format(DATE_FORMATTER) + "~" + weekEnd.format(DATE_FORMATTER);
            BigDecimal total = orders.stream()
                    .filter(o -> o.getCreateTime() != null)
                    .filter(o -> {
                        LocalDate orderDate = o.getCreateTime().toLocalDate();
                        return !orderDate.isBefore(weekStart) && !orderDate.isAfter(weekEnd);
                    })
                    .map(Order::getTotalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            result.put(weekLabel, total);
        }
        return result;
    }

    private Map<String, BigDecimal> getMonthlySales(List<Order> orders) {
        Map<String, BigDecimal> result = new LinkedHashMap<>();
        LocalDate today = LocalDate.now();
        for (int i = 5; i >= 0; i--) {
            LocalDate month = today.minusMonths(i);
            String monthLabel = month.format(MONTH_FORMATTER);
            LocalDate monthStart = month.with(TemporalAdjusters.firstDayOfMonth());
            LocalDate monthEnd = month.with(TemporalAdjusters.lastDayOfMonth());
            BigDecimal total = orders.stream()
                    .filter(o -> o.getCreateTime() != null)
                    .filter(o -> {
                        LocalDate orderDate = o.getCreateTime().toLocalDate();
                        return !orderDate.isBefore(monthStart) && !orderDate.isAfter(monthEnd);
                    })
                    .map(Order::getTotalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            result.put(monthLabel, total);
        }
        return result;
    }
}
