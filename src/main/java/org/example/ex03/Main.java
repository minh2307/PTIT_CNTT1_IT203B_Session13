package org.example.ex03;

public class Main {
    public static void main(String[] args) {
        HospitalService service = new HospitalService();

        int maBenhNhan = 1;
        double tienVienPhi = 500000;

        try {
            service.xuatVienVaThanhToan(maBenhNhan, tienVienPhi);
            System.out.println("Hoàn tất quy trình xuất viện.");
        } catch (Exception e) {
            System.out.println("Xuất viện thất bại: " + e.getMessage());
        }
    }
}