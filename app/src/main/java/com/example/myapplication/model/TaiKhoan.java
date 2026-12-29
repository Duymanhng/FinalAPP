package com.example.myapplication.model;

import com.google.firebase.database.Exclude;

import java.io.Serializable;

public class TaiKhoan implements Serializable {

    private static final long serialVersionUID = 1L;
    private String id;
    private String hoTen;
    private String email;
    private String matKhau;
    private String vaiTro;
    private String lop;
    private String truong;
    private String anhDaiDien;
    private long capNhatLuc;
    private int daDongBo;
    private int daXoa;

    public TaiKhoan() {
    }

    public TaiKhoan(String id, String hoTen, String email, String matKhau, String vaiTro, String lop, String truong) {
        this.id = id;
        this.hoTen = hoTen;
        this.email = email;
        this.matKhau = matKhau;
        this.vaiTro = vaiTro;
        this.lop = lop;
        this.truong = truong;
        this.anhDaiDien = "";
        this.capNhatLuc = System.currentTimeMillis();
        this.daDongBo = 0;
        this.daXoa = 0;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getHoTen() {
        return hoTen;
    }

    public void setHoTen(String hoTen) {
        this.hoTen = hoTen;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @Exclude
    public String getMatKhau() {
        return matKhau;
    }

    @Exclude
    public void setMatKhau(String matKhau) {
        this.matKhau = matKhau;
    }

    public String getVaiTro() {
        return vaiTro;
    }

    public void setVaiTro(String vaiTro) {
        this.vaiTro = vaiTro;
    }

    public String getLop() {
        return lop;
    }

    public void setLop(String lop) {
        this.lop = lop;
    }

    public String getTruong() {
        return truong;
    }

    public void setTruong(String truong) {
        this.truong = truong;
    }

    public String getAnhDaiDien() {
        return anhDaiDien;
    }

    public void setAnhDaiDien(String anhDaiDien) {
        this.anhDaiDien = anhDaiDien;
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
}
