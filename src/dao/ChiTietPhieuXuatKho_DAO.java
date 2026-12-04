package dao;

import connectDB.ConnectDB;
import entity.ChiTietPhieuXuatKho_entity;
import entity.PhieuXuatKho_entity.TrangThai;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * DAO "Chi tiết phiếu xuất kho".
 *
 * Bảng thật trong CSDL SALALA (chỉ đọc/ghi các bảng của phiếu xuất kho):
 *   ChiTietPhieuXuatKho(maPXK, soDong, maVT, soLuong)   -- khóa chính (maPXK, soDong)
 * Bảng chỉ đọc để hiển thị:
 *   VatTu(maVT, tenVT, giaNhap, maThuoc, ...)   -> tên vật tư, đơn giá (= giaNhap hiện tại)
 *   Thuoc(maThuoc, donViTinh)                   -> đơn vị (vật tư không phải thuốc: "-")
 *
 * Quy tắc: các thao tác ghi lẻ (insert/update/delete/replaceAll) chỉ chạy khi phiếu đang "Nháp".
 * Các hàm có tham số Connection dùng để chạy chung transaction với PhieuXuatKho_DAO.
 * Các hàm không có tham số Connection tự dùng kết nối chung của ConnectDB.
 */
public class ChiTietPhieuXuatKho_DAO {

    /** Đơn vị hiển thị khi vật tư không gắn với thuốc (VatTu không có cột đơn vị). */
    static final String DON_VI_MAC_DINH = "-";

    /** Điều kiện: phiếu đang Nháp (tham số: maPXK, trangThai). */
    private static final String PHIEU_NHAP =
            "EXISTS (SELECT 1 FROM PhieuXuatKho WHERE maPXK = ? AND trangThai = ?)";

    private static final String SELECT_CHI_TIET =
            "SELECT c.maPXK, c.soDong, c.maVT, v.tenVT, "
                    + "COALESCE(t.donViTinh, N'" + DON_VI_MAC_DINH + "') AS donVi, c.soLuong, v.giaNhap "
                    + "FROM ChiTietPhieuXuatKho c "
                    + "JOIN VatTu v ON v.maVT = c.maVT "
                    + "LEFT JOIN Thuoc t ON t.maThuoc = v.maThuoc ";

    private Connection conn() throws SQLException {
        Connection c = ConnectDB.getInstance().getConnection();
        if (c == null) throw new SQLException("Không kết nối được CSDL SALALA.");
        return c;
    }

    // ===================================================================
    // Truy vấn
    // ===================================================================
    /** Các dòng vật tư của một phiếu (JOIN VatTu, Thuoc để lấy tên, đơn vị, giá nhập). */
    public List<ChiTietPhieuXuatKho_entity> getByMaPhieu(String maPXK) {
        List<ChiTietPhieuXuatKho_entity> ds = new ArrayList<>();
        String sql = SELECT_CHI_TIET + "WHERE c.maPXK = ? ORDER BY c.soDong";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, maPXK);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ds.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ds;
    }

    /** Chi tiết của TẤT CẢ phiếu, gom theo maPXK (1 câu lệnh, dùng cho PhieuXuatKho_DAO.getAll). */
    public Map<String, List<ChiTietPhieuXuatKho_entity>> getAllGroupByPhieu() throws SQLException {
        Map<String, List<ChiTietPhieuXuatKho_entity>> theoPhieu = new LinkedHashMap<>();
        try (PreparedStatement ps = conn().prepareStatement(SELECT_CHI_TIET + "ORDER BY c.maPXK, c.soDong");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                theoPhieu.computeIfAbsent(rs.getString("maPXK"), k -> new ArrayList<>()).add(mapRow(rs));
            }
        }
        return theoPhieu;
    }

    /** Một dòng chi tiết theo (maPXK, maVT); không có -> null. */
    public ChiTietPhieuXuatKho_entity getById(String maPXK, String maVT) {
        String sql = SELECT_CHI_TIET + "WHERE c.maPXK = ? AND c.maVT = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, maPXK);
            ps.setString(2, maVT);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /** Kiểm tra vật tư đã có trong phiếu chưa. */
    public boolean tonTai(String maPXK, String maVT) {
        String sql = "SELECT 1 FROM ChiTietPhieuXuatKho WHERE maPXK = ? AND maVT = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, maPXK);
            ps.setString(2, maVT);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Tổng số lượng xuất của phiếu. */
    public int tongSoLuong(String maPXK) {
        String sql = "SELECT COALESCE(SUM(soLuong), 0) FROM ChiTietPhieuXuatKho WHERE maPXK = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, maPXK);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getBigDecimal(1).intValue();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /** Tổng tiền (soLuong x giaNhap hiện tại của vật tư) của phiếu. */
    public long tongTien(String maPXK) {
        String sql = "SELECT COALESCE(SUM(c.soLuong * v.giaNhap), 0) "
                + "FROM ChiTietPhieuXuatKho c JOIN VatTu v ON v.maVT = c.maVT WHERE c.maPXK = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, maPXK);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getBigDecimal(1).longValue();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // ===================================================================
    // Thêm / sửa / xóa (tự quản lý kết nối)
    // ===================================================================
    /**
     * Thêm một dòng chi tiết với số dòng kế tiếp trong phiếu.
     * Trả về false nếu phiếu không còn Nháp, vật tư đã có trong phiếu, hoặc lỗi.
     */
    public boolean insert(ChiTietPhieuXuatKho_entity ct) {
        String maPXK = ct.getMaPhieu() != null ? ct.getMaPhieu().getMaPhieu() : null;
        String maVT = ct.getMaVT() != null ? ct.getMaVT().getMaVT() : null;
        try {
            Connection c = conn();
            if (!isNhap(c, maPXK) || tonTai(maPXK, maVT)) return false;
            return insert(c, ct);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Cập nhật số lượng của một dòng (chỉ khi phiếu Nháp; đơn giá không lưu trong bảng nên không cập nhật). */
    public boolean update(ChiTietPhieuXuatKho_entity ct) {
        String maPXK = ct.getMaPhieu() != null ? ct.getMaPhieu().getMaPhieu() : null;
        String sql = "UPDATE ChiTietPhieuXuatKho SET soLuong = ? WHERE maPXK = ? AND maVT = ? AND " + PHIEU_NHAP;
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, ct.getSoLuong());
            ps.setString(2, maPXK);
            ps.setString(3, ct.getMaVT() != null ? ct.getMaVT().getMaVT() : null);
            ps.setString(4, maPXK);
            ps.setString(5, TrangThai.NHAP.getDbText());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Xóa một dòng vật tư khỏi phiếu (chỉ khi phiếu Nháp). */
    public boolean delete(String maPXK, String maVT) {
        String sql = "DELETE FROM ChiTietPhieuXuatKho WHERE maPXK = ? AND maVT = ? AND " + PHIEU_NHAP;
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, maPXK);
            ps.setString(2, maVT);
            ps.setString(3, maPXK);
            ps.setString(4, TrangThai.NHAP.getDbText());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Xóa toàn bộ chi tiết của một phiếu (chỉ khi phiếu Nháp). Trả về false nếu phiếu không phải Nháp. */
    public boolean deleteByMaPhieu(String maPXK) {
        try {
            Connection c = conn();
            if (!isNhap(c, maPXK)) return false;
            deleteByMaPhieu(c, maPXK);
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Thay toàn bộ chi tiết của phiếu bằng danh sách mới (1 transaction, chỉ khi phiếu Nháp). */
    public boolean replaceAll(String maPXK, List<ChiTietPhieuXuatKho_entity> ds) {
        Connection c = null;
        try {
            c = conn();
            c.setAutoCommit(false);
            if (!isNhap(c, maPXK)) {
                c.rollback();
                return false;
            }
            deleteByMaPhieu(c, maPXK);
            insertAll(c, maPXK, ds);
            c.commit();
            return true;
        } catch (SQLException e) {
            rollback(c);
            e.printStackTrace();
            return false;
        } finally {
            resetAutoCommit(c);
        }
    }

    // ===================================================================
    // Hàm dùng chung transaction (truyền Connection từ bên ngoài)
    // ===================================================================
    /** Thêm một dòng bằng connection đang dùng; ném SQLException để caller rollback. */
    public boolean insert(Connection c, ChiTietPhieuXuatKho_entity ct) throws SQLException {
        String maPXK = ct.getMaPhieu() != null ? ct.getMaPhieu().getMaPhieu() : null;
        int soDong = nextSoDong(c, maPXK);
        String sql = "INSERT INTO ChiTietPhieuXuatKho(maPXK, soDong, maVT, soLuong) VALUES (?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maPXK);
            ps.setInt(2, soDong);
            ps.setString(3, ct.getMaVT() != null ? ct.getMaVT().getMaVT() : null);
            ps.setInt(4, ct.getSoLuong());
            boolean ok = ps.executeUpdate() > 0;
            if (ok) ct.setSoDong(soDong);
            return ok;
        }
    }

    /** Thêm nhiều dòng bằng batch; maPXK của từng dòng được gán theo tham số maPXK. */
    public void insertAll(Connection c, String maPXK, List<ChiTietPhieuXuatKho_entity> ds) throws SQLException {
        if (ds == null || ds.isEmpty()) return;
        String sql = "INSERT INTO ChiTietPhieuXuatKho(maPXK, soDong, maVT, soLuong) VALUES (?,?,?,?)";
        Set<String> daCo = new HashSet<>();
        for (ChiTietPhieuXuatKho_entity ct : ds) {
            String maVT = ct.getMaVT() != null ? ct.getMaVT().getMaVT() : null;
            if (!daCo.add(maVT))
                throw new SQLException("Vật tư " + maVT + " xuất hiện nhiều lần trong phiếu " + maPXK + ".");
        }
        int firstSoDong = nextSoDong(c, maPXK);
        int nextSoDong = firstSoDong;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (ChiTietPhieuXuatKho_entity ct : ds) {
                ps.setString(1, maPXK);
                ps.setInt(2, nextSoDong++);
                ps.setString(3, ct.getMaVT() != null ? ct.getMaVT().getMaVT() : null);
                ps.setInt(4, ct.getSoLuong());
                ps.addBatch();
            }
            ps.executeBatch();
        }
        for (ChiTietPhieuXuatKho_entity ct : ds) ct.setSoDong(firstSoDong++);
    }

    /** Xóa toàn bộ chi tiết của phiếu bằng connection đang dùng. */
    public void deleteByMaPhieu(Connection c, String maPXK) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM ChiTietPhieuXuatKho WHERE maPXK = ?")) {
            ps.setString(1, maPXK);
            ps.executeUpdate();
        }
    }

    // ===================================================================
    // Hàm hỗ trợ
    // ===================================================================
    private boolean isNhap(Connection c, String maPXK) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM PhieuXuatKho WHERE maPXK = ? AND trangThai = ?")) {
            ps.setString(1, maPXK);
            ps.setString(2, TrangThai.NHAP.getDbText());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Số dòng kế tiếp trong một phiếu xuất. */
    private int nextSoDong(Connection c, String maPXK) throws SQLException {
        String sql = "SELECT COALESCE(MAX(soDong), 0) + 1 FROM ChiTietPhieuXuatKho WHERE maPXK = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maPXK);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 1;
            }
        }
    }

    private ChiTietPhieuXuatKho_entity mapRow(ResultSet rs) throws SQLException {
        ChiTietPhieuXuatKho_entity ct = new ChiTietPhieuXuatKho_entity(
                rs.getString("maPXK"),
                rs.getString("maVT"),
                rs.getString("tenVT"),
                rs.getString("donVi"),
                toInt(rs.getBigDecimal("soLuong")),
                toLong(rs.getBigDecimal("giaNhap")));
        ct.setSoDong(rs.getInt("soDong"));
        return ct;
    }

    static int toInt(BigDecimal v) { return v == null ? 0 : v.intValue(); }

    static long toLong(BigDecimal v) { return v == null ? 0L : v.longValue(); }

    private void rollback(Connection c) {
        try { if (c != null) c.rollback(); } catch (SQLException ignored) { }
    }

    private void resetAutoCommit(Connection c) {
        try { if (c != null) c.setAutoCommit(true); } catch (SQLException ignored) { }
    }
}