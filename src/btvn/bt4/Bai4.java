package btvn.bt4;
/*
 Input: Không có (Lấy toàn bộ bệnh nhân cấp cứu). Output: Danh sách các BenhNhanDTO (chứa tên và list dịch vụ).
Đề xuất 2 giải pháp:
Giải pháp 1 (N+1 Query - Mã cũ): 1 câu SELECT lấy 500 bệnh nhân. Chạy vòng lặp 500 lần, mỗi lần bắn 1 câu SELECT lấy dịch vụ.
Giải pháp 2 (Dùng LEFT JOIN): Dùng 1 câu SELECT * FROM BenhNhan b LEFT JOIN DichVuSuDung d ON b.maBenhNhan = d.maBenhNhan. Lấy dữ liệu lên RAM và dùng Java LinkedHashMap để gộp lại.
So sánh:
Network I/O: GP1 bắn 501 queries (Cực tệ). GP2 bắn đúng 1 query (Cực tốt).
Xử lý RAM: GP1 nhàn cho Java. GP2 cần viết logic Hash/Map phức tạp hơn một chút trên Java.
Chốt: Chọn Giải pháp 2 (LEFT JOIN) để giải quyết dứt điểm 15 giây chờ đợi của Y tá. Dùng LEFT JOIN để bắt dính Bẫy 2 (những người chưa có dịch vụ vẫn được liệt kê).
 */
import btvn.DatabaseManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Bai4 {
    public void loadDashboard() {
        String sql = "SELECT b.maBenhNhan, b.ten, d.tenDichVu " +
                "FROM BenhNhan b " +
                "LEFT JOIN DichVuSuDung d ON b.maBenhNhan = d.maBenhNhan";

        Map<Integer, String> benhNhanMap = new LinkedHashMap<>();
        Map<Integer, List<String>> dichVuMap = new LinkedHashMap<>();

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int maBN = rs.getInt("maBenhNhan");
                String tenBN = rs.getString("ten");
                String tenDV = rs.getString("tenDichVu");

                benhNhanMap.putIfAbsent(maBN, tenBN);
                dichVuMap.putIfAbsent(maBN, new ArrayList<>());

                if (tenDV != null) {
                    dichVuMap.get(maBN).add(tenDV);
                }
            }

            for (Integer maBN : benhNhanMap.keySet()) {
                System.out.println("Bệnh nhân: " + benhNhanMap.get(maBN));
                List<String> services = dichVuMap.get(maBN);
                if (services.isEmpty()) {
                    System.out.println("  -> Chưa sử dụng dịch vụ nào");
                } else {
                    for (String dv : services) {
                        System.out.println("  -> Dịch vụ: " + dv);
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        new Bai4().loadDashboard();
    }
}

