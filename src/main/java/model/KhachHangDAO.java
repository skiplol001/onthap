/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import db.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class KhachHangDAO {

    // Pattern để validate số điện thoại Việt Nam (10 số, bắt đầu bằng 0)
    private static final Pattern PHONE_PATTERN = Pattern.compile("^0[0-9]{9}$");

    public List<KhachHang> getAll() {
        List<KhachHang> list = new ArrayList<>();
        String sql = "SELECT * FROM KhachHang";
        try {
            Connection conn = DBConnection.getConnection();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                KhachHang kh = new KhachHang(
                        rs.getInt("MaKH"),
                        rs.getString("HoTenKH"),
                        rs.getString("SDT"),
                        rs.getString("DiaChi")
                );
                list.add(kh);
            }
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean insert(KhachHang kh) {
        // Kiểm tra số điện thoại trước khi insert
        if (!isValidPhoneNumber(kh.getSdt())) {
            System.err.println("Số điện thoại không hợp lệ: " + kh.getSdt());
            return false;
        }

        String sql = "INSERT INTO KhachHang(HoTenKH, SDT, DiaChi) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kh.getHoTenKH());
            ps.setString(2, kh.getSdt());
            ps.setString(3, kh.getDiaChi());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(KhachHang kh) {
        // Kiểm tra số điện thoại trước khi update
        if (!isValidPhoneNumber(kh.getSdt())) {
            System.err.println("Số điện thoại không hợp lệ: " + kh.getSdt());
            return false;
        }

        String sql = "UPDATE KhachHang SET HoTenKH=?, SDT=?, DiaChi=? WHERE MaKH=?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kh.getHoTenKH());
            ps.setString(2, kh.getSdt());
            ps.setString(3, kh.getDiaChi());
            ps.setInt(4, kh.getMaKH());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int maKH) {
        String sql = "DELETE FROM KhachHang WHERE MaKH=?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maKH);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public KhachHang getById(int maKH) {
        KhachHang kh = null;
        String sql = "SELECT * FROM KhachHang WHERE makh=?";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, maKH);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                kh = new KhachHang(
                        rs.getInt("MaKH"),
                        rs.getString("HoTenKH"),
                        rs.getString("SDT"),
                        rs.getString("DiaChi")
                );
            }
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return kh;
    }

    public List<KhachHang> findBySDT(String keyword) {
        List<KhachHang> list = new ArrayList<>();
        String sql = "SELECT * FROM KhachHang WHERE SDT LIKE ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    KhachHang kh = new KhachHang(
                            rs.getInt("MaKH"),
                            rs.getString("HoTenKH"),
                            rs.getString("SDT"),
                            rs.getString("DiaChi")
                    );
                    list.add(kh);
                }
            }

        } catch (SQLException e) {
            System.err.println("Lỗi khi tìm kiếm khách hàng:");
            e.printStackTrace();
        }

        return list;
    }

    /**
     * Kiểm tra số điện thoại hợp lệ
     *
     * @param phoneNumber số điện thoại cần kiểm tra
     * @return true nếu hợp lệ, false nếu không hợp lệ
     */
    private boolean isValidPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            System.err.println("Số điện thoại không được để trống");
            return false;
        }

        // Xóa khoảng trắng và ký tự đặc biệt (như dấu -, +, (, ))
        String cleanedPhone = phoneNumber.replaceAll("[\\s\\-\\+\\(\\)]", "");

        // Kiểm tra độ dài và định dạng
        if (!PHONE_PATTERN.matcher(cleanedPhone).matches()) {
            System.err.println("Số điện thoại phải có 10 số và bắt đầu bằng 0");
            return false;
        }

        return true;
    }

    /**
     * Phương thức public để kiểm tra số điện thoại từ bên ngoài
     */
    public boolean validatePhoneNumber(String phoneNumber) {
        return isValidPhoneNumber(phoneNumber);
    }

    /**
     * Kiểm tra xem số điện thoại đã tồn tại trong database chưa (trừ khách hàng
     * hiện tại khi update)
     */
    public boolean isPhoneNumberExists(String phoneNumber, int excludeMaKH) {
        String sql = "SELECT COUNT(*) FROM KhachHang WHERE SDT = ? AND MaKH != ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            // Làm sạch số điện thoại để so sánh
            String cleanedPhone = phoneNumber.replaceAll("[\\s\\-\\+\\(\\)]", "");

            ps.setString(1, cleanedPhone);
            ps.setInt(2, excludeMaKH);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi khi kiểm tra số điện thoại tồn tại:");
            e.printStackTrace();
        }
        return false;
    }
}
