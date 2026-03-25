package org.example.exercise01;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        PrescriptionDAO DAO = new PrescriptionDAO();

        System.out.println("Nhập medicineId: ");
        int medicineId = Integer.parseInt(sc.nextLine());

        System.out.println("Nhập patinetId: ");

        String patientId = sc.nextLine();

        DAO.capPhatThuoc(medicineId, patientId);
    }
}
