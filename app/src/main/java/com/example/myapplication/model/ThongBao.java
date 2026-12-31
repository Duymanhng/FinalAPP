package com.example.myapplication.model;

import java.io.Serializable;

public class ThongBao implements Serializable {

    private static final long serialVersionUID = 1L;
    private String id;
    private String tieuDe;
    private String noiDung;
    private String nguoiGui;
    private String thoiGian;
    private long capNhatLuc;
    private int daDongBo;
    private int daXoa;
    private String doiTuongNhan = "Tất cả người dùng";
    private String emailNhan = "";
    private String loaiThongBao = "Học liệu mới";

    public ThongBao() {
    }

    public ThongBao(String id, String tieuDe, String noiDung, String nguoiGui, String thoiGian) {
        this.id = id;
        this.tieuDe = tieuDe;
        this.noiDung = noiDung;
        this.nguoiGui = nguoiGui;
        this.thoiGian = thoiGian;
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

    public String getTieuDe() {
        return tieuDe;
    }

    public void setTieuDe(String tieuDe) {
        this.tieuDe = tieuDe;
    }

    public String getNoiDung() {
        return noiDung;
    }

    public void setNoiDung(String noiDung) {
        this.noiDung = noiDung;
    }

    public String getNguoiGui() {
        return nguoiGui;
    }

    public void setNguoiGui(String nguoiGui) {
        this.nguoiGui = nguoiGui;
    }

    public String getThoiGian() {
        return thoiGian;
    }

    public void setThoiGian(String thoiGian) {
        this.thoiGian = thoiGian;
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

    public String getDoiTuongNhan() {
        return doiTuongNhan;
    }

    public void setDoiTuongNhan(String doiTuongNhan) {
        this.doiTuongNhan = doiTuongNhan != null ? doiTuongNhan : "";
    }

    public String getEmailNhan() {
        return emailNhan;
    }

    public void setEmailNhan(String emailNhan) {
        this.emailNhan = emailNhan != null ? emailNhan : "";
    }

    public String getLoaiThongBao() {
        return loaiThongBao;
    }

    public void setLoaiThongBao(String loaiThongBao) {
        this.loaiThongBao = loaiThongBao != null ? loaiThongBao : "Học liệu mới";
    }
}
