package btvn.bt1;
/*
 Trong JDBC, chế độ mặc định của kết nối là Auto-Commit = true.
 Nghĩa là mỗi khi một câu lệnh executeUpdate() chạy xong,
 JDBC sẽ lập tức chốt (commit) dữ liệu đó vào Database một cách độc lập.
Khi lỗi 10 / 0 xảy ra, chương trình bị văng lỗi (Exception) và
 nhảy xuống khối catch, bỏ qua câu lệnh ghi lịch sử bên dưới.
 Tuy nhiên, câu lệnh trừ thuốc trước đó đã chạy xong và đã được Auto-Commit,
 dẫn đến việc thuốc bị trừ mất mà không có lịch sử.
 */
import btvn.DatabaseManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Bai1 {
    public void capPhatThuoc(int medicineId, int patientId) {
        Connection conn = null;
        try {
            conn = DatabaseManager.getConnection();
            conn.setAutoCommit(false);

            String sqlUpdateInventory = "UPDATE Medicine_Inventory SET quantity = quantity - 1 WHERE medicine_id = ?";
            try (PreparedStatement ps1 = conn.prepareStatement(sqlUpdateInventory)) {
                ps1.setInt(1, medicineId);
                ps1.executeUpdate();
            }

            int x = 10 / 0;

            String sqlInsertHistory = "INSERT INTO Prescription_History (patient_id, medicine_id, date) VALUES (?, ?, CURDATE())";
            try (PreparedStatement ps2 = conn.prepareStatement(sqlInsertHistory)) {
                ps2.setInt(1, patientId);
                ps2.setInt(2, medicineId);
                ps2.executeUpdate();
            }

            conn.commit();
            System.out.println("Cấp phát thuốc thành công!");

        } catch (Exception e) {
            System.out.println("Có lỗi xảy ra: " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback();
                    System.out.println("Đã Rollback an toàn!");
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
        new Bai1().capPhatThuoc(1, 101);
    }
}


