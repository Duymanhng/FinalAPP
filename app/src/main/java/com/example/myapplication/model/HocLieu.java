package com.example.myapplication.model;

import java.io.Serializable;

public class HocLieu implements Serializable {

    private static final long serialVersionUID = 1L;
    private String id;
    private String tieuDe;
    private String linhVuc;
    private String mucDo;
    private String theLoai;
    private String ngayDang;
    private String thoiLuongHoacSoTrang;
    private double diemDanhGia;
    private boolean yeuThich;
    private String duongDan;
    private String moTa;
    private long capNhatLuc;
    private int daDongBo;
    private int daXoa;
    private int congKhai = 1;
    private String nguoiTaoId = "";

    public HocLieu() {
    }

    public HocLieu(
            String id,
            String tieuDe,
            String linhVuc,
            String mucDo,
            String theLoai,
            String ngayDang,
            String thoiLuongHoacSoTrang,
            double diemDanhGia,
            boolean yeuThich,
            String duongDan,
            String moTa
    ) {
        this.id = id;
        this.tieuDe = tieuDe;
        this.linhVuc = linhVuc;
        this.mucDo = mucDo;
        this.theLoai = theLoai;
        this.ngayDang = ngayDang;
        this.thoiLuongHoacSoTrang = thoiLuongHoacSoTrang;
        this.diemDanhGia = diemDanhGia;
        this.yeuThich = yeuThich;
        this.duongDan = duongDan;
        this.moTa = moTa;
        this.capNhatLuc = System.currentTimeMillis();
        this.daDongBo = 0;
        this.daXoa = 0;
        this.congKhai = 1;
        this.nguoiTaoId = "";
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTieuDe() {
        return tieuDe;
    }

    public void setTieuDe(String tieuDe) {
        this.tieuDe = tieuDe;
    }

    public String getLinhVuc() {
        return linhVuc;
    }

    public void setLinhVuc(String linhVuc) {
        this.linhVuc = linhVuc;
    }

    public String getMucDo() {
        return mucDo;
    }

    public void setMucDo(String mucDo) {
        this.mucDo = mucDo;
    }

    public String getTheLoai() {
        return theLoai;
    }

    public void setTheLoai(String theLoai) {
        this.theLoai = theLoai;
    }

    public String getNgayDang() {
        return ngayDang;
    }

    public void setNgayDang(String ngayDang) {
        this.ngayDang = ngayDang;
    }

    public String getThoiLuongHoacSoTrang() {
        return thoiLuongHoacSoTrang;
    }

    public void setThoiLuongHoacSoTrang(Object thoiLuongHoacSoTrang) {
        if (thoiLuongHoacSoTrang == null) {
            this.thoiLuongHoacSoTrang = null;
        } else if (thoiLuongHoacSoTrang instanceof Number) {
            Number num = (Number) thoiLuongHoacSoTrang;
            double d = num.doubleValue();
            if (d == Math.floor(d) && !Double.isInfinite(d) && !Double.isNaN(d)) {
                this.thoiLuongHoacSoTrang = String.valueOf(num.longValue());
            } else {
                this.thoiLuongHoacSoTrang = String.valueOf(d);
            }
        } else {
            this.thoiLuongHoacSoTrang = String.valueOf(thoiLuongHoacSoTrang);
        }
    }

    public double getDiemDanhGia() {
        return diemDanhGia;
    }

    public void setDiemDanhGia(double diemDanhGia) {
        this.diemDanhGia = diemDanhGia;
    }

    public boolean isYeuThich() {
        return yeuThich;
    }

    public void setYeuThich(boolean yeuThich) {
        this.yeuThich = yeuThich;
    }

    public String getDuongDan() {
        return duongDan;
    }

    public void setDuongDan(String duongDan) {
        this.duongDan = duongDan;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    public long getCapNhatLuc() {
        return capNhatLuc;
    }

    public void setCapNhatLuc(long capNhatLuc) {
        this.capNhatLuc = capNhatLuc;
    }

    public int getDaDongBo() {
        return daDongBo;
    }

    public void setDaDongBo(int daDongBo) {
        this.daDongBo = daDongBo;
    }

    public int getDaXoa() {
        return daXoa;
    }

    public void setDaXoa(int daXoa) {
        this.daXoa = daXoa;
    }

    public int getCongKhai() {
        return congKhai;
    }

    public void setCongKhai(int congKhai) {
        this.congKhai = congKhai;
    }

    public String getNguoiTaoId() {
        return nguoiTaoId;
    }

    public void setNguoiTaoId(String nguoiTaoId) {
        this.nguoiTaoId = nguoiTaoId != null ? nguoiTaoId : "";
    }
}
