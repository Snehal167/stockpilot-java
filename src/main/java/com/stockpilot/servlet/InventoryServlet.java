package com.stockpilot.servlet;

import com.stockpilot.config.DBConnection;
import com.stockpilot.model.InventoryItem;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/inventory")
public class InventoryServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try (Connection con = DBConnection.getConnection()) {
            List<InventoryItem> items = new ArrayList<>();
            String sql = "SELECT id,item_name,category,quantity,unit_price,min_stock,created_at FROM inventory_items ORDER BY created_at DESC";
            try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) items.add(new InventoryItem(rs.getLong("id"), rs.getString("item_name"),
                        rs.getString("category"), rs.getInt("quantity"), rs.getBigDecimal("unit_price"),
                        rs.getInt("min_stock"), rs.getTimestamp("created_at")));
            }
            req.setAttribute("items", items);
            req.setAttribute("totalProducts", scalarInt(con, "SELECT COUNT(*) FROM inventory_items"));
            req.setAttribute("totalUnits", scalarInt(con, "SELECT COALESCE(SUM(quantity),0) FROM inventory_items"));
            req.setAttribute("lowStockCount", scalarInt(con, "SELECT COUNT(*) FROM inventory_items WHERE quantity <= min_stock"));
            try (PreparedStatement ps = con.prepareStatement("SELECT COALESCE(SUM(quantity*unit_price),0) FROM inventory_items"); ResultSet rs = ps.executeQuery()) {
                rs.next(); req.setAttribute("stockValue", rs.getBigDecimal(1));
            }
        } catch (SQLException e) {
            log("StockPilot MySQL connection or query failed", e);
            req.setAttribute("errorMessage", "Database connection failed. Check Tomcat logs and RDS configuration.");
            req.setAttribute("items", new ArrayList<InventoryItem>());
            req.setAttribute("totalProducts", 0); req.setAttribute("totalUnits", 0);
            req.setAttribute("lowStockCount", 0); req.setAttribute("stockValue", BigDecimal.ZERO);
        }
        req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");
        try (Connection con = DBConnection.getConnection()) {
            if ("add".equals(action)) {
                String name = text(req, "itemName", 120), category = text(req, "category", 80);
                int quantity = nonNegativeInt(req, "quantity"), minStock = nonNegativeInt(req, "minStock");
                BigDecimal price = new BigDecimal(req.getParameter("unitPrice"));
                if (price.signum() < 0 || price.scale() > 2) throw new IllegalArgumentException();
                String sql = "INSERT INTO inventory_items(item_name,category,quantity,unit_price,min_stock) VALUES(?,?,?,?,?)";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1,name); ps.setString(2,category); ps.setInt(3,quantity);
                    ps.setBigDecimal(4,price); ps.setInt(5,minStock); ps.executeUpdate();
                }
                resp.sendRedirect(req.getContextPath()+"/inventory?message=added"); return;
            }
            if ("delete".equals(action)) {
                long id = Long.parseLong(req.getParameter("id"));
                if (id <= 0) throw new IllegalArgumentException();
                try (PreparedStatement ps = con.prepareStatement("DELETE FROM inventory_items WHERE id=?")) {
                    ps.setLong(1,id); ps.executeUpdate();
                }
                resp.sendRedirect(req.getContextPath()+"/inventory?message=deleted"); return;
            }
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Unknown action");
        } catch (IllegalArgumentException e) {
            resp.sendRedirect(req.getContextPath()+"/inventory?error=invalid");
        } catch (SQLException e) {
            log("StockPilot inventory update failed", e);
            resp.sendRedirect(req.getContextPath()+"/inventory?error=database");
        }
    }

    private int scalarInt(Connection con, String sql) throws SQLException {
        try (PreparedStatement ps=con.prepareStatement(sql); ResultSet rs=ps.executeQuery()) { rs.next(); return rs.getInt(1); }
    }
    private String text(HttpServletRequest req,String key,int max) {
        String v=req.getParameter(key); if(v==null || v.isBlank() || v.trim().length()>max) throw new IllegalArgumentException(); return v.trim();
    }
    private int nonNegativeInt(HttpServletRequest req,String key) {
        int v=Integer.parseInt(req.getParameter(key)); if(v<0) throw new IllegalArgumentException(); return v;
    }
}
