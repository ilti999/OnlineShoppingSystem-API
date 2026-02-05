package com.example.onlineshoppingapi;

import org.springframework.stereotype.Repository;

import java.sql.*;
        import java.util.ArrayList;
import java.util.List;

@Repository
public class CustomerRepository {

    private final String url = "jdbc:postgresql://localhost:5432/shopping_system";
    private final String user = "postgres";
    private final String password = "9999";

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public List<Customer> getAll() throws SQLException {
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT id, name, email FROM customers";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                customers.add(new Customer(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getString("email")
                ));
            }
        }
        return customers;
    }
}
