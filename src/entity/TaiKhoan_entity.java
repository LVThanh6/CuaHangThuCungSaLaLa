package entity;

import java.io.Serializable;
import java.util.Objects;

/**
 * Entity đại diện cho bảng TaiKhoan trong CSDL SALALA.
 */
public class TaiKhoan_entity implements Serializable {
    private static final long serialVersionUID = 1L;

    private String maTK;
    private String tenDangNhap;
    private String matKhau;
    private String vaiTro;
    private boolean trangThai;
    private String maNhanVienQuanLy;

    public TaiKhoan_entity() {
    }

    public TaiKhoan_entity(String maTK) {
        this.maTK = maTK;
    }

    public TaiKhoan_entity(String maTK, String tenDangNhap, String matKhau, String vaiTro, boolean trangThai,
            String maNhanVienQuanLy) {
        this.maTK = maTK;
        this.tenDangNhap = tenDangNhap;
        this.matKhau = matKhau;
        this.vaiTro = vaiTro;
        this.trangThai = trangThai;
        this.maNhanVienQuanLy = maNhanVienQuanLy;
    }

    public String getMaTK() {
        return maTK;
    }

    public void setMaTK(String maTK) {
        this.maTK = maTK;
    }

    public String getTenDangNhap() {
        return tenDangNhap;
    }

    public void setTenDangNhap(String tenDangNhap) {
        this.tenDangNhap = tenDangNhap;
    }

    public String getMatKhau() {
        return matKhau;
    }

    public void setMatKhau(String matKhau) {
        this.matKhau = matKhau;
    }

    public String getVaiTro() {
        return vaiTro;
    }

    public void setVaiTro(String vaiTro) {
        this.vaiTro = vaiTro;
    }

    public boolean isTrangThai() {
        return trangThai;
    }

    public void setTrangThai(boolean trangThai) {
        this.trangThai = trangThai;
    }

    public String getMaNhanVienQuanLy() {
        return maNhanVienQuanLy;
    }

    public void setMaNhanVienQuanLy(String maNhanVienQuanLy) {
        this.maNhanVienQuanLy = maNhanVienQuanLy;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        TaiKhoan_entity taiKhoan = (TaiKhoan_entity) o;
        return Objects.equals(maTK, taiKhoan.maTK);
    }

    @Override
    public int hashCode() {
        return Objects.hash(maTK);
    }

    @Override
    public String toString() {
        return "TaiKhoan{" +
                "maTK='" + maTK + '\'' +
                ", tenDangNhap='" + tenDangNhap + '\'' +
                ", vaiTro='" + vaiTro + '\'' +
                ", trangThai=" + trangThai +
                '}';
    }
}
