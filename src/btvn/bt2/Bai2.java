package btvn.bt2;
/*
 Khi đã tắt Auto-Commit, giao dịch sẽ ở trạng thái "đang chờ" trên Database.
 Việc lập trình viên bắt lỗi bằng catch (SQLException e) nhưng chỉ dùng System.out.println()
 để in ra màn hình mà quên gọi conn.rollback() là một sai lầm chết người.
Hành động bị bỏ quên là Rollback. Nếu không Rollback, giao dịch bị treo (hanging transaction),
 Database vẫn tiếp tục khóa (lock) các dòng dữ liệu ví và hóa đơn đó
 và chặn các luồng thanh toán khác truy cập vào dữ liệu này.
*/
import btvn.DatabaseManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Bai2 {
    public void thanhToanVienPhi(int patientId, int invoiceId, double amount) {
        Connection conn = null;
        try {
            conn = DatabaseManager.getConnection();
            conn.setAutoCommit(false);

            String sqlDeductWallet = "UPDATE Patient_Wallet SET balance = balance - ? WHERE patient_id = ?";
            try (PreparedStatement ps1 = conn.prepareStatement(sqlDeductWallet)) {
                ps1.setDouble(1, amount);
                ps1.setInt(2, patientId);
                ps1.executeUpdate();
            }

            String sqlUpdateInvoice = "UPDATE Invoicesss SET status = 'PAID' WHERE invoice_id = ?";
            try (PreparedStatement ps2 = conn.prepareStatement(sqlUpdateInvoice)) {
                ps2.setInt(1, invoiceId);
                ps2.executeUpdate();
            }

            conn.commit();
            System.out.println("Thanh toán hoàn tất!");

        } catch (SQLException e) {
            System.out.println("Lỗi hệ thống: Không thể hoàn tất thanh toán. Chi tiết: " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback();
                    System.out.println("Đã hoàn tác (Rollback) toàn bộ giao dịch để giải phóng tài nguyên!");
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
        new Bai2().thanhToanVienPhi(1, 1, 50000);
    }
}


