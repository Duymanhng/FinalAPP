package com.example.myapplication.model;

import java.io.Serializable;

public class TienDoCaNhan implements Serializable {

    private static final long serialVersionUID = 1L;
    private String userId;
    private String hocLieuId;
    private boolean yeuThich;
    private int phanTramDoc;
    private String ghiChu;
    private long capNhatLuc;
    private int daDongBo;
    private int daXoa;

    public TienDoCaNhan() {
    }

    public TienDoCaNhan(String userId, String hocLieuId, boolean yeuThich, int phanTramDoc, String ghiChu) {
        this.userId = userId;
        this.hocLieuId = hocLieuId;
        this.yeuThich = yeuThich;
        this.phanTramDoc = phanTramDoc;
        this.ghiChu = ghiChu;
        this.capNhatLuc = System.currentTimeMillis();
        this.daDongBo = 0;
        this.daXoa = 0;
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

    public boolean isYeuThich() {
        return yeuThich;
    }

    public void setYeuThich(boolean yeuThich) {
        this.yeuThich = yeuThich;
    }

    public int getPhanTramDoc() {
        return phanTramDoc;
    }

    public void setPhanTramDoc(int phanTramDoc) {
        this.phanTramDoc = phanTramDoc;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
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
