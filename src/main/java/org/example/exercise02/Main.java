package org.example.exercise02;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        PaymentDAO paymentDAO = new PaymentDAO();

        try {
            System.out.print("Nhập patientId: ");
            int patientId = Integer.parseInt(sc.nextLine());

            System.out.print("Nhập invoiceId: ");
            int invoiceId = Integer.parseInt(sc.nextLine());

            System.out.print("Nhập số tiền cần thanh toán: ");
            double amount = Double.parseDouble(sc.nextLine());

            paymentDAO.payInvoice(patientId, invoiceId, amount);

        } catch (Exception e) {
            System.out.println("Dữ liệu nhập không hợp lệ.");
            e.printStackTrace();
        } finally {
            sc.close();
        }
    }
}