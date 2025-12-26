package service;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import dao.OrderDAO;
import utils.DBContext;

/**
 * Service cung cấp số liệu thống kê cho trang Admin Reports.
 *
 * Lưu ý: Ưu tiên tận dụng OrderDAO/DBContext hiện có, chỉ bổ sung
 * các truy vấn aggregate phục vụ báo cáo.
 */
public class AdminReportService extends DBContext {

    private final OrderDAO orderDAO;

    public AdminReportService() {
        this.orderDAO = new OrderDAO();
    }

    /**
     * Lấy thống kê tổng quan đơn hàng và doanh thu.
     *
     * @return map chứa các key:
     * totalOrders, totalRevenue, paidOrders, cancelledOrders,
     * revenue7d, orders7d
     */
    public Map<String, Object> getOrderSummary() throws SQLException {
        Map<String, Object> data = new HashMap<>();

        int totalOrders = orderDAO.count();
        int cancelledOrders = orderDAO.countByStatus(0);

        BigDecimal totalRevenue = getTotalRevenue(null, null); // toàn bộ

        // 7 ngày gần nhất
        Timestamp sevenDaysAgo = Timestamp.valueOf(
                LocalDateTime.now().minusDays(7)
        );
        BigDecimal revenue7d = getTotalRevenue(sevenDaysAgo, null);
        int orders7d = getOrderCountInRange(sevenDaysAgo, null);

        int paidOrders = getPaidOrderCount();

        data.put("totalOrders", totalOrders);
        data.put("totalRevenue", totalRevenue);
        data.put("paidOrders", paidOrders);
        data.put("cancelledOrders", cancelledOrders);
        data.put("revenue7d", revenue7d);
        data.put("orders7d", orders7d);

        return data;
    }

    /**
     * Lấy top N ngày có doanh thu cao nhất.
     */
    public List<Map<String, Object>> getDailyRevenueStats(int limit) throws SQLException {
        String sql = "SELECT CAST(created_at AS DATE) AS order_date, "
                + "SUM(final_amount) AS revenue, COUNT(*) AS order_count "
                + "FROM orders "
                + "WHERE payment_status = 'PAID' "
                + "GROUP BY CAST(created_at AS DATE) "
                + "ORDER BY order_date DESC "
                + "LIMIT ?";

        List<Map<String, Object>> result = new ArrayList<>();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("date", rs.getDate("order_date"));
                    row.put("revenue", rs.getBigDecimal("revenue"));
                    row.put("orderCount", rs.getInt("order_count"));
                    result.add(row);
                }
            }
        }

        return result;
    }

    /**
     * Đếm số đơn đã thanh toán (payment_status = 'PAID').
     */
    private int getPaidOrderCount() throws SQLException {
        String sql = "SELECT COUNT(*) AS total FROM orders WHERE payment_status = 'PAID'";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("total");
            }
        }
        return 0;
    }

    /**
     * Tổng doanh thu (final_amount) trong khoảng thời gian.
     * Nếu from/to null thì không giới hạn phía tương ứng.
     */
    private BigDecimal getTotalRevenue(Timestamp from, Timestamp to) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT COALESCE(SUM(final_amount), 0) AS revenue "
                        + "FROM orders WHERE payment_status = 'PAID'"
        );
        List<Object> params = new ArrayList<>();

        if (from != null) {
            sql.append(" AND created_at >= ?");
            params.add(from);
        }
        if (to != null) {
            sql.append(" AND created_at <= ?");
            params.add(to);
        }

        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                Object p = params.get(i);
                if (p instanceof Timestamp) {
                    ps.setTimestamp(i + 1, (Timestamp) p);
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    BigDecimal rev = rs.getBigDecimal("revenue");
                    return rev != null ? rev : BigDecimal.ZERO;
                }
            }
        }
        return BigDecimal.ZERO;
    }

    /**
     * Đếm số đơn hàng trong khoảng thời gian.
     */
    private int getOrderCountInRange(Timestamp from, Timestamp to) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) AS total FROM orders WHERE 1=1"
        );
        List<Object> params = new ArrayList<>();

        if (from != null) {
            sql.append(" AND created_at >= ?");
            params.add(from);
        }
        if (to != null) {
            sql.append(" AND created_at <= ?");
            params.add(to);
        }

        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                Object p = params.get(i);
                if (p instanceof Timestamp) {
                    ps.setTimestamp(i + 1, (Timestamp) p);
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
            }
        }
        return 0;
    }
}


