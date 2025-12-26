package com.restaurant.domain.database;

import com.restaurant.domain.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:restaurant.db";
    private static DatabaseManager instance;

    private DatabaseManager() {
        initializeDatabase();
    }

    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    private void initializeDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS customers (
                    customer_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    phone TEXT NOT NULL,
                    email TEXT,
                    address TEXT,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS orders (
                    order_id TEXT PRIMARY KEY,
                    customer_id INTEGER,
                    order_type TEXT NOT NULL,
                    subtotal REAL NOT NULL,
                    discount_amount REAL DEFAULT 0,
                    discount_description TEXT,
                    total REAL NOT NULL,
                    payment_method TEXT NOT NULL,
                    payment_details TEXT,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS order_items (
                    item_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    order_id TEXT NOT NULL,
                    item_name TEXT NOT NULL,
                    item_description TEXT,
                    quantity INTEGER NOT NULL,
                    price REAL NOT NULL,
                    total REAL NOT NULL,
                    FOREIGN KEY (order_id) REFERENCES orders(order_id)
                )
            """);

            stmt.execute("CREATE INDEX IF NOT EXISTS idx_customer_name ON customers(name)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_customer_phone ON customers(phone)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_order_date ON orders(created_at)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_order_total ON orders(total)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_order_customer ON orders(customer_id)");

        } catch (SQLException e) {
            // Silent initialization - errors will be handled by calling code
        }
    }

    public int saveCustomer(Customer customer) throws SQLException {
        String sql = "INSERT INTO customers (name, phone, email, address) VALUES (?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, customer.getName());
            pstmt.setString(2, customer.getPhone());
            pstmt.setString(3, customer.getEmail());
            pstmt.setString(4, customer.getAddress());

            pstmt.executeUpdate();

            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT last_insert_rowid()")) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return -1;
    }

    public Customer getCustomerById(int customerId) throws SQLException {
        String sql = "SELECT * FROM customers WHERE customer_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Customer customer = new Customer();
                customer.setCustomerId(rs.getInt("customer_id"));
                customer.setName(rs.getString("name"));
                customer.setPhone(rs.getString("phone"));
                customer.setEmail(rs.getString("email"));
                customer.setAddress(rs.getString("address"));
                return customer;
            }
        }
        return null;
    }

    public List<Customer> searchCustomers(String searchTerm) throws SQLException {
        String sql = "SELECT * FROM customers WHERE name LIKE ? OR phone LIKE ? ORDER BY name ASC LIMIT 50";
        List<Customer> customers = new ArrayList<>();

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String prefixSearch = searchTerm + "%";
            pstmt.setString(1, prefixSearch);
            pstmt.setString(2, prefixSearch);

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Customer customer = new Customer();
                customer.setCustomerId(rs.getInt("customer_id"));
                customer.setName(rs.getString("name"));
                customer.setPhone(rs.getString("phone"));
                customer.setEmail(rs.getString("email"));
                customer.setAddress(rs.getString("address"));
                customers.add(customer);
            }
        }
        return customers;
    }

    public List<Customer> getAllCustomers() throws SQLException {
        String sql = "SELECT * FROM customers ORDER BY created_at DESC";
        List<Customer> customers = new ArrayList<>();

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Customer customer = new Customer();
                customer.setCustomerId(rs.getInt("customer_id"));
                customer.setName(rs.getString("name"));
                customer.setPhone(rs.getString("phone"));
                customer.setEmail(rs.getString("email"));
                customer.setAddress(rs.getString("address"));
                customers.add(customer);
            }
        }
        return customers;
    }

    public void saveOrder(Order order, Customer customer, double subtotal,
                          double discountAmount, String discountDesc,
                          double total, String paymentMethod, String paymentDetails) throws SQLException {

        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);

            String orderSql = """
                INSERT INTO orders (order_id, customer_id, order_type, subtotal, 
                                   discount_amount, discount_description, total, 
                                   payment_method, payment_details)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

            try (PreparedStatement pstmt = conn.prepareStatement(orderSql)) {
                pstmt.setString(1, order.getOrderId().toString());
                pstmt.setInt(2, customer.getCustomerId());
                pstmt.setString(3, order.getOrderType().name());
                pstmt.setDouble(4, subtotal);
                pstmt.setDouble(5, discountAmount);
                pstmt.setString(6, discountDesc);
                pstmt.setDouble(7, total);
                pstmt.setString(8, paymentMethod);
                pstmt.setString(9, paymentDetails);
                pstmt.executeUpdate();
            }

            String itemSql = """
                INSERT INTO order_items (order_id, item_name, item_description, 
                                        quantity, price, total)
                VALUES (?, ?, ?, ?, ?, ?)
            """;

            try (PreparedStatement pstmt = conn.prepareStatement(itemSql)) {
                for (OrderedItem item : order.getOrderedItems()) {
                    pstmt.setString(1, order.getOrderId().toString());
                    pstmt.setString(2, item.getItem().getName());
                    pstmt.setString(3, item.getDescription());
                    pstmt.setInt(4, item.getQuantity());
                    pstmt.setDouble(5, item.getItem().getPrice());
                    pstmt.setDouble(6, item.calculateTotal());
                    pstmt.executeUpdate();
                }
            }

            conn.commit();

        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public List<OrderRecord> getRecentOrders(int limit) throws SQLException {
        return getOrdersSorted("created_at DESC", limit);
    }
    
    public List<OrderRecord> getOrdersSortedByDateDesc(int limit) throws SQLException {
        return getOrdersSorted("o.created_at DESC", limit);
    }
    
    public List<OrderRecord> getOrdersSortedByDateAsc(int limit) throws SQLException {
        return getOrdersSorted("o.created_at ASC", limit);
    }
    
    public List<OrderRecord> getOrdersSortedByTotalDesc(int limit) throws SQLException {
        return getOrdersSorted("o.total DESC", limit);
    }
    
    public List<OrderRecord> getOrdersSortedByTotalAsc(int limit) throws SQLException {
        return getOrdersSorted("o.total ASC", limit);
    }
    
    public List<OrderRecord> getOrdersSortedByCustomerName(int limit) throws SQLException {
        return getOrdersSorted("c.name ASC", limit);
    }
    
    public List<OrderRecord> getOrdersSortedByOrderType(int limit) throws SQLException {
        return getOrdersSorted("o.order_type ASC", limit);
    }
    
    private List<OrderRecord> getOrdersSorted(String orderBy, int limit) throws SQLException {
        String sql = """
            SELECT o.*, c.name as customer_name, c.phone as customer_phone
            FROM orders o
            LEFT JOIN customers c ON o.customer_id = c.customer_id
            ORDER BY %s
            LIMIT ?
        """.formatted(orderBy);

        List<OrderRecord> orders = new ArrayList<>();

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, limit);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                OrderRecord record = new OrderRecord();
                record.orderId = rs.getString("order_id");
                record.customerName = rs.getString("customer_name");
                record.customerPhone = rs.getString("customer_phone");
                record.orderType = rs.getString("order_type");
                record.total = rs.getDouble("total");
                record.paymentMethod = rs.getString("payment_method");
                record.createdAt = rs.getString("created_at");
                orders.add(record);
            }
        }
        return orders;
    }
    
    public int getOrderCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM orders";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }
    
    public double getTotalRevenue() throws SQLException {
        String sql = "SELECT COALESCE(SUM(total), 0) FROM orders";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        }
        return 0;
    }
    
    public double getAverageOrderValue() throws SQLException {
        String sql = "SELECT COALESCE(AVG(total), 0) FROM orders";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        }
        return 0;
    }

    public static class OrderRecord {
        public String orderId;
        public String customerName;
        public String customerPhone;
        public String orderType;
        public double total;
        public String paymentMethod;
        public String createdAt;
    }
}
