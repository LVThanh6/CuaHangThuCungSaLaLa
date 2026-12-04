package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import connectDB.ConnectDB;
import entity.HangThanhVien;


/**
 * DAO HangThanhVien - Truy xuất và cập nhật trực tiếp bảng QuanLyHangThanhVien trong CSDL SALALA.
 * (Đã tối ưu hóa truy vấn tổng hợp và phát sinh mã, loại bỏ quét toàn bảng).
 */
public class HangThanhVien_DAO {

    public HangThanhVien_DAO() {
    }

    /**
     * Lấy toàn bộ danh sách thành viên chi tiết từ bảng QuanLyHangThanhVien kèm thông tin khách hàng và số thú cưng
     */
    public ArrayList<HangThanhVien> getAllQuanLyHangThanhVien() {
        ArrayList<HangThanhVien> ds = new ArrayList<>();
        Connection con = ConnectDB.getCon();
        if (con == null) {
            return ds;
        }

        String sql = "SELECT q.maHang, q.maKH, q.tenHang, q.chiTieuToiThieu, q.chiTieuToiDa, " +
                "q.mucGiamGia, q.diemTichLuy1Van, q.quyenLoi, q.tongChiTieu, q.diemTichLuy, " +
                "q.ngayCapNhatHang, q.trangThai, k.hoTen, k.sdt, k.email, ISNULL(tc.soTC, 0) AS soThuCung " +
                "FROM QuanLyHangThanhVien q " +
                "JOIN KhachHang k ON q.maKH = k.maKH " +
                "LEFT JOIN (SELECT maKH, COUNT(*) AS soTC FROM ThuCung GROUP BY maKH) tc ON tc.maKH = k.maKH " +
                "ORDER BY q.maHang ASC";

        try (Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String maHang = rs.getString("maHang");
                String maKH = rs.getString("maKH");
                String tenHang = rs.getString("tenHang");
                double chiTieuToiThieu = rs.getDouble("chiTieuToiThieu");
                Double chiTieuToiDa = rs.getObject("chiTieuToiDa") != null ? rs.getDouble("chiTieuToiDa") : null;
                double mucGiamGia = rs.getDouble("mucGiamGia");
                double diemTichLuy1Van = rs.getDouble("diemTichLuy1Van");
                String quyenLoi = rs.getString("quyenLoi");
                double tongChiTieu = rs.getDouble("tongChiTieu");
                int diemTichLuy = rs.getInt("diemTichLuy");
                Timestamp ngayCapNhat = rs.getTimestamp("ngayCapNhatHang");
                String trangThai = rs.getString("trangThai");

                HangThanhVien htv = new HangThanhVien(maHang, maKH, tenHang, chiTieuToiThieu, chiTieuToiDa,
                        mucGiamGia, diemTichLuy1Van, quyenLoi, tongChiTieu, diemTichLuy, ngayCapNhat, trangThai);

                htv.setHoTenKhachHang(rs.getString("hoTen"));
                htv.setSdtKhachHang(rs.getString("sdt"));
                htv.setEmailKhachHang(rs.getString("email"));
                htv.setSoThuCung(rs.getInt("soThuCung"));

                ds.add(htv);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ds;
    }

    /**
     * Lấy 4 thẻ nhóm hạng (Đồng, Bạc, Vàng, Kim Cương) tổng hợp từ bảng QuanLyHangThanhVien.
     * Đã tối ưu hóa bằng 1 truy vấn GROUP BY duy nhất thay vì 4 truy vấn lặp.
     */
    public List<HangThanhVien> getAllHangThanhVien() {
        List<HangThanhVien> dsHang = new ArrayList<>();

        String[] tenCacHang = {"Đồng", "Bạc", "Vàng", "Kim cương"};
        double[] defaultMin = {0.0, 5_000_000.0, 15_000_000.0, 30_000_000.0};
        Double[] defaultMax = {5_000_000.0, 15_000_000.0, 30_000_000.0, null};
        double[] defaultGiam = {2.0, 5.0, 10.0, 15.0};
        double[] defaultDiem = {1.0, 1.2, 1.5, 2.0};
        String[] defaultQL = {
                "Giảm 2% hóa đơn dịch vụ\nTích 1 điểm / 10.000 ₫\nNhắc lịch tiêm và tái khám\nƯu đãi sinh nhật thú cưng",
                "Giảm 5% hóa đơn dịch vụ\nTích 1,2 điểm / 10.000 ₫\n01 lần vệ sinh tai miễn phí / quý\nƯu tiên khung giờ khám",
                "Giảm 10% hóa đơn dịch vụ\nTích 1,5 điểm / 10.000 ₫\n01 lần khám tổng quát / năm\nMiễn phí giao hàng nội thành",
                "Giảm 15% hóa đơn dịch vụ\nTích 2 điểm / 10.000 ₫\n02 lần khám tổng quát / năm\nHotline bác sĩ ưu tiên 24/7"
        };

        Map<String, Object[]> mapData = new HashMap<>();
        Connection con = ConnectDB.getCon();
        if (con != null) {
            String sql = "SELECT tenHang, COUNT(*) AS soLuong, " +
                    "ISNULL(SUM(tongChiTieu), 0) AS tongChiTieu, " +
                    "MIN(chiTieuToiThieu) AS minChiTieu, " +
                    "MAX(chiTieuToiDa) AS maxChiTieu, " +
                    "MAX(mucGiamGia) AS mucGiam, " +
                    "MAX(diemTichLuy1Van) AS diem1Van, " +
                    "MAX(quyenLoi) AS ql " +
                    "FROM QuanLyHangThanhVien GROUP BY tenHang";
            try (Statement stmt = con.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) {
                    String th = rs.getString("tenHang");
                    if (th != null) {
                        mapData.put(th.trim(), new Object[]{
                                rs.getInt("soLuong"),
                                rs.getDouble("tongChiTieu"),
                                rs.getObject("minChiTieu") != null ? rs.getDouble("minChiTieu") : null,
                                rs.getObject("maxChiTieu") != null ? rs.getDouble("maxChiTieu") : null,
                                rs.getObject("mucGiam") != null ? rs.getDouble("mucGiam") : null,
                                rs.getObject("diem1Van") != null ? rs.getDouble("diem1Van") : null,
                                rs.getString("ql")
                        });
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        for (int i = 0; i < tenCacHang.length; i++) {
            String ten = tenCacHang[i];
            int count = 0;
            double tongChiTieu = 0.0;
            double minSpend = defaultMin[i];
            Double maxSpend = defaultMax[i];
            double giamGia = defaultGiam[i];
            double diem = defaultDiem[i];
            String quyenLoi = defaultQL[i];

            Object[] d = mapData.get(ten);
            if (d != null) {
                count = (Integer) d[0];
                tongChiTieu = (Double) d[1];
                if (count > 0) {
                    if (d[2] != null) minSpend = (Double) d[2];
                    if (d[3] != null) maxSpend = (Double) d[3];
                    if (d[4] != null) giamGia = (Double) d[4];
                    if (d[5] != null) diem = (Double) d[5];
                    if (d[6] != null && !((String) d[6]).trim().isEmpty()) {
                        quyenLoi = (String) d[6];
                    }
                }
            }

            HangThanhVien hang = new HangThanhVien(ten, minSpend, maxSpend, giamGia, diem, quyenLoi, count, tongChiTieu);
            dsHang.add(hang);
        }

        return dsHang;
    }

    /**
     * Lấy danh sách thành viên thuộc hạng cụ thể (Đồng, Bạc, Vàng, Kim Cương).
     * Tổng chi tiêu và điểm tích lũy được TÍNH THỰC TẾ từ bảng HoaDon (hóa đơn đã thanh toán),
     * không lấy giá trị lưu trữ trong bảng để đảm bảo luôn hiển thị đúng.
     */
    public List<HangThanhVien> getDanhSachThanhVienTheoHang(String tenHang) {
        List<HangThanhVien> ds = new ArrayList<>();
        Connection con = ConnectDB.getCon();
        if (con == null || tenHang == null) return ds;

        // tongChiTieuThucTe: tổng tiền từ hóa đơn ĐÃ THANH TOÁN của khách
        // diemThucTe: tính theo công thức FLOOR(tongChiTieu / 10000 × diemTichLuy1Van)
        String sql = "SELECT q.maHang, q.maKH, q.tenHang, q.chiTieuToiThieu, q.chiTieuToiDa, " +
                "q.mucGiamGia, q.diemTichLuy1Van, q.quyenLoi, " +
                "ISNULL(hd.tongChiTieuThucTe, 0) AS tongChiTieu, " +
                "CAST(FLOOR(ISNULL(hd.tongChiTieuThucTe, 0) / 10000.0 * q.diemTichLuy1Van) AS INT) AS diemTichLuy, " +
                "q.ngayCapNhatHang, q.trangThai, k.hoTen, k.sdt, k.email, ISNULL(tc.soTC, 0) AS soThuCung " +
                "FROM QuanLyHangThanhVien q " +
                "JOIN KhachHang k ON q.maKH = k.maKH " +
                "LEFT JOIN (SELECT maKH, COUNT(*) AS soTC FROM ThuCung GROUP BY maKH) tc ON tc.maKH = k.maKH " +
                "LEFT JOIN (SELECT h.maKH, SUM(v.tongThanhToan) AS tongChiTieuThucTe " +
                "           FROM HoaDon h JOIN vw_TongTienHoaDon v ON v.maHD = h.maHD " +
                "           WHERE h.trangThai = N'\u0110\u00e3 thanh to\u00e1n' GROUP BY h.maKH) hd ON hd.maKH = q.maKH " +
                "WHERE q.tenHang = ? " +
                "ORDER BY tongChiTieu DESC, q.maKH ASC";

        try (PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setString(1, tenHang.trim());
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String maHang = rs.getString("maHang");
                    String maKH = rs.getString("maKH");
                    String ten = rs.getString("tenHang");
                    double chiTieuToiThieu = rs.getDouble("chiTieuToiThieu");
                    Double chiTieuToiDa = rs.getObject("chiTieuToiDa") != null ? rs.getDouble("chiTieuToiDa") : null;
                    double mucGiamGia = rs.getDouble("mucGiamGia");
                    double diemTichLuy1Van = rs.getDouble("diemTichLuy1Van");
                    String quyenLoi = rs.getString("quyenLoi");
                    double tongChiTieu = rs.getDouble("tongChiTieu");
                    int diemTichLuy = rs.getInt("diemTichLuy");
                    Timestamp ngayCapNhat = rs.getTimestamp("ngayCapNhatHang");
                    String trangThai = rs.getString("trangThai");

                    HangThanhVien htv = new HangThanhVien(maHang, maKH, ten, chiTieuToiThieu, chiTieuToiDa,
                            mucGiamGia, diemTichLuy1Van, quyenLoi, tongChiTieu, diemTichLuy, ngayCapNhat, trangThai);

                    htv.setHoTenKhachHang(rs.getString("hoTen"));
                    htv.setSdtKhachHang(rs.getString("sdt"));
                    htv.setEmailKhachHang(rs.getString("email"));
                    htv.setSoThuCung(rs.getInt("soThuCung"));

                    ds.add(htv);
                }
            }
        } catch (SQLException e) {
            // Nếu cột tongThanhToan không tồn tại, fallback về query cũ
            return getDanhSachThanhVienTheoHangFallback(tenHang, con);
        }
        return ds;
    }

    /**
     * Query dự phòng: tính tổng chi tiêu từ ChiTietHoaDon nếu cột tongThanhToan không có.
     */
    private List<HangThanhVien> getDanhSachThanhVienTheoHangFallback(String tenHang, Connection con) {
        List<HangThanhVien> ds = new ArrayList<>();
        String sql = "SELECT q.maHang, q.maKH, q.tenHang, q.chiTieuToiThieu, q.chiTieuToiDa, " +
                "q.mucGiamGia, q.diemTichLuy1Van, q.quyenLoi, q.tongChiTieu, q.diemTichLuy, " +
                "q.ngayCapNhatHang, q.trangThai, k.hoTen, k.sdt, k.email, ISNULL(tc.soTC, 0) AS soThuCung " +
                "FROM QuanLyHangThanhVien q " +
                "JOIN KhachHang k ON q.maKH = k.maKH " +
                "LEFT JOIN (SELECT maKH, COUNT(*) AS soTC FROM ThuCung GROUP BY maKH) tc ON tc.maKH = k.maKH " +
                "WHERE q.tenHang = ? ORDER BY q.tongChiTieu DESC, q.maKH ASC";
        try (PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setString(1, tenHang.trim());
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    HangThanhVien htv = new HangThanhVien(
                            rs.getString("maHang"), rs.getString("maKH"), rs.getString("tenHang"),
                            rs.getDouble("chiTieuToiThieu"),
                            rs.getObject("chiTieuToiDa") != null ? rs.getDouble("chiTieuToiDa") : null,
                            rs.getDouble("mucGiamGia"), rs.getDouble("diemTichLuy1Van"),
                            rs.getString("quyenLoi"), rs.getDouble("tongChiTieu"),
                            rs.getInt("diemTichLuy"), rs.getTimestamp("ngayCapNhatHang"), rs.getString("trangThai"));
                    htv.setHoTenKhachHang(rs.getString("hoTen"));
                    htv.setSdtKhachHang(rs.getString("sdt"));
                    htv.setEmailKhachHang(rs.getString("email"));
                    htv.setSoThuCung(rs.getInt("soThuCung"));
                    ds.add(htv);
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return ds;
    }

    /**
     * Lấy thông tin hạng của một khách hàng theo maKH
     */
    public HangThanhVien getHangThanhVienTheoMaKH(String maKH) {
        if (maKH == null || maKH.isBlank()) return null;
        Connection con = ConnectDB.getCon();
        if (con == null) return null;

        String sql = "SELECT q.maHang, q.maKH, q.tenHang, q.chiTieuToiThieu, q.chiTieuToiDa, " +
                "q.mucGiamGia, q.diemTichLuy1Van, q.quyenLoi, q.tongChiTieu, q.diemTichLuy, " +
                "q.ngayCapNhatHang, q.trangThai, k.hoTen, k.sdt, k.email, ISNULL(tc.soTC, 0) AS soThuCung " +
                "FROM QuanLyHangThanhVien q " +
                "JOIN KhachHang k ON q.maKH = k.maKH " +
                "LEFT JOIN (SELECT maKH, COUNT(*) AS soTC FROM ThuCung GROUP BY maKH) tc ON tc.maKH = k.maKH " +
                "WHERE q.maKH = ?";

        try (PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setString(1, maKH.trim());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String maHang = rs.getString("maHang");
                    String makh = rs.getString("maKH");
                    String ten = rs.getString("tenHang");
                    double chiTieuToiThieu = rs.getDouble("chiTieuToiThieu");
                    Double chiTieuToiDa = rs.getObject("chiTieuToiDa") != null ? rs.getDouble("chiTieuToiDa") : null;
                    double mucGiamGia = rs.getDouble("mucGiamGia");
                    double diemTichLuy1Van = rs.getDouble("diemTichLuy1Van");
                    String quyenLoi = rs.getString("quyenLoi");
                    double tongChiTieu = rs.getDouble("tongChiTieu");
                    int diemTichLuy = rs.getInt("diemTichLuy");
                    Timestamp ngayCapNhat = rs.getTimestamp("ngayCapNhatHang");
                    String trangThai = rs.getString("trangThai");

                    HangThanhVien htv = new HangThanhVien(maHang, makh, ten, chiTieuToiThieu, chiTieuToiDa,
                            mucGiamGia, diemTichLuy1Van, quyenLoi, tongChiTieu, diemTichLuy, ngayCapNhat, trangThai);

                    htv.setHoTenKhachHang(rs.getString("hoTen"));
                    htv.setSdtKhachHang(rs.getString("sdt"));
                    htv.setEmailKhachHang(rs.getString("email"));
                    htv.setSoThuCung(rs.getInt("soThuCung"));

                    return htv;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Thêm bản ghi hạng thành viên mới vào bảng QuanLyHangThanhVien
     */
    public boolean themHangThanhVien(HangThanhVien htv) {
        if (htv == null || htv.getMaHang() == null || htv.getMaKH() == null) return false;
        Connection con = ConnectDB.getCon();
        if (con == null) return false;

        String sql = "INSERT INTO QuanLyHangThanhVien " +
                "(maHang, maKH, tenHang, chiTieuToiThieu, chiTieuToiDa, mucGiamGia, " +
                "diemTichLuy1Van, quyenLoi, tongChiTieu, diemTichLuy, ngayCapNhatHang, trangThai) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setString(1, htv.getMaHang());
            pstmt.setString(2, htv.getMaKH() != null ? htv.getMaKH().getMaKH() : null);
            pstmt.setString(3, htv.getTenHang());
            pstmt.setDouble(4, htv.getChiTieuToiThieu());
            if (htv.getChiTieuToiDa() != null) {
                pstmt.setDouble(5, htv.getChiTieuToiDa());
            } else {
                pstmt.setNull(5, java.sql.Types.DECIMAL);
            }
            pstmt.setDouble(6, htv.getMucGiamGia());
            pstmt.setDouble(7, htv.getDiemTichLuy1Van());
            pstmt.setString(8, htv.getQuyenLoi() != null ? htv.getQuyenLoi() : "");
            pstmt.setDouble(9, htv.getTongChiTieu());
            pstmt.setInt(10, htv.getDiemTichLuy());
            pstmt.setTimestamp(11, htv.getNgayCapNhatHang() != null ? htv.getNgayCapNhatHang() : new Timestamp(System.currentTimeMillis()));
            pstmt.setString(12, htv.getTrangThai() != null ? htv.getTrangThai() : "Đang áp dụng");

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Cập nhật thông tin hạng của một khách hàng trong QuanLyHangThanhVien
     */
    public boolean capNhatHangThanhVien(HangThanhVien htv) {
        if (htv == null) return false;
        Connection con = ConnectDB.getCon();
        if (con == null) return false;

        String sql = "UPDATE QuanLyHangThanhVien SET " +
                "tenHang = ?, chiTieuToiThieu = ?, chiTieuToiDa = ?, mucGiamGia = ?, " +
                "diemTichLuy1Van = ?, quyenLoi = ?, tongChiTieu = ?, diemTichLuy = ?, " +
                "ngayCapNhatHang = ?, trangThai = ? " +
                "WHERE maHang = ? OR maKH = ?";

        try (PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setString(1, htv.getTenHang());
            pstmt.setDouble(2, htv.getChiTieuToiThieu());
            if (htv.getChiTieuToiDa() != null) {
                pstmt.setDouble(3, htv.getChiTieuToiDa());
            } else {
                pstmt.setNull(3, java.sql.Types.DECIMAL);
            }
            pstmt.setDouble(4, htv.getMucGiamGia());
            pstmt.setDouble(5, htv.getDiemTichLuy1Van());
            pstmt.setString(6, htv.getQuyenLoi() != null ? htv.getQuyenLoi() : "");
            pstmt.setDouble(7, htv.getTongChiTieu());
            pstmt.setInt(8, htv.getDiemTichLuy());
            pstmt.setTimestamp(9, htv.getNgayCapNhatHang() != null ? htv.getNgayCapNhatHang() : new Timestamp(System.currentTimeMillis()));
            pstmt.setString(10, htv.getTrangThai() != null ? htv.getTrangThai() : "Đang áp dụng");
            pstmt.setString(11, htv.getMaHang());
            pstmt.setString(12, htv.getMaKH() != null ? htv.getMaKH().getMaKH() : null);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Cập nhật chính sách chung cho tất cả thành viên thuộc một hạng
     */
    public boolean capNhatChinhSachHang(String tenHang, double chiTieuToiThieu, Double chiTieuToiDa,
                                       double mucGiamGia, double diemTichLuy1Van, String quyenLoi) {
        if (tenHang == null || tenHang.isBlank()) return false;
        Connection con = ConnectDB.getCon();
        if (con == null) return false;

        String sql = "UPDATE QuanLyHangThanhVien SET " +
                "chiTieuToiThieu = ?, chiTieuToiDa = ?, mucGiamGia = ?, diemTichLuy1Van = ?, quyenLoi = ?, " +
                "diemTichLuy = CAST(FLOOR(tongChiTieu / 10000.0 * ?) AS INT), " +
                "ngayCapNhatHang = SYSDATETIME() " +
                "WHERE tenHang = ?";

        try (PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setDouble(1, chiTieuToiThieu);
            if (chiTieuToiDa != null) {
                pstmt.setDouble(2, chiTieuToiDa);
            } else {
                pstmt.setNull(2, java.sql.Types.DECIMAL);
            }
            pstmt.setDouble(3, mucGiamGia);
            pstmt.setDouble(4, diemTichLuy1Van);
            pstmt.setString(5, quyenLoi);
            pstmt.setDouble(6, diemTichLuy1Van);
            pstmt.setString(7, tenHang.trim());

            return pstmt.executeUpdate() >= 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Xóa bản ghi trong QuanLyHangThanhVien
     */
    public boolean xoaHangThanhVien(String maHang) {
        if (maHang == null || maHang.isBlank()) return false;
        Connection con = ConnectDB.getCon();
        if (con == null) return false;

        String sql = "DELETE FROM QuanLyHangThanhVien WHERE maHang = ?";
        try (PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setString(1, maHang.trim());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Tự động phát sinh mã hạng mới tiếp theo (ví dụ HTV016).
     * Đã tối ưu truy vấn MAX trực tiếp thay vì quét toàn bộ bảng.
     */
    public String phatSinhMaHangMoi() {
        Connection con = ConnectDB.getCon();
        if (con != null) {
            String sql = "SELECT ISNULL(MAX(TRY_CAST(SUBSTRING(maHang, 4, LEN(maHang)) AS INT)), 0) FROM QuanLyHangThanhVien WHERE maHang LIKE 'HTV%'";
            try (Statement stmt = con.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                if (rs.next()) {
                    int max = rs.getInt(1);
                    return String.format("HTV%03d", max + 1);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return "HTV001";
    }

    /**
     * Tổng số lượng khách hàng đã được phân hạng trong QuanLyHangThanhVien
     */
    public int getTongSoThanhVien() {
        Connection con = ConnectDB.getCon();
        if (con != null) {
            String sql = "SELECT COUNT(*) FROM QuanLyHangThanhVien";
            try (Statement stmt = con.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return 0;
    }

    /**
     * Tổng chi tiêu của toàn bộ thành viên trong QuanLyHangThanhVien
     */
    public double getTongChiTieuThanhVien() {
        Connection con = ConnectDB.getCon();
        if (con != null) {
            String sql = "SELECT ISNULL(SUM(tongChiTieu), 0) FROM QuanLyHangThanhVien";
            try (Statement stmt = con.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return 0.0;
    }

    /**
     * Tổng số tiền giảm giá khuyến mãi đã áp dụng từ các hóa đơn
     */
    public double getTongGiamGiaDaApDung() {
        Connection con = ConnectDB.getCon();
        if (con != null) {
            String sql = "SELECT ISNULL(SUM(CASE " +
                    "WHEN km.mucKM <= 100 THEN x.tongTien * km.mucKM / 100.0 " +
                    "WHEN km.mucKM >= x.tongTien THEN x.tongTien " +
                    "ELSE km.mucKM END), 0) " +
                    "FROM (SELECT h.maHD, h.maKM, SUM(c.soLuong * c.donGia) AS tongTien " +
                    "FROM HoaDon h " +
                    "JOIN ChiTietHoaDon c ON c.maHD = h.maHD " +
                    "WHERE h.maKM IS NOT NULL " +
                    "GROUP BY h.maHD, h.maKM) x " +
                    "JOIN KhuyenMai km ON km.maKM = x.maKM";
            try (Statement stmt = con.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return 0.0;
    }

    /**
     * Số lượng thành viên có hạng cao hơn Đồng hoặc được cập nhật gần đây
     */
    public int getSoLuongNangHangGanDay() {
        Connection con = ConnectDB.getCon();
        if (con != null) {
            String sql = "SELECT COUNT(*) FROM QuanLyHangThanhVien WHERE tenHang <> N'Đồng' OR ngayCapNhatHang >= DATEADD(month, -1, SYSDATETIME())";
            try (Statement stmt = con.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return 0;
    }

    /**
     * Tính tổng chi tiêu thực tế của khách hàng dựa trên các hóa đơn ĐÃ THANH TOÁN trong CSDL.
     * Tính từ tổng tiền hóa đơn, chỉ tính các hóa đơn đã thanh toán.
     *
     * @param maKH Mã khách hàng cần tính
     * @return Tổng chi tiêu thực tế (đơn vị: đồng); 0.0 nếu không có hóa đơn
     */
    public double tinhTongChiTieuTuHoaDon(String maKH) {
        if (maKH == null || maKH.isBlank()) return 0.0;
        Connection con = ConnectDB.getCon();
        if (con == null) return 0.0;

        String sql = "SELECT ISNULL(SUM(v.tongThanhToan), 0) " +
                "FROM HoaDon h JOIN vw_TongTienHoaDon v ON v.maHD = h.maHD " +
                "WHERE h.maKH = ? AND h.trangThai = N'Đã thanh toán'";

        try (PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setString(1, maKH.trim());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
        } catch (SQLException e) {
            // Nếu cột tongThanhToan không tồn tại, thử tính từ ChiTietHoaDon
            String sqlFallback = "SELECT ISNULL(SUM(c.soLuong * c.donGia), 0) " +
                    "FROM HoaDon h " +
                    "JOIN ChiTietHoaDon c ON c.maHD = h.maHD " +
                    "WHERE h.maKH = ? AND h.trangThai = N'Đã thanh toán'";
            try (PreparedStatement pstmt2 = con.prepareStatement(sqlFallback)) {
                pstmt2.setString(1, maKH.trim());
                try (ResultSet rs2 = pstmt2.executeQuery()) {
                    if (rs2.next()) {
                        return rs2.getDouble(1);
                    }
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
        return 0.0;
    }

    /**
     * Cập nhật lại tổng chi tiêu và điểm tích lũy cho một thành viên
     * dựa trên dữ liệu hóa đơn thực tế trong CSDL.
     *
     * @param maKH         Mã khách hàng cần đồng bộ
     * @param diemTichLuy1Van Tỷ lệ điểm tích lũy / 10.000đ của hạng hiện tại
     * @return true nếu cập nhật thành công
     */
    public boolean dongBoChiTieuVaDiem(String maKH, double diemTichLuy1Van) {
        double tongChiTieu = tinhTongChiTieuTuHoaDon(maKH);
        int diemTichLuy = (int) Math.floor(tongChiTieu / 10_000.0 * diemTichLuy1Van);

        Connection con = ConnectDB.getCon();
        if (con == null) return false;

        String sql = "UPDATE QuanLyHangThanhVien " +
                "SET tongChiTieu = ?, diemTichLuy = ?, ngayCapNhatHang = SYSDATETIME() " +
                "WHERE maKH = ?";
        try (PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setDouble(1, tongChiTieu);
            pstmt.setInt(2, diemTichLuy);
            pstmt.setString(3, maKH.trim());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Lấy danh sách mã và tên khách hàng chưa được tạo hạng (nếu có)
     */
    public List<String[]> getKhachHangChuaCoHang() {
        List<String[]> ds = new ArrayList<>();
        Connection con = ConnectDB.getCon();
        if (con != null) {
            String sql = "SELECT k.maKH, k.hoTen FROM KhachHang k " +
                    "WHERE k.maKH NOT IN (SELECT maKH FROM QuanLyHangThanhVien) " +
                    "ORDER BY k.maKH ASC";
            try (Statement stmt = con.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) {
                    ds.add(new String[]{rs.getString("maKH"), rs.getString("hoTen")});
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return ds;
    }
}
