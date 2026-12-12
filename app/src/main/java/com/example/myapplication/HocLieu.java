package com.example.myapplication.models;

import java.io.Serializable;

public class HocLieu implements Serializable {
    private String id;
    private String ten;
    private String linhVuc;      // "CNTT", "Toán", "Ngoại ngữ", "Kinh tế"
    private String mucDo;        // "Cơ bản", "Trung bình", "Nâng cao"
    private String theLoai;      // "PDF", "Video", "Slide"
    private String ngayTao;      // "dd/MM/yyyy"
    private String thoiLuong;    // "24 trang", "45 phút"
    private double diemDanhGia;  // 0.0 - 5.0
    private String duongDan;     // URL tài liệu
    private boolean isYeuThich;
    private String nguoiTaoId;   // ID người đăng (dùng kiểm tra quyền Sửa/Xóa)

    public HocLieu() {}

    public HocLieu(String id, String ten, String linhVuc, String mucDo, String theLoai,
                   String ngayTao, String thoiLuong, double diemDanhGia, String duongDan,
                   boolean isYeuThich, String nguoiTaoId) {
        this.id = id;
        this.ten = ten;
        this.linhVuc = linhVuc;
        this.mucDo = mucDo;
        this.theLoai = theLoai;
        this.ngayTao = ngayTao;
        this.thoiLuong = thoiLuong;
        this.diemDanhGia = diemDanhGia;
        this.duongDan = duongDan;
        this.isYeuThich = isYeuThich;
        this.nguoiTaoId = nguoiTaoId;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTen() { return ten; }
    public void setTen(String ten) { this.ten = ten; }
    public String getLinhVuc() { return linhVuc; }
    public void setLinhVuc(String linhVuc) { this.linhVuc = linhVuc; }
    public String getMucDo() { return mucDo; }
    public void setMucDo(String mucDo) { this.mucDo = mucDo; }
    public String getTheLoai() { return theLoai; }
    public void setTheLoai(String theLoai) { this.theLoai = theLoai; }
    public String getNgayTao() { return ngayTao; }
    public void setNgayTao(String ngayTao) { this.ngayTao = ngayTao; }
    public String getThoiLuong() { return thoiLuong; }
    public void setThoiLuong(String thoiLuong) { this.thoiLuong = thoiLuong; }
    public double getDiemDanhGia() { return diemDanhGia; }
    public void setDiemDanhGia(double diemDanhGia) { this.diemDanhGia = diemDanhGia; }
    public String getDuongDan() { return duongDan; }
    public void setDuongDan(String duongDan) { this.duongDan = duongDan; }
    public boolean isYeuThich() { return isYeuThich; }
    public void setYeuThich(boolean yeuThich) { this.isYeuThich = yeuThich; }
    public String getNguoiTaoId() { return nguoiTaoId; }
    public void setNguoiTaoId(String nguoiTaoId) { this.nguoiTaoId = nguoiTaoId; }
}
