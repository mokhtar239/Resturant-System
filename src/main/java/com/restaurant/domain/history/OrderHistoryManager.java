package com.restaurant.domain.history;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public class OrderHistoryManager {
    
    private List<OrderHistoryRecord> orderHistory;
    private static OrderHistoryManager instance;
    
    private OrderHistoryManager() {
        orderHistory = new ArrayList<>();
    }
    
    public static OrderHistoryManager getInstance() {
        if (instance == null) {
            instance = new OrderHistoryManager();
        }
        return instance;
    }
    
    public void addOrder(OrderHistoryRecord record) {
        orderHistory.add(record);
    }
    
    public OrderHistoryRecord createOrder(String customerName, String orderType, 
                                          double total, String paymentMethod, 
                                          List<String> items) {
        OrderHistoryRecord record = new OrderHistoryRecord(
            UUID.randomUUID().toString(),
            customerName,
            orderType,
            total,
            paymentMethod,
            items,
            LocalDateTime.now()
        );
        orderHistory.add(record);
        return record;
    }
    
    public List<OrderHistoryRecord> getOrdersSortedByDate() {
        List<OrderHistoryRecord> sorted = new ArrayList<>(orderHistory);
        Collections.sort(sorted, Comparator.comparing(OrderHistoryRecord::getOrderDate).reversed());
        return sorted;
    }
    
    public List<OrderHistoryRecord> getOrdersSortedByDateAscending() {
        List<OrderHistoryRecord> sorted = new ArrayList<>(orderHistory);
        Collections.sort(sorted, Comparator.comparing(OrderHistoryRecord::getOrderDate));
        return sorted;
    }
    
    public List<OrderHistoryRecord> getOrdersSortedByTotal() {
        List<OrderHistoryRecord> sorted = new ArrayList<>(orderHistory);
        Collections.sort(sorted, Comparator.comparing(OrderHistoryRecord::getTotal).reversed());
        return sorted;
    }
    
    public List<OrderHistoryRecord> getOrdersSortedByTotalAscending() {
        List<OrderHistoryRecord> sorted = new ArrayList<>(orderHistory);
        Collections.sort(sorted, Comparator.comparing(OrderHistoryRecord::getTotal));
        return sorted;
    }
    
    public List<OrderHistoryRecord> getOrdersSortedByCustomerName() {
        List<OrderHistoryRecord> sorted = new ArrayList<>(orderHistory);
        Collections.sort(sorted, Comparator.comparing(OrderHistoryRecord::getCustomerName, 
            String.CASE_INSENSITIVE_ORDER));
        return sorted;
    }
    
    public List<OrderHistoryRecord> getOrdersSortedByOrderType() {
        List<OrderHistoryRecord> sorted = new ArrayList<>(orderHistory);
        Collections.sort(sorted, Comparator.comparing(OrderHistoryRecord::getOrderType));
        return sorted;
    }
    
    public List<OrderHistoryRecord> getOrdersByCustomer(String customerName) {
        List<OrderHistoryRecord> results = new ArrayList<>();
        for (OrderHistoryRecord record : orderHistory) {
            if (record.getCustomerName().equalsIgnoreCase(customerName)) {
                results.add(record);
            }
        }
        Collections.sort(results, Comparator.comparing(OrderHistoryRecord::getOrderDate).reversed());
        return results;
    }
    
    public double getTotalRevenue() {
        double total = 0;
        for (OrderHistoryRecord record : orderHistory) {
            total += record.getTotal();
        }
        return total;
    }
    
    public int getOrderCount() {
        return orderHistory.size();
    }
    
    public double getAverageOrderValue() {
        if (orderHistory.isEmpty()) return 0;
        return getTotalRevenue() / orderHistory.size();
    }
    
    public List<OrderHistoryRecord> getTopOrders(int n) {
        List<OrderHistoryRecord> sorted = getOrdersSortedByTotal();
        return sorted.subList(0, Math.min(n, sorted.size()));
    }
    
    public void clearHistory() {
        orderHistory.clear();
    }
    
    public static class OrderHistoryRecord {
        private String orderId;
        private String customerName;
        private String orderType;
        private double total;
        private String paymentMethod;
        private List<String> items;
        private LocalDateTime orderDate;
        
        public OrderHistoryRecord(String orderId, String customerName, String orderType,
                                  double total, String paymentMethod, List<String> items,
                                  LocalDateTime orderDate) {
            this.orderId = orderId;
            this.customerName = customerName;
            this.orderType = orderType;
            this.total = total;
            this.paymentMethod = paymentMethod;
            this.items = new ArrayList<>(items);
            this.orderDate = orderDate;
        }
        
        public String getOrderId() { return orderId; }
        public String getCustomerName() { return customerName; }
        public String getOrderType() { return orderType; }
        public double getTotal() { return total; }
        public String getPaymentMethod() { return paymentMethod; }
        public List<String> getItems() { return new ArrayList<>(items); }
        public LocalDateTime getOrderDate() { return orderDate; }
        
        public String getFormattedDate() {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            return orderDate.format(formatter);
        }
        
        @Override
        public String toString() {
            return String.format("Order[%s] - %s | %s | $%.2f | %s | %s",
                orderId.substring(0, 8),
                customerName,
                orderType,
                total,
                paymentMethod,
                getFormattedDate());
        }
    }
}
