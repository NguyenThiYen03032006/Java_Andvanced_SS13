package btvn.bt3;

/*
 Input/Output: Input bao gồm maBenhNhan (int) và tienVienPhi (double).
 Output là thông báo chuỗi văn bản ra Console (thành công hoặc thông báo lỗi cụ thể).

Giải pháp: Tắt Auto-Commit ngay từ đầu. Dùng 1 câu lệnh SELECT để
 lấy số dư ví kiểm tra trước (xử lý Bẫy 1). Các lệnh UPDATE giường và bệnh nhân
 sẽ được hứng kết quả trả về (int rows). Nếu rows == 0, chủ động dùng throw new
 SQLException để đẩy luồng chạy xuống khối catch (xử lý Bẫy 2). Cuối cùng conn.rollback() trong catch.

Các bước: (1) Mở kết nối -> (2) setAutoCommit(false) -> (3) SELECT số dư & kiểm tra ->
 (4) UPDATE số dư ví -> (5) UPDATE trạng thái giường & kiểm tra Row Affected -> (6)
 UPDATE trạng thái bệnh nhân & kiểm tra Row Affected -> (7) commit() -> (8) Đóng kết nối tại finally.

 */

import btvn.DatabaseManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Bai3 {
    public void xuatVienVaThanhToan(int maBenhNhan, double tienVienPhi) {
        Connection conn = null;
        try {
            conn = DatabaseManager.getConnection();
            conn.setAutoCommit(false);

            String sqlCheckBalance = "SELECT balance FROM Patient_Wallet WHERE patient_id = ?";
            try (PreparedStatement psCheck = conn.prepareStatement(sqlCheckBalance)) {
                psCheck.setInt(1, maBenhNhan);
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (rs.next()) {
                        double currentBalance = rs.getDouble("balance");
                        // BẪY 1: Bẫy logic nghiệp vụ - Kiểm tra số dư trước khi trừ tiền
                        if (currentBalance < tienVienPhi) {
                            throw new SQLException("Số dư không đủ để thanh toán viện phí!");
                        }
                    } else {
                        throw new SQLException("Không tìm thấy ví của bệnh nhân!");
                    }
                }
            }

            String sqlDeduct = "UPDATE Patient_Wallet SET balance = balance - ? WHERE patient_id = ?";
            try (PreparedStatement psDeduct = conn.prepareStatement(sqlDeduct)) {
                psDeduct.setDouble(1, tienVienPhi);
                psDeduct.setInt(2, maBenhNhan);
                psDeduct.executeUpdate();
            }

            String sqlFreeBed = "UPDATE Beds SET status = 'Trống' WHERE patient_id = ?";
            try (PreparedStatement psBed = conn.prepareStatement(sqlFreeBed)) {
                psBed.setInt(1, maBenhNhan);
                int bedRows = psBed.executeUpdate();
                // BẪY 2: Bẫy dữ liệu ảo - Kiểm tra xem có thực sự giải phóng được giường nào không
                if (bedRows == 0) {
                    throw new SQLException("Lỗi: Mã bệnh nhân không tồn tại hoặc không có giường đang sử dụng!");
                }
            }

            String sqlUpdateStatus = "UPDATE Patients SET status = 'Đã xuất viện' WHERE patient_id = ?";
            try (PreparedStatement psPatient = conn.prepareStatement(sqlUpdateStatus)) {
                psPatient.setInt(1, maBenhNhan);
                int patientRows = psPatient.executeUpdate();
                if (patientRows == 0) {
                    throw new SQLException("Lỗi: Không thể cập nhật trạng thái bệnh nhân!");
                }
            }

            conn.commit();
            System.out.println("Xuất viện và thanh toán thành công cho bệnh nhân: " + maBenhNhan);

        } catch (SQLException e) {
            System.out.println("Giao dịch thất bại: " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback();
                    System.out.println("Hệ thống đã Rollback để bảo toàn dữ liệu.");
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public static void main(String[] args) {
        Bai3 app = new Bai3();
        System.out.println("--- Test Case 1: Thành công ---");
        app.xuatVienVaThanhToan(101, 100000);

        System.out.println("\n--- Test Case 2: Bệnh nhân không tồn tại ---");
        app.xuatVienVaThanhToan(999, 50000);
    }
}

