package entity;

import entity.NhanVien_entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Entity "Phiếu nhập kho" - SALALA Pet Shop.
 * Bảng: PhieuNhapKho(maPNK, ngayNhap, ghiChu, trangThai, maNhanVien, maNCC)
 * Chi tiết phiếu nằm ở entity riêng: ChiTietPhieuNhapKho_entity.
 */
public class PhieuNhapKho_entity {

    // ===== Trạng thái =====
    public enum TrangThai {
        CHO_XAC_NHAN("Chờ xác nhận"), DA_XAC_NHAN("Đã xác nhận"), DA_HUY("Đã hủy");

        private final String text;

        TrangThai(String text) {
            this.text = text;
        }

        public String getText() {
            return text;
        }

        /**
         * Chuyển chuỗi lưu trong CSDL về enum.
         * Dữ liệu mẫu trong SALALA_Database.sql dùng "Hoàn thành" -> coi là Đã xác
         * nhận.
         */
        public static TrangThai fromText(String s) {
            if (s != null && s.trim().equalsIgnoreCase("Hoàn thành"))
                return DA_XAC_NHAN;
            for (TrangThai t : values())
                if (t.text.equals(s))
                    return t;
            return CHO_XAC_NHAN;
        }
    }

    // ===== Thuộc tính =====
    private String maPNK; // PNK001, PNK002, ...
    private LocalDate ngayNhap;
    private NhanVien_entity nhanVien;
    private NhaCungCap_entity nhaCungCap;
    private String ghiChu = "";
    private TrangThai trangThai = TrangThai.CHO_XAC_NHAN;
    private List<ChiTietPhieuNhapKho_entity> chiTiet = new ArrayList<>();

    public PhieuNhapKho_entity() {
    }

    public PhieuNhapKho_entity(String maPNK) {
        this.maPNK = maPNK;
    }

    public PhieuNhapKho_entity(String maPNK, LocalDate ngayNhap, NhanVien_entity nhanVien,
            NhaCungCap_entity nhaCungCap, String ghiChu, TrangThai trangThai) {
        this.maPNK = maPNK;
        this.ngayNhap = ngayNhap;
        this.nhanVien = nhanVien;
        this.nhaCungCap = nhaCungCap;
        this.ghiChu = ghiChu;
        this.trangThai = trangThai;
    }

    public PhieuNhapKho_entity(String maPNK, LocalDate ngayNhap, String nhanVien,
            String nhaCungCap, String ghiChu, TrangThai trangThai) {
        this(maPNK, ngayNhap,
                nhanVien != null ? new NhanVien_entity(nhanVien) : null,
                nhaCungCap != null ? new NhaCungCap_entity(nhaCungCap) : null,
                ghiChu, trangThai);
    }

    public String getMaPNK() {
        return maPNK;
    }

    public void setMaPNK(String maPNK) {
        this.maPNK = maPNK;
    }

    public LocalDate getNgayNhap() {
        return ngayNhap;
    }

    public void setNgayNhap(LocalDate ngayNhap) {
        this.ngayNhap = ngayNhap;
    }

    public NhanVien_entity getNhanVien() {
        return nhanVien;
    }

    public void setNhanVien(NhanVien_entity nhanVien) {
        this.nhanVien = nhanVien;
    }

    public void setNhanVien(String nhanVien) {
        this.nhanVien = nhanVien != null ? new NhanVien_entity(nhanVien) : null;
    }

    public NhaCungCap_entity getNhaCungCap() {
        return nhaCungCap;
    }

    public void setNhaCungCap(NhaCungCap_entity nhaCungCap) {
        this.nhaCungCap = nhaCungCap;
    }

    public void setNhaCungCap(String nhaCungCap) {
        this.nhaCungCap = nhaCungCap != null ? new NhaCungCap_entity(nhaCungCap) : null;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    public TrangThai getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(TrangThai trangThai) {
        this.trangThai = trangThai;
    }

    // ===== Liên kết tới chi tiết phiếu =====
    public List<ChiTietPhieuNhapKho_entity> getChiTiet() {
        return chiTiet;
    }

    public void setChiTiet(List<ChiTietPhieuNhapKho_entity> chiTiet) {
        this.chiTiet = chiTiet;
    }

    public int tongSL() {
        int t = 0;
        for (ChiTietPhieuNhapKho_entity d : chiTiet)
            t += d.getSoLuong();
        return t;
    }

    public long tongTien() {
        long t = 0;
        for (ChiTietPhieuNhapKho_entity d : chiTiet)
            t += d.getThanhTien();
        return t;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof PhieuNhapKho_entity
                && Objects.equals(maPNK, ((PhieuNhapKho_entity) o).maPNK);
    }

    @Override
    public int hashCode() {
        return Objects.hash(maPNK);
    }

    @Override
    public String toString() {
        return maPNK + "  ·  " + (trangThai != null ? trangThai.getText() : "");
    }
}