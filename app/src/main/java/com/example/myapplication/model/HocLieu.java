package com.example.myapplication.model;

import java.io.Serializable;

public class HocLieu implements Serializable {
    private String id;
    private String tenHocLieu;
    private String tenNguoiDung;
    private String ngayTaoHocLieu;
    private String linhVuc;
    private String mucDo;
    private String moTa;
    private float tongDiem;

    public HocLieu() {
    }

    public HocLieu(String id, String tenHocLieu, String tenNguoiDung, String ngayTaoHocLieu,
                   String linhVuc, String mucDo, String moTa, float tongDiem) {
        this.id = id;
        this.tenHocLieu = tenHocLieu;
        this.tenNguoiDung = tenNguoiDung;
        this.ngayTaoHocLieu = ngayTaoHocLieu;
        this.linhVuc = linhVuc;
        this.mucDo = mucDo;
        this.moTa = moTa;
        this.tongDiem = tongDiem;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTenHocLieu() {
        return tenHocLieu;
    }

    public void setTenHocLieu(String tenHocLieu) {
        this.tenHocLieu = tenHocLieu;
    }

    public String getTenNguoiDung() {
        return tenNguoiDung;
    }

    public void setTenNguoiDung(String tenNguoiDung) {
        this.tenNguoiDung = tenNguoiDung;
    }

    public String getNgayTaoHocLieu() {
        return ngayTaoHocLieu;
    }

    public void setNgayTaoHocLieu(String ngayTaoHocLieu) {
        this.ngayTaoHocLieu = ngayTaoHocLieu;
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

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    public float getTongDiem() {
        return tongDiem;
    }

    public void setTongDiem(float tongDiem) {
        this.tongDiem = tongDiem;
    }
}
