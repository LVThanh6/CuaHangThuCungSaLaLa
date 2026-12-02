package entity;

import java.math.BigDecimal;
import java.util.Objects;

public class ChiTietDonThuoc_entity {
    private int soDong;
    private DonThuoc_entity maDonThuoc;
    private Thuoc_entity maThuoc;
    private String tenThuoc;
    private String donViTinh;
    private BigDecimal soLuong;
    private BigDecimal lieuLuong;

    public ChiTietDonThuoc_entity() {
    }

    public ChiTietDonThuoc_entity(int soDong, DonThuoc_entity maDonThuoc, Thuoc_entity maThuoc,
            BigDecimal soLuong, BigDecimal lieuLuong) {
        this.soDong = soDong;
        this.maDonThuoc = maDonThuoc;
        this.maThuoc = maThuoc;
        this.soLuong = soLuong;
        this.lieuLuong = lieuLuong;
    }

    public ChiTietDonThuoc_entity(int soDong, String maDonThuoc, String maThuoc,
            BigDecimal soLuong, BigDecimal lieuLuong) {
        this(soDong,
                maDonThuoc != null ? new DonThuoc_entity(maDonThuoc) : null,
                maThuoc != null ? new Thuoc_entity(maThuoc) : null,
                soLuong, lieuLuong);
    }

    public int getSoDong() {
        return soDong;
    }

    public void setSoDong(int soDong) {
        this.soDong = soDong;
    }

    public DonThuoc_entity getMaDonThuoc() {
        return maDonThuoc;
    }

    public void setMaDonThuoc(DonThuoc_entity maDonThuoc) {
        this.maDonThuoc = maDonThuoc;
    }

    public void setMaDonThuoc(String maDonThuoc) {
        this.maDonThuoc = maDonThuoc != null ? new DonThuoc_entity(maDonThuoc) : null;
    }

    public Thuoc_entity getMaThuoc() {
        return maThuoc;
    }

    public void setMaThuoc(Thuoc_entity maThuoc) {
        this.maThuoc = maThuoc;
    }

    public void setMaThuoc(String maThuoc) {
        this.maThuoc = maThuoc != null ? new Thuoc_entity(maThuoc) : null;
    }

    public String getTenThuoc() {
        return tenThuoc;
    }

    public void setTenThuoc(String tenThuoc) {
        this.tenThuoc = tenThuoc;
    }

    public String getDonViTinh() {
        return donViTinh;
    }

    public void setDonViTinh(String donViTinh) {
        this.donViTinh = donViTinh;
    }

    public BigDecimal getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(BigDecimal soLuong) {
        this.soLuong = soLuong;
    }

    public BigDecimal getLieuLuong() {
        return lieuLuong;
    }

    public void setLieuLuong(BigDecimal lieuLuong) {
        this.lieuLuong = lieuLuong;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        ChiTietDonThuoc_entity that = (ChiTietDonThuoc_entity) o;
        if (soDong <= 0 || that.soDong <= 0 || maDonThuoc == null || that.maDonThuoc == null) {
            return false;
        }
        return soDong == that.soDong
                && Objects.equals(maDonThuoc.getMaDonThuoc(), that.maDonThuoc.getMaDonThuoc());
    }

    @Override
    public int hashCode() {
        return Objects.hash(maDonThuoc == null ? null : maDonThuoc.getMaDonThuoc(), soDong);
    }

    @Override
    public String toString() {
        return "ChiTietDonThuoc{" +
                "maDonThuoc='" + (maDonThuoc == null ? null : maDonThuoc.getMaDonThuoc()) + '\'' +
                ", soDong=" + soDong +
                ", soLuong=" + soLuong +
                '}';
    }
}
