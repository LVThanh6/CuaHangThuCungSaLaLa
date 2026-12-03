package Service;

import dao.DichVu_DAO;
import dao.LichLamViec_DAO;
import dao.LichHen_DAO;
import dao.NhanVien_DAO;
import dao.BacSi_DAO;
import entity.DichVu_entity;
import entity.LichHen_entity;
import entity.NhanVien_entity;
import entity.BacSi_entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.text.Normalizer;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class XemLichService {
    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm");
    private final LichHen_DAO lichHenDao;
    private final NhanVien_DAO nhanVienDao;
    private final DichVu_DAO dichVuDao;
    private final BacSi_DAO bacSiDao;
    private final LichLamViec_DAO lichLamViecDao;

    public XemLichService() {
        this(new LichHen_DAO(), new NhanVien_DAO(), new DichVu_DAO(),
                new BacSi_DAO(), new LichLamViec_DAO());
    }

    XemLichService(LichHen_DAO lichHenDao, NhanVien_DAO nhanVienDao, DichVu_DAO dichVuDao) {
        this(lichHenDao, nhanVienDao, dichVuDao, new BacSi_DAO(), new LichLamViec_DAO());
    }
    XemLichService(LichHen_DAO lichHenDao, NhanVien_DAO nhanVienDao, DichVu_DAO dichVuDao,
            BacSi_DAO bacSiDao) {
        this(lichHenDao, nhanVienDao, dichVuDao, bacSiDao, new LichLamViec_DAO());
    }
    XemLichService(LichHen_DAO lichHenDao, NhanVien_DAO nhanVienDao, DichVu_DAO dichVuDao,
            BacSi_DAO bacSiDao, LichLamViec_DAO lichLamViecDao) {
        this.lichHenDao = lichHenDao;
        this.nhanVienDao = nhanVienDao;
        this.dichVuDao = dichVuDao;
        this.bacSiDao = bacSiDao;
        this.lichLamViecDao = lichLamViecDao;
    }

    //taiDuLieu() / taiNhanVien() / taiDichVu()
    //Lấy dữ liệu Lịch hẹn, nhân viên, dịch vụ để đổ ra bảng và combobox lọc.
    public DuLieuManHinh taiDuLieu() throws SQLException {
        return new DuLieuManHinh(lichHenDao.getAllLichHen(), nhanVienDao.getAll(), bacSiDao.getAll());
    }

    public List<NhanVien_entity> taiNhanVien() throws SQLException {
        return nhanVienDao.getAll();
    }

    public List<BacSi_entity> taiBacSi() throws SQLException {
        return bacSiDao.getAll();
    }

    public List<NhanVien_entity> taiNhanVienCoCa(LocalDate ngay) throws SQLException {
        java.util.Set<String> maCoCa = lichLamViecDao.getMaNhanVienCoCa(ngay);
        List<NhanVien_entity> ketQua = new ArrayList<>();
        for (NhanVien_entity nhanVien : nhanVienDao.getAll()) {
            if (maCoCa.contains(nhanVien.getMaNhanVien())) ketQua.add(nhanVien);
        }
        return ketQua;
    }

    public List<BacSi_entity> taiBacSiCoCa(LocalDate ngay) throws SQLException {
        java.util.Set<String> maCoCa = lichLamViecDao.getMaBacSiCoCa(ngay);
        List<BacSi_entity> ketQua = new ArrayList<>();
        for (BacSi_entity bacSi : bacSiDao.getAll()) {
            if (maCoCa.contains(bacSi.getMaBacSi())) ketQua.add(bacSi);
        }
        return ketQua;
    }

    public List<DichVu_entity> taiDichVu() {
        return dichVuDao.getAllDichVu();
    }
    
    //Tìm kiếm lịch theo mã
    public LichHen_entity timTheoMa(String maLichHen) {
        return lichHenDao.getLichHenTheoMa(maLichHen);
    }

    //Lọc danh sách lịch hẹn theo nhân viên, trạng thái và khoảng ngày.
    public List<LichHen_entity> loc(List<LichHen_entity> danhSach, String nhanVienChon,
            String trangThaiChon, LocalDate tuNgay, LocalDate denNgay) {
        return loc(danhSach, nhanVienChon, trangThaiChon, tuNgay, denNgay, "");
    }

    public List<LichHen_entity> loc(List<LichHen_entity> danhSach, String nhanVienChon,
            String trangThaiChon, LocalDate tuNgay, LocalDate denNgay, String tuKhoa) {
        List<LichHen_entity> ketQua = new ArrayList<>();
        String tuKhoaChuanHoa = chuanHoa(tuKhoa);
        for (LichHen_entity lich : danhSach) {
            if (lich == null) continue;
            String maNhanVien = lich.getNhanVien() == null ? "" : lich.getNhanVien().getMaNhanVien();
            String maBacSi = lich.getBacSi() == null ? "" : lich.getBacSi().getMaBacSi();
            String trangThai = lich.getTrangThai() == null ? "" : lich.getTrangThai();
            LocalDate ngay = lich.getNgayGio() == null ? null : lich.getNgayGio().toLocalDate();
            boolean locNhanVien = nhanVienChon == null
                    || nhanVienChon.startsWith("Nhân viên:")
                    || nhanVienChon.endsWith("(" + maNhanVien + ")")
                    || nhanVienChon.endsWith("(" + maBacSi + ")");
            boolean locTrangThai = trangThaiChon == null || trangThaiChon.startsWith("Trạng thái:")
                    || trangThaiChon.equals(trangThai);
            boolean locNgay = (tuNgay == null || (ngay != null && !ngay.isBefore(tuNgay)))
                    && (denNgay == null || (ngay != null && !ngay.isAfter(denNgay)));
            boolean locTuKhoa = khopTuKhoa(lich, tuKhoaChuanHoa);
            if (locNhanVien && locTrangThai && locNgay && locTuKhoa) ketQua.add(lich);
        }
        return ketQua;
    }

    private boolean khopTuKhoa(LichHen_entity lich, String tuKhoa) {
        if (tuKhoa.isEmpty()) return true;
        String nhanVien = lich.getNhanVien() == null ? "" : giaTri(lich.getNhanVien().getHoTen());
        String bacSi = lich.getBacSi() == null ? "" : giaTri(lich.getBacSi().getHoTen());
        String khachHang = lich.getKhachHang() == null ? "" : giaTri(lich.getKhachHang().getHoTen());
        String soDienThoai = lich.getKhachHang() == null ? "" : giaTri(lich.getKhachHang().getSdt());
        String thuCung = lich.getThuCung() == null ? "" : giaTri(lich.getThuCung().getTenTC());
        String thongTin = chuanHoa(String.join(" ", nhanVien, bacSi, khachHang, soDienThoai, thuCung));
        for (String tu : tuKhoa.split("\\s+")) {
            if (!thongTin.contains(tu)) return false;
        }
        return true;
    }

    private String giaTri(String giaTri) {
        return giaTri == null ? "" : giaTri;
    }

    private String chuanHoa(String giaTri) {
        return Normalizer.normalize(giaTri == null ? "" : giaTri, Normalizer.Form.NFD)
                .replace('đ', 'd')
                .replace('Đ', 'D')
                .replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT)
                .trim();
    }

    //Thống kê số lượng lịch hẹn trong ngày hôm nay, phân loại theo trạng thái (Tổng, Chờ khám, Đang khám, Đã khám, Đã hủy)
    public ThongKe thongKeHomNay(List<LichHen_entity> danhSach, LocalDate homNay) {
        int tong = 0;
        int choKham = 0;
        int dangKham = 0;
        int daKham = 0;
        int daHuy = 0;
        for (LichHen_entity lich : danhSach) {
            if (lich.getNgayGio() == null || !lich.getNgayGio().toLocalDate().equals(homNay)) continue;
            tong++;
            if ("Chờ khám".equalsIgnoreCase(lich.getTrangThai())) choKham++;
            else if ("Đang khám".equalsIgnoreCase(lich.getTrangThai())) dangKham++;
            else if ("Đã khám".equalsIgnoreCase(lich.getTrangThai())) daKham++;
            else if ("Đã hủy".equalsIgnoreCase(lich.getTrangThai())) daHuy++;
        }
        return new ThongKe(tong, choKham, dangKham, daKham, daHuy);
    }

    //Xuất danh sách lịch hẹn ra file CSV, bao gồm tiêu đề và dữ liệu, xử lý mã hóa UTF-8 và dấu phẩy trong dữ liệu.
    public void xuatDanhSach(File file, List<LichHen_entity> danhSach) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
            writer.write('\ufeff');
            ghiDong(writer, "Thời gian", "Tên thú cưng", "Chủ nuôi",
                    "Nhân viên phụ trách", "Nội dung khám", "Trạng thái");
            for (LichHen_entity lich : danhSach) {
                ghiDong(writer,
                        lich.getNgayGio() == null ? "" : DATE_TIME_FORMAT.format(lich.getNgayGio()),
                        lich.getThuCung() == null ? "" : lich.getThuCung().getTenTC(),
                        lich.getKhachHang() == null ? "" : lich.getKhachHang().getHoTen(),
                        lich.getNhanVien() == null ? "" : lich.getNhanVien().getHoTen(),
                        String.valueOf(lich.getLyDo()),
                        lich.getTrangThai() == null ? "" : lich.getTrangThai());
            }
        }
    }

    //Ghi một dòng vào file CSV, tự động thêm dấu ngoặc kép và xử lý dấu phẩy trong dữ liệu.
    private void ghiDong(BufferedWriter writer, String... values) throws IOException {
        for (int i = 0; i < values.length; i++) {
            if (i > 0) writer.write(',');
            writer.write("\"" + values[i].replace("\"", "\"\"") + "\"");
        }
        writer.newLine();
    }

    public LocalDate ngayTuyChon(String ngayText) {
        LocalDate ngay = parseNgay(ngayText);
        if (ngay == null) {
            throw new IllegalArgumentException("Vui lòng chọn ngày khám.");
        }
        return ngay;
    }

    private LocalDate parseNgay(String text) {
        if (text == null || text.trim().isEmpty()) return null;
        try {
            return LocalDate.parse(text.trim(), DateTimeFormatter.ofPattern("dd/MM/uuuu"));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Ngày phải đúng định dạng dd/MM/yyyy.", e);
        }
    }

    //Cập nhật thông tin lịch hẹn, không thay đổi trạng thái tiến trình khám.
    public boolean capNhat(LichHen_entity lich, ThongTinCapNhat thongTin) {
        LocalDateTime ngayGio;
        try {
            ngayGio = LocalDateTime.parse(thongTin.ngayGio.trim(), DATE_TIME_FORMAT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Thời gian không hợp lệ (dd/MM/yyyy HH:mm).", e);
        }
        String lyDo = thongTin.lyDo.trim();
        String loaiHen = thongTin.loaiHen.trim();
        if ("Khám bệnh".equalsIgnoreCase(loaiHen)) loaiHen = "Khám";
        if (!"Khám".equalsIgnoreCase(loaiHen) && !"Dịch vụ".equalsIgnoreCase(loaiHen)) {
            throw new IllegalArgumentException("Loại hẹn chỉ được là Dịch vụ hoặc Khám.");
        }
        boolean laKham = "Khám".equalsIgnoreCase(loaiHen);
        boolean hopLeNguoiPhuTrach = laKham
                ? thongTin.bacSi != null
                : thongTin.nhanVien != null;
        if (ngayGio.isBefore(LocalDateTime.now()) || !hopLeNguoiPhuTrach
                || lyDo.isEmpty() || loaiHen.isEmpty()) {
            throw new IllegalArgumentException(
                    "Thời gian phải ở tương lai; nhân viên, nội dung và loại hẹn là bắt buộc.");
        }
        if (thongTin.dichVu != null) {
            String loaiDichVu = thongTin.dichVu.getLoaiDV();
            if (loaiDichVu != null
                    && ((laKham && !"Khám".equalsIgnoreCase(loaiDichVu))
                        || (!laKham && !"Dịch vụ".equalsIgnoreCase(loaiDichVu)))) {
                throw new IllegalArgumentException("Loại hẹn không phù hợp với loại dịch vụ đã chọn.");
            }
        }
        lich.setNgayGio(ngayGio);
        lich.setNhanVien(laKham ? null : thongTin.nhanVien);
        lich.setBacSi(laKham ? thongTin.bacSi : null);
        lich.setLyDo(lyDo);
        lich.setLoaiHen(loaiHen);
        lich.setDichVu(thongTin.dichVu);
        lich.setGhiChu(thongTin.ghiChu.trim());
        return lichHenDao.updateLichHen(lich);
    }

    public KetQuaCapNhatTrangThai capNhatTrangThai(String maLichHen, String trangThaiHienTai) {
        LichHen_entity lich = lichHenDao.getLichHenTheoMa(maLichHen);
        if (lich == null)
            return KetQuaCapNhatTrangThai.KHONG_TIM_THAY;
        if (trangThaiHienTai == null || !trangThaiHienTai.equalsIgnoreCase(lich.getTrangThai()))
            return KetQuaCapNhatTrangThai.TRANG_THAI_DA_THAY_DOI;

        String trangThaiMoi = trangThaiTiepTheo(trangThaiHienTai);
        if (trangThaiMoi == null)
            return KetQuaCapNhatTrangThai.KHONG_THE_CHUYEN;
        if (!lichHenDao.capNhatTrangThai(maLichHen, trangThaiHienTai, trangThaiMoi))
            return KetQuaCapNhatTrangThai.THAT_BAI;
        return KetQuaCapNhatTrangThai.THANH_CONG;
    }

    public static String trangThaiTiepTheo(String trangThai) {
        if ("Chờ khám".equalsIgnoreCase(trangThai))
            return "Đang khám";
        if ("Đang khám".equalsIgnoreCase(trangThai))
            return "Đã khám";
        return null;
    }

    //Hủy lịch hẹn theo mã, kiểm tra điều kiện: lịch phải tồn tại và chưa bị hủy trước đó. Cập nhật trạng thái thành "Đã hủy" nếu hợp lệ.
    public KetQuaHuyLich huy(String maLichHen) {
        LichHen_entity lich = lichHenDao.getLichHenTheoMa(maLichHen);
        if (lich == null) return KetQuaHuyLich.KHONG_TIM_THAY;
        if ("Đã hủy".equalsIgnoreCase(lich.getTrangThai())) return KetQuaHuyLich.DA_HUY;
        return lichHenDao.capNhatTrangThai(maLichHen, lich.getTrangThai(), "Đã hủy")
                ? KetQuaHuyLich.THANH_CONG : KetQuaHuyLich.THAT_BAI;
    }

    public enum KetQuaHuyLich {
        KHONG_TIM_THAY, DA_HUY, THANH_CONG, THAT_BAI
    }

    public enum KetQuaCapNhatTrangThai {
        KHONG_TIM_THAY, TRANG_THAI_DA_THAY_DOI, KHONG_THE_CHUYEN, THANH_CONG, THAT_BAI
    }

    public static final class DuLieuManHinh {
        public final List<LichHen_entity> lichHen;
        public final List<NhanVien_entity> nhanVien;
        public final List<BacSi_entity> bacSi;
        public DuLieuManHinh(List<LichHen_entity> lichHen, List<NhanVien_entity> nhanVien,
                List<BacSi_entity> bacSi) {
            this.lichHen = lichHen;
            this.nhanVien = nhanVien;
            this.bacSi = bacSi;
        }
    }

    public static final class ThongTinCapNhat {
        public final String ngayGio;
        public final NhanVien_entity nhanVien;
        public final BacSi_entity bacSi;
        public final String lyDo;
        public final String loaiHen;
        public final DichVu_entity dichVu;
        public final String ghiChu;
        public ThongTinCapNhat(String ngayGio, NhanVien_entity nhanVien, String lyDo, String loaiHen,
                DichVu_entity dichVu, String ghiChu) {
            this(ngayGio, nhanVien, null, lyDo, loaiHen, dichVu, ghiChu);
        }
        public ThongTinCapNhat(String ngayGio, NhanVien_entity nhanVien, BacSi_entity bacSi,
                String lyDo, String loaiHen, DichVu_entity dichVu, String ghiChu) {
            this.ngayGio = ngayGio;
            this.nhanVien = nhanVien;
            this.bacSi = bacSi;
            this.lyDo = lyDo;
            this.loaiHen = loaiHen;
            this.dichVu = dichVu;
            this.ghiChu = ghiChu;
        }
    }

    public static final class ThongKe {
        public final int tong;
        public final int choKham;
        public final int dangKham;
        public final int daKham;
        public final int daHuy;
        public ThongKe(int tong, int choKham, int dangKham, int daKham, int daHuy) {
            this.tong = tong;
            this.choKham = choKham;
            this.dangKham = dangKham;
            this.daKham = daKham;
            this.daHuy = daHuy;
        }
    }

}
