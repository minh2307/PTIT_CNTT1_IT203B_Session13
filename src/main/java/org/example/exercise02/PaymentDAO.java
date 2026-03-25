package org.example.exercise02;

import org.example.connet.DBContext;
import org.example.exercise01.PrescriptionDAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class PaymentDAO {
    public void payInvoice(int patientId, int invoiceId, double amount){
        Connection conn = null;
        PreparedStatement psWallet = null;
        PreparedStatement psInvoice = null;

        try {
            conn = DBContext.getConnection();
            conn.setAutoCommit(false);

            String sql = "UPDATE Patient_Wallet SET balance = balance - ? " +
                    "WHERE patient_id = ? AND balance >= ?";
            psWallet = conn.prepareStatement(sql);
            psWallet.setDouble(1, amount);
            psWallet.setInt(2, patientId);
            psWallet.setDouble(3, amount);

            int rowWallet = psWallet.executeUpdate();

            if(rowWallet == 0){
                throw new SQLException("không đủ tiền trong ví hoặc patient_id không tồn tại");
            }

            String sqlInvoice = "UPDATE Invoices SET status = 'DA_THANH_TOAN' WHERE invoice_id = ?";
            psInvoice.setInt(1, invoiceId);

            int rowInvoice = psInvoice.executeUpdate();

            if(rowInvoice == 0){
                throw new SQLException("invoice_id Không tôn tại.");
            }

            conn.commit();
            System.out.println("thanh toán viện phí thành công.");
        } catch (Exception e) {
            System.out.println("Lỗi: "+e.getMessage());
            try{
                if(conn != null){
                    conn.rollback();
                    System.out.println("Đã rollBack giao dịch.");
                }
            }catch (SQLException roll){
                System.out.println("Có lỗi khi rollBack: "+e.getMessage());
            }
        }finally {
            try {
                if (psInvoice != null) psInvoice.close();
                if (psWallet != null) psWallet.close();

                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        DBContext.closeConnection(conn);
    }
}
