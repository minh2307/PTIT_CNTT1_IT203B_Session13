package org.example.exercise01;



import org.example.connet.DBContext;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class PrescriptionDAO {

    void capPhatThuoc(int medicineId, String patientId){
        Connection conn =null;
        PreparedStatement psUp = null;
        PreparedStatement psIn = null;

        try{
            conn = DBContext.getConnection();
            // Bắt đầu transaction
            conn.setAutoCommit(false);

            String sqlUp = "UPDATE Medicine_Inventory " +
                    "SET quantity = quantity - 1 " +
                    "WHERE medicine_id = ? AND quantity > 0";

            psUp = conn.prepareStatement(sqlUp);
            psUp.setInt(1, medicineId);

            int rowUp = psUp.executeUpdate();

            if(rowUp == 0){
                throw new SQLException("Không thể trừ thuốc. Medicine không tồn tại");
            }

            String sqlIn =
                    "INSERT INTO Prescription_History (patient_id, medicine_id, date) " +
                            "VALUES (?, ?, NOW())";

            // Lưu lịch sử cấp phát thuốc
            psIn = conn.prepareStatement(sqlIn);
            psIn.setString(1, patientId);
            psIn.setInt(2,medicineId);

            int rowIn = psIn.executeUpdate();

            if (rowIn == 0){
                throw  new SQLException("không thể luu lịch sử cấp phát thuốc.");
            }

            conn.commit();
            System.out.println("Cấp phát thuốc thành công.");


        } catch (Exception e) {
            try{
                if(conn != null){
                    conn.rollback();
                    System.out.println("Có lỗi xảy ra, dữ liệu đã được hoàn tác.");
                }
            } catch (SQLException rollBackException) {
                rollBackException.printStackTrace();
            }

            System.out.println("Lỗi: " + e.getMessage());
        }finally {
            try{
                if (psIn !=null){
                    psIn.close();
                }
                if (psUp != null){
                    psUp.close();
                }
            }catch (SQLException e) {
                e.printStackTrace();
            }
        }

        DBContext.closeConnection(conn);
    }
}
