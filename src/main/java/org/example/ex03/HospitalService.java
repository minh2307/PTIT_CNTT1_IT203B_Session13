package org.example.ex03;

import org.example.connet.DBContext;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class HospitalService {

    public void xuatVienVaThanhToan(int maBenhNhan, double tienVienPhi) throws Exception {
        Connection conn = null;
        PreparedStatement psLayThongTin = null;
        PreparedStatement psTruTien = null;
        PreparedStatement psGiaiPhongGiuong = null;
        PreparedStatement psCapNhatBenhNhan = null;
        ResultSet rs = null;

        try {
            conn = DBContext.getConnection();

            conn.setAutoCommit(false);

            String sqlLayThongTin = """
                    SELECT so_du_tam_ung, ma_giuong, trang_thai
                    FROM patients
                    WHERE patient_id = ?
                    """;

            psLayThongTin = conn.prepareStatement(sqlLayThongTin);
            psLayThongTin.setInt(1, maBenhNhan);
            rs = psLayThongTin.executeQuery();

            if (!rs.next()) {
                throw new Exception("Không tìm thấy bệnh nhân với mã: " + maBenhNhan);
            }

            double soDuTamUng = rs.getDouble("so_du_tam_ung");
            int maGiuong = rs.getInt("ma_giuong");
            String trangThaiHienTai = rs.getString("trang_thai");

            if (soDuTamUng < tienVienPhi) {
                throw new Exception("Số dư tạm ứng không đủ để thanh toán viện phí.");
            }

            if ("Đã xuất viện".equalsIgnoreCase(trangThaiHienTai)) {
                throw new Exception("Bệnh nhân này đã xuất viện trước đó.");
            }

            String sqlTruTien = """
                    UPDATE patients
                    SET so_du_tam_ung = so_du_tam_ung - ?
                    WHERE patient_id = ?
                    """;
            psTruTien = conn.prepareStatement(sqlTruTien);
            psTruTien.setDouble(1, tienVienPhi);
            psTruTien.setInt(2, maBenhNhan);

            int rowTruTien = psTruTien.executeUpdate();

            if (rowTruTien == 0) {
                throw new Exception("Trừ tiền thất bại: không có bệnh nhân nào được cập nhật.");
            }

            String sqlGiaiPhongGiuong = """
                    UPDATE beds
                    SET trang_thai = 'Trống'
                    WHERE bed_id = ?
                    """;
            psGiaiPhongGiuong = conn.prepareStatement(sqlGiaiPhongGiuong);
            psGiaiPhongGiuong.setInt(1, maGiuong);

            int rowGiaiPhongGiuong = psGiaiPhongGiuong.executeUpdate();

            if (rowGiaiPhongGiuong == 0) {
                throw new Exception("Giải phóng giường thất bại: không có giường nào được cập nhật.");
            }

            String sqlCapNhatBenhNhan = """
                    UPDATE patients
                    SET trang_thai = 'Đã xuất viện'
                    WHERE patient_id = ?
                    """;
            psCapNhatBenhNhan = conn.prepareStatement(sqlCapNhatBenhNhan);
            psCapNhatBenhNhan.setInt(1, maBenhNhan);

            int rowCapNhatBenhNhan = psCapNhatBenhNhan.executeUpdate();

            if (rowCapNhatBenhNhan == 0) {
                throw new Exception("Cập nhật trạng thái bệnh nhân thất bại.");
            }

            conn.commit();
            System.out.println("Xuất viện và thanh toán thành công cho bệnh nhân mã: " + maBenhNhan);

        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();
                    System.out.println("Đã rollback transaction do xảy ra lỗi.");
                } catch (SQLException rollbackEx) {
                    System.out.println("Rollback thất bại: " + rollbackEx.getMessage());
                }
            }
            throw e;
        } finally {
            try {
                if (rs != null) rs.close();
            } catch (SQLException e) {
                System.out.println("Lỗi đóng ResultSet: " + e.getMessage());
            }

            try {
                if (psLayThongTin != null) psLayThongTin.close();
            } catch (SQLException e) {
                System.out.println("Lỗi đóng psLayThongTin: " + e.getMessage());
            }

            try {
                if (psTruTien != null) psTruTien.close();
            } catch (SQLException e) {
                System.out.println("Lỗi đóng psTruTien: " + e.getMessage());
            }

            try {
                if (psGiaiPhongGiuong != null) psGiaiPhongGiuong.close();
            } catch (SQLException e) {
                System.out.println("Lỗi đóng psGiaiPhongGiuong: " + e.getMessage());
            }

            try {
                if (psCapNhatBenhNhan != null) psCapNhatBenhNhan.close();
            } catch (SQLException e) {
                System.out.println("Lỗi đóng psCapNhatBenhNhan: " + e.getMessage());
            }

            try {
                if (conn != null) {
                    conn.setAutoCommit(true); // trả về trạng thái mặc định
                    conn.close();
                }
            } catch (SQLException e) {
                System.out.println("Lỗi đóng Connection: " + e.getMessage());
            }
        }
    }
}