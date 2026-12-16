package com.example.myapplication.model;

import java.io.Serializable;

public class LichDoc implements Serializable {

    private static final long serialVersionUID = 1L;
    private String id;
    private String userId;
    private String hocLieuId;
    private String tieuDe;
    private String thoiGianNhac;
    private boolean daHoanThanh;
    private long capNhatLuc;
    private int daDongBo;
    private int daXoa;

    public LichDoc() {
    }

    public LichDoc(String id, String userId, String hocLieuId, String tieuDe, String thoiGianNhac, boolean daHoanThanh) {
        this.id = id;
        this.userId = userId;
        this.hocLieuId = hocLieuId;
        this.tieuDe = tieuDe;
        this.thoiGianNhac = thoiGianNhac;
        this.daHoanThanh = daHoanThanh;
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

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getHocLieuId() {
        return hocLieuId;
    }

    public void setHocLieuId(String hocLieuId) {
        this.hocLieuId = hocLieuId;
    }

    public String getTieuDe() {
        return tieuDe;
    }

    public void setTieuDe(String tieuDe) {
        this.tieuDe = tieuDe;
    }

    public String getThoiGianNhac() {
        return thoiGianNhac;
    }

    public void setThoiGianNhac(String thoiGianNhac) {
        this.thoiGianNhac = thoiGianNhac;
    }

    public boolean isDaHoanThanh() {
        return daHoanThanh;
    }

    public void setDaHoanThanh(boolean daHoanThanh) {
        this.daHoanThanh = daHoanThanh;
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
