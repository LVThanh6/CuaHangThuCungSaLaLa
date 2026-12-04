package GUI;

import GUI.RangBuocGiaoDien;
import GUI.TableMau;
import GUI.GiaoDienChinhGUI;
import GUI.HoSoThuCungGUI.NutBoTron;
import GUI.HoSoThuCungGUI.OTimKiemGoiY;
import GUI.HoSoThuCungGUI.PanelBoTron;
import Service.LichSuKhamService;
import entity.BacSi_entity;
import entity.HoSoSucKhoe_entity;
import entity.ThuCung_entity;
import java.awt.*;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.text.Normalizer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Class LichSuKhamGUI: Giao diện "Lịch sử khám" (Tab Thú cưng ➔ Lịch sử khám).
 * Quản lý hồ sơ sức khỏe và lịch sử khám thông qua service.
 * Các trường hiển thị dựa theo bảng HoSoSucKhoe (kết hợp ThuCung, KhachHang, BacSyThuY).
 * Dùng lại các thành phần PanelBoTron, NutBoTron, OTimKiemGoiY của HoSoThuCungGUI.
 */
public class LichSuKhamGUI extends JPanel {

    // =========================================================================
    // KHAI BÁO TOÀN BỘ BIẾN
    // =========================================================================

    // --- Hằng số kích thước ---
    private static final int KHOANG_CACH_LE = 20;
    private static final int KHOANG_CACH_THE = 16;
    private static final int BAN_KINH_THE = 12;
    private static final int CHIEU_CAO_THE_THONG_KE = 80;
    private static final int CHIEU_CAO_O_NHAP = 38;
    private static final DateTimeFormatter DINH_DANG_NGAY_GIO = DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm");
    private static final DateTimeFormatter DINH_DANG_NGAY = DateTimeFormatter.ofPattern("dd/MM/uuuu");

    private final String[] tieuDeCot = { "Mã hồ sơ", "Thú cưng", "Chủ nuôi", "Ngày khám", "Triệu chứng",
            "Chẩn đoán", "Cân nặng (kg)", "Bác sĩ phụ trách" };
    private final String[] dsBacSiLoc = { "Bác sĩ: Tất cả" };
    private final String[] dsThoiGianLoc = { "Thời gian: Tất cả", "Hôm nay", "7 ngày qua", "Tháng này" };
    private final LichSuKhamService service = new LichSuKhamService();
    private List<HoSoSucKhoe_entity> danhSachHoSo = new ArrayList<>();
    private List<HoSoSucKhoe_entity> danhSachDangHienThi = new ArrayList<>();
    private LocalDate tuNgay;
    private LocalDate denNgay;

    // --- Phần tiêu đề trang ---
    private JPanel panelTieuDe;
    private JLabel nhanDuongDan;
    private JLabel nhanTieuDe;
    private NutBoTron nutThemLuotKham;

    // --- Phần thẻ thống kê ---
    private JPanel panelThongKe;
    private JLabel nhanSoTongLuotKham;
    private JLabel nhanSoKhamHomNay;
    private JLabel nhanSoKhamThangNay;
    private JLabel nhanSoBacSi;

    // --- Phần thẻ chứa bảng ---
    private PanelBoTron panelTheBang;
    private JPanel panelCongCu;
    private OTimKiemGoiY txtTimKiem;
    private JComboBox<String> cboBacSi;
    private JComboBox<String> cboThoiGian;
    private JButton nutChonKhoangNgay;
    private JButton nutXemChiTiet;
    private JButton nutChinhSua;
    private JButton nutXoa;
    private NutBoTron nutXuatDanhSach;
    private TableMau bangLichSuKham;
    private JScrollPane thanhCuonBang;

    // --- Danh sách đang hiển thị ---

    // =========================================================================
    // CONSTRUCTOR
    // =========================================================================
    public LichSuKhamGUI() {
        khoiTaoGiaoDien();
        caiDatSuKien();
        loadDataToTable();
    }

    //Hàm gốc tổng hợp và sắp xếp bố cục chính
    private void khoiTaoGiaoDien() {
        setLayout(new BorderLayout());
        setBackground(RangBuocGiaoDien.MAU_NEN_TRANG);
        setBorder(new EmptyBorder(KHOANG_CACH_LE, KHOANG_CACH_LE, KHOANG_CACH_LE, KHOANG_CACH_LE));
        setMinimumSize(RangBuocGiaoDien.KICH_THUOC_TAB_TOI_THIEU);

        khoiTaoTieuDe();
        khoiTaoThongKe();
        khoiTaoTheBang();

        add(panelTieuDe, BorderLayout.NORTH);

        JPanel panelThan = new JPanel(new BorderLayout(0, KHOANG_CACH_THE));
        panelThan.setOpaque(false);
        panelThan.add(panelThongKe, BorderLayout.NORTH);
        panelThan.add(panelTheBang, BorderLayout.CENTER);
        add(panelThan, BorderLayout.CENTER);
    }

    //Tạo đường dẫn trang, tiêu đề "Lịch sử khám" và nút "+ Thêm lượt khám".
    private void khoiTaoTieuDe() {
        panelTieuDe = new JPanel(new BorderLayout());
        panelTieuDe.setOpaque(false);
        panelTieuDe.setBorder(new EmptyBorder(0, 0, KHOANG_CACH_THE, 0));

        nhanDuongDan = new JLabel("Thú cưng / Lịch sử khám");
        nhanDuongDan.setFont(RangBuocGiaoDien.fontThuong(12));
        nhanDuongDan.setForeground(RangBuocGiaoDien.MAU_CHU_PHU);

        nhanTieuDe = new JLabel("Lịch sử khám");
        nhanTieuDe.setFont(RangBuocGiaoDien.fontDam(26));
        nhanTieuDe.setForeground(RangBuocGiaoDien.MAU_CHU_CHINH);

        JPanel panelChu = new JPanel();
        panelChu.setOpaque(false);
        panelChu.setLayout(new BoxLayout(panelChu, BoxLayout.Y_AXIS));
        panelChu.add(nhanDuongDan);
        panelChu.add(Box.createVerticalStrut(4));
        panelChu.add(nhanTieuDe);

        nutThemLuotKham = new NutBoTron("+  Thêm lượt khám", RangBuocGiaoDien.MAU_CHU_DAO,
                RangBuocGiaoDien.MAU_CHU_DAO_RE_CHUOT, null, Color.WHITE, 8);
        nutThemLuotKham.setPreferredSize(new Dimension(160, 40));

        JPanel panelNut = new JPanel(new GridBagLayout());
        panelNut.setOpaque(false);
        panelNut.add(nutThemLuotKham);

        panelTieuDe.add(panelChu, BorderLayout.WEST);
        panelTieuDe.add(panelNut, BorderLayout.EAST);
    }

    //khoiTaoThongKe() & taoTheThongKe(): Dựng 4 thẻ hiển thị chỉ số (Tổng lượt khám, Khám hôm nay, Khám tháng này, Bác sĩ thú y).
    private void khoiTaoThongKe() {
        panelThongKe = new JPanel(new GridLayout(1, 4, KHOANG_CACH_THE, 0));
        panelThongKe.setOpaque(false);
        panelThongKe.setPreferredSize(new Dimension(0, CHIEU_CAO_THE_THONG_KE));

        nhanSoTongLuotKham = new JLabel("256");
        nhanSoKhamHomNay = new JLabel("6");
        nhanSoKhamThangNay = new JLabel("48");
        nhanSoBacSi = new JLabel("15");

        panelThongKe.add(taoTheThongKe("TK", "Tổng lượt khám", nhanSoTongLuotKham, "Hồ sơ sức khỏe"));
        panelThongKe.add(taoTheThongKe("HN", "Khám hôm nay", nhanSoKhamHomNay, "Lượt trong ngày"));
        panelThongKe.add(taoTheThongKe("TN", "Khám tháng này", nhanSoKhamThangNay, "Lượt trong tháng"));
        panelThongKe.add(taoTheThongKe("BS", "Bác sĩ thú y", nhanSoBacSi, "Đang tham gia khám"));
    }

    private PanelBoTron taoTheThongKe(String bieuTuong, String tieuDe, JLabel nhanSo, String moTa) {
        PanelBoTron the = new PanelBoTron(new BorderLayout(14, 0), BAN_KINH_THE,
                RangBuocGiaoDien.MAU_NEN_THE, RangBuocGiaoDien.MAU_DUONG_VIEN);
        the.setBorder(new EmptyBorder(0, 18, 0, 12));

        PanelBoTron khungBieuTuong = new PanelBoTron(new GridBagLayout(), 10,
                RangBuocGiaoDien.MAU_CHU_DAO_NHAT, RangBuocGiaoDien.MAU_CHU_DAO_NHAT);
        khungBieuTuong.setPreferredSize(new Dimension(40, 40));
        JLabel nhanBieuTuong = new JLabel(bieuTuong);
        nhanBieuTuong.setFont(RangBuocGiaoDien.fontDam(13));
        nhanBieuTuong.setForeground(RangBuocGiaoDien.MAU_CHU_DAO);
        khungBieuTuong.add(nhanBieuTuong);

        JPanel boBieuTuong = new JPanel(new GridBagLayout());
        boBieuTuong.setOpaque(false);
        boBieuTuong.add(khungBieuTuong);

        JLabel nhanTieuDeThe = new JLabel(tieuDe);
        nhanTieuDeThe.setFont(RangBuocGiaoDien.fontThuong(12));
        nhanTieuDeThe.setForeground(RangBuocGiaoDien.MAU_CHU_PHU);

        nhanSo.setFont(RangBuocGiaoDien.fontDam(26));
        nhanSo.setForeground(RangBuocGiaoDien.MAU_CHU_CHINH);

        JLabel nhanMoTaThe = new JLabel(moTa);
        nhanMoTaThe.setFont(RangBuocGiaoDien.fontThuong(12));
        nhanMoTaThe.setForeground(RangBuocGiaoDien.MAU_CHU_PHU);

        JPanel dongSo = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        dongSo.setOpaque(false);
        dongSo.add(nhanSo);
        dongSo.add(nhanMoTaThe);

        JPanel panelChu = new JPanel();
        panelChu.setOpaque(false);
        panelChu.setLayout(new BoxLayout(panelChu, BoxLayout.Y_AXIS));
        nhanTieuDeThe.setAlignmentX(Component.LEFT_ALIGNMENT);
        dongSo.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelChu.add(Box.createVerticalGlue());
        panelChu.add(nhanTieuDeThe);
        panelChu.add(dongSo);
        panelChu.add(Box.createVerticalGlue());

        the.add(boBieuTuong, BorderLayout.WEST);
        the.add(panelChu, BorderLayout.CENTER);
        return the;
    }

    //Tạo khung bo tròn bọc thanh công cụ và bảng dữ liệu.
    private void khoiTaoTheBang() {
        panelTheBang = new PanelBoTron(new BorderLayout(), BAN_KINH_THE,
                RangBuocGiaoDien.MAU_NEN_THE, RangBuocGiaoDien.MAU_DUONG_VIEN);
        panelTheBang.setBorder(new EmptyBorder(1, 1, 1, 1));

        khoiTaoThanhCongCu();
        khoiTaoBang();
        panelTheBang.add(panelCongCu, BorderLayout.NORTH);
        panelTheBang.add(thanhCuonBang, BorderLayout.CENTER);
    }

    //Tạo ô tìm kiếm, combobox lọc bác sĩ/thời gian, nút "Khoảng ngày", và nhóm nút thao tác (Xem chi tiết, Chỉnh sửa, Xóa, Xuất danh sách).
    private void khoiTaoThanhCongCu() {
        panelCongCu = new JPanel();
        panelCongCu.setOpaque(false);
        panelCongCu.setLayout(new BoxLayout(panelCongCu, BoxLayout.X_AXIS));
        panelCongCu.setBorder(new EmptyBorder(16, 20, 16, 20));

        txtTimKiem = new OTimKiemGoiY("Tìm theo mã hồ sơ, thú cưng, chẩn đoán...");
        txtTimKiem.setPreferredSize(new Dimension(340, CHIEU_CAO_O_NHAP));
        txtTimKiem.setMaximumSize(new Dimension(340, CHIEU_CAO_O_NHAP));

        cboBacSi = taoOChon(dsBacSiLoc, 180);
        cboThoiGian = taoOChon(dsThoiGianLoc, 180);
        nutChonKhoangNgay = taoNutLienKet("Khoảng ngày", RangBuocGiaoDien.MAU_CHU_DAO);

        nutXemChiTiet = taoNutLienKet("Xem chi tiết", RangBuocGiaoDien.MAU_CHU_DAO);
        nutChinhSua = taoNutLienKet("Chỉnh sửa", RangBuocGiaoDien.MAU_CHU_DAO);
        nutXoa = taoNutLienKet("Xóa", RangBuocGiaoDien.MAU_NGUY_HIEM_CHU);

        nutXemChiTiet.setEnabled(false);
        nutChinhSua.setEnabled(false);
        nutXoa.setEnabled(false);

        nutXuatDanhSach = new NutBoTron("Xuất danh sách", RangBuocGiaoDien.MAU_NEN_THE,
                RangBuocGiaoDien.MAU_DONG_RE_CHUOT, RangBuocGiaoDien.MAU_DUONG_VIEN,
                RangBuocGiaoDien.MAU_CHU_CHINH, 8);
        nutXuatDanhSach.setPreferredSize(new Dimension(154, CHIEU_CAO_O_NHAP));
        nutXuatDanhSach.setMaximumSize(new Dimension(154, CHIEU_CAO_O_NHAP));

        panelCongCu.add(txtTimKiem);
        panelCongCu.add(Box.createHorizontalStrut(12));
        panelCongCu.add(cboBacSi);
        panelCongCu.add(Box.createHorizontalStrut(12));
        panelCongCu.add(cboThoiGian);
        panelCongCu.add(Box.createHorizontalStrut(8));
        panelCongCu.add(nutChonKhoangNgay);
        panelCongCu.add(Box.createHorizontalGlue());
        panelCongCu.add(nutXemChiTiet);
        panelCongCu.add(Box.createHorizontalStrut(14));
        panelCongCu.add(nutChinhSua);
        panelCongCu.add(Box.createHorizontalStrut(14));
        panelCongCu.add(nutXoa);
        panelCongCu.add(Box.createHorizontalStrut(24));
        panelCongCu.add(nutXuatDanhSach);
    }
    
    //Định nghĩa các cột, thiết lập chiều rộng cột và sự kiện chọn dòng của bảng
    private void khoiTaoBang() {
        bangLichSuKham = new TableMau(tieuDeCot, new Object[0][tieuDeCot.length]);
        bangLichSuKham.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        int[] doRongCot = { 80, 120, 140, 140, 170, 170, 100, 150 };
        for (int i = 0; i < doRongCot.length; i++) {
            bangLichSuKham.getColumnModel().getColumn(i).setPreferredWidth(doRongCot[i]);
        }
        bangLichSuKham.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                capNhatTrangThaiNutHanhDong();
            }
        });

        thanhCuonBang = new JScrollPane(bangLichSuKham);
        thanhCuonBang.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, RangBuocGiaoDien.MAU_DUONG_VIEN));
        thanhCuonBang.getViewport().setBackground(RangBuocGiaoDien.MAU_NEN_THE);
        thanhCuonBang.getVerticalScrollBar().setUnitIncrement(16);
    }

    // CÀI ĐẶT SỰ KIỆN CHO CỤM NÚT THAO TÁC
    private void caiDatSuKien() {
        nutThemLuotKham.addActionListener(e -> moFormHoSo(null));
        nutXemChiTiet.addActionListener(e -> xemDongDaChon());
        nutChinhSua.addActionListener(e -> chinhSuaDongDaChon());
        nutXoa.addActionListener(e -> xoaDongDaChon());
        nutXuatDanhSach.addActionListener(e -> xuatDanhSach());
        nutChonKhoangNgay.addActionListener(e -> chonKhoangNgay());
        cboBacSi.addActionListener(e -> locDuLieu());
        cboThoiGian.addActionListener(e -> locDuLieu());
        txtTimKiem.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) { locDuLieu(); }
            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) { locDuLieu(); }
            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) { locDuLieu(); }
        });
        bangLichSuKham.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && bangLichSuKham.getSelectedRowCount() == 1) {
                    xemDongDaChon();
                }
            }
        });
        capNhatTrangThaiNutHanhDong();
    }

    //Gọi service nạp danh sách hồ sơ sức khỏe và nạp danh sách bác sĩ vào combobox
    public void loadDataToTable() {
        try {
            LichSuKhamService.DuLieuManHinh duLieu = service.taiDuLieu();
            danhSachHoSo = duLieu.hoSo;
            List<BacSi_entity> bacSi = duLieu.bacSi;
            Object selected = cboBacSi.getSelectedItem();
            cboBacSi.removeAllItems();
            cboBacSi.addItem("Bác sĩ: Tất cả");
            for (BacSi_entity item : bacSi) {
                cboBacSi.addItem(item.getHoTen() + " (" + item.getMaBacSi() + ")");
            }
            if (selected != null && selected.toString().startsWith("Bác sĩ:")) {
                cboBacSi.setSelectedIndex(0);
            } else if (selected != null) {
                cboBacSi.setSelectedItem(selected);
            }
            locDuLieu();
            capNhatThongKe();
        } catch (SQLException | RuntimeException e) {
            JOptionPane.showMessageDialog(this, "Không thể tải lịch sử khám: " + e.getMessage(),
                    "Lỗi tải dữ liệu", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    //Lọc danh sách theo từ khóa, bác sĩ phụ trách, mốc thời gian và khoảng ngày.
    private void locDuLieu() {
        if (bangLichSuKham == null) return;
        String doctor = String.valueOf(cboBacSi.getSelectedItem());
        String time = String.valueOf(cboThoiGian.getSelectedItem());
        LocalDate today = LocalDate.now();
        danhSachDangHienThi =
                service.loc(danhSachHoSo, txtTimKiem.getText(), doctor, time, tuNgay, denNgay, today);
        DefaultTableModel model = (DefaultTableModel) bangLichSuKham.getModel();
        model.setRowCount(0);
        for (HoSoSucKhoe_entity hs : danhSachDangHienThi) {
            model.addRow(new Object[] { hs.getMaHSSK(),
                    value(hs.getTenThuCung()) + " (" + (hs.getMaTC() != null ? hs.getMaTC().getMaTC() : "") + ")", value(hs.getChuHo()),
                    hs.getNgayKham() == null ? "" : DINH_DANG_NGAY_GIO.format(hs.getNgayKham()),
                    value(hs.getTrieuChung()), value(hs.getChuanDoan()),
                    hs.getCanNang() == null ? "" : hs.getCanNang().toPlainString(), value(hs.getTenBacSi()) });
        }
        bangLichSuKham.clearSelection();
        capNhatTrangThaiNutHanhDong();
    }

    //Cập nhật số liệu thống kê ở 4 thẻ trên cùng dựa theo danh sách hồ sơ hiện tại và ngày hiện tại.
    private void capNhatThongKe() {
        LichSuKhamService.ThongKe thongKe = service.thongKe(danhSachHoSo, LocalDate.now());
        nhanSoTongLuotKham.setText(String.valueOf(thongKe.tongLuot));
        nhanSoKhamHomNay.setText(String.valueOf(thongKe.homNay));
        nhanSoKhamThangNay.setText(String.valueOf(thongKe.thangNay));
        nhanSoBacSi.setText(String.valueOf(thongKe.soBacSi));
    }

    private String value(String text) {
        return text == null ? "" : text;
    }

    //Mở popup cho phép người dùng nhập khoảng ngày khám để lọc danh sách. Nếu nhập sai định dạng ngày, hiển thị cảnh báo.
    private void chonKhoangNgay() {
        JTextField tu = new JTextField(tuNgay == null ? "" : DINH_DANG_NGAY.format(tuNgay));
        JTextField den = new JTextField(denNgay == null ? "" : DINH_DANG_NGAY.format(denNgay));
        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.add(new JLabel("Từ ngày (dd/MM/yyyy):")); form.add(tu);
        form.add(new JLabel("Đến ngày (dd/MM/yyyy):")); form.add(den);
        if (JOptionPane.showConfirmDialog(this, form, "Lọc theo khoảng ngày",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        try {
            LichSuKhamService.KhoangNgay khoang = service.khoangNgay(tu.getText(), den.getText());
            tuNgay = khoang.tuNgay;
            denNgay = khoang.denNgay;
            cboThoiGian.setSelectedIndex(0);
            locDuLieu();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Khoảng ngày không hợp lệ: " + e.getMessage(),
                    "Sai định dạng ngày", JOptionPane.WARNING_MESSAGE);
        }
    }

    private String layMaHoSoDaChon() {
        int row = layDongDaChon();
        return row < 0 ? null : String.valueOf(bangLichSuKham.getModel().getValueAt(row, 0));
    }

    //Mở form đẹp để thêm/cập nhật hồ sơ khám; thú cưng được tìm kiếm động theo mã, tên, chủ nuôi hoặc SĐT.
    private void moFormHoSo(HoSoSucKhoe_entity hoSoHienTai) {
        try {
            List<ThuCung_entity> thuCungList = hoSoHienTai == null
                    ? service.taiThuCungDangKham()
                    : service.taiThuCung();
            List<BacSi_entity> bacSiList = service.taiBacSi();

            if (thuCungList == null || thuCungList.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Chưa có thú cưng trong hệ thống. Hãy tạo hồ sơ thú cưng trước.",
                        "Không có thú cưng", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (bacSiList == null || bacSiList.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Chưa có bác sĩ trong hệ thống.",
                        "Không có bác sĩ", JOptionPane.WARNING_MESSAGE);
                return;
            }

            JTextField txtMa = new JTextField(hoSoHienTai == null
                    ? service.maTiepTheo() : hoSoHienTai.getMaHSSK());
            txtMa.setEditable(false);
            txtMa.setFont(RangBuocGiaoDien.fontThuong(13));

            OTimKiemGoiY txtTimThuCung = new OTimKiemGoiY(
                    "Tìm theo mã, tên thú cưng, chủ nuôi hoặc SĐT...");
            txtTimThuCung.setPreferredSize(new Dimension(420, CHIEU_CAO_O_NHAP));
            txtTimThuCung.setFont(RangBuocGiaoDien.fontThuong(13));
            txtTimThuCung.setToolTipText("Ví dụ: TC001, Mimi, Nguyễn Văn A hoặc 090...");

            DefaultComboBoxModel<ThuCung_entity> modelThuCung = new DefaultComboBoxModel<>();
            JComboBox<ThuCung_entity> cboThuCung = new JComboBox<>(modelThuCung);
            cboThuCung.setFont(RangBuocGiaoDien.fontThuong(13));
            cboThuCung.setMaximumRowCount(8);
            cboThuCung.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object item, int index,
                        boolean selected, boolean focus) {
                    JLabel label = (JLabel) super.getListCellRendererComponent(
                            list, item, index, selected, focus);
                    label.setBorder(new EmptyBorder(8, 10, 8, 10));
                    if (item instanceof ThuCung_entity) {
                        ThuCung_entity tc = (ThuCung_entity) item;
                        String chu = tc.getMaKH() == null ? "" : value(tc.getMaKH().getHoTen());
                        String sdt = tc.getMaKH() == null ? "" : value(tc.getMaKH().getSdt());
                        label.setText(value(tc.getTenTC()) + " (" + value(tc.getMaTC()) + ")"
                                + (chu.isEmpty() ? "" : " - " + chu)
                                + (sdt.isEmpty() ? "" : " - " + sdt));
                    } else {
                        label.setText("-- Chọn thú cưng --");
                    }
                    return label;
                }
            });

            JComboBox<BacSi_entity> cboBacSiForm = new JComboBox<>(bacSiList.toArray(new BacSi_entity[0]));
            cboBacSiForm.setFont(RangBuocGiaoDien.fontThuong(13));
            cboBacSiForm.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object item, int index,
                        boolean selected, boolean focus) {
                    JLabel label = (JLabel) super.getListCellRendererComponent(
                            list, item, index, selected, focus);
                    label.setBorder(new EmptyBorder(8, 10, 8, 10));
                    if (item instanceof BacSi_entity) {
                        BacSi_entity bs = (BacSi_entity) item;
                        label.setText(value(bs.getHoTen()) + " (" + value(bs.getMaBacSi()) + ")");
                    }
                    return label;
                }
            });

            JLabel lblKetQuaThuCung = new JLabel();
            lblKetQuaThuCung.setFont(RangBuocGiaoDien.fontThuong(12));
            lblKetQuaThuCung.setForeground(RangBuocGiaoDien.MAU_CHU_PHU);

            Runnable locThuCung = () -> {
                String tuKhoa = chuanHoaTuKhoa(txtTimThuCung.getText());
                ThuCung_entity dangChon = (ThuCung_entity) cboThuCung.getSelectedItem();
                String maDangChon = dangChon == null ? "" : value(dangChon.getMaTC());

                modelThuCung.removeAllElements();
                for (ThuCung_entity tc : thuCungList) {
                    String chu = tc.getMaKH() == null ? "" : value(tc.getMaKH().getHoTen());
                    String sdt = tc.getMaKH() == null ? "" : value(tc.getMaKH().getSdt());
                    String thongTin = chuanHoaTuKhoa(
                            value(tc.getMaTC()) + " " + value(tc.getTenTC()) + " "
                                    + value(tc.getLoai()) + " " + chu + " " + sdt);
                    boolean khop = tuKhoa.isEmpty();
                    if (!tuKhoa.isEmpty()) {
                        khop = true;
                        for (String tu : tuKhoa.split("\\s+")) {
                            if (!thongTin.contains(tu)) {
                                khop = false;
                                break;
                            }
                        }
                    }
                    if (khop) {
                        modelThuCung.addElement(tc);
                    }
                }

                ThuCung_entity luaChonGiuaNguyen = null;
                if (!maDangChon.isEmpty()) {
                    for (int i = 0; i < modelThuCung.getSize(); i++) {
                        ThuCung_entity tc = modelThuCung.getElementAt(i);
                        if (maDangChon.equals(value(tc.getMaTC()))) {
                            luaChonGiuaNguyen = tc;
                            break;
                        }
                    }
                }
                cboThuCung.setSelectedItem(luaChonGiuaNguyen);
                int soKetQua = modelThuCung.getSize();
                lblKetQuaThuCung.setText(soKetQua == 0
                        ? "Không tìm thấy thú cưng phù hợp."
                        : "Tìm thấy " + soKetQua + " thú cưng.");
                lblKetQuaThuCung.setForeground(soKetQua == 0
                        ? RangBuocGiaoDien.MAU_CANH_BAO_DO
                        : RangBuocGiaoDien.MAU_CHU_PHU);
            };

            txtTimThuCung.getDocument().addDocumentListener(new DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent e) {
                    locThuCung.run();
                }

                @Override
                public void removeUpdate(DocumentEvent e) {
                    locThuCung.run();
                }

                @Override
                public void changedUpdate(DocumentEvent e) {
                    locThuCung.run();
                }
            });

            if (hoSoHienTai != null) {
                if (hoSoHienTai.getMaTC() != null) {
                    txtTimThuCung.setText(value(hoSoHienTai.getMaTC().getTenTC()));
                    locThuCung.run();
                    for (int i = 0; i < cboThuCung.getItemCount(); i++) {
                        ThuCung_entity tc = cboThuCung.getItemAt(i);
                        if (hoSoHienTai.getMaTC().getMaTC().equals(tc.getMaTC())) {
                            cboThuCung.setSelectedIndex(i);
                            break;
                        }
                    }
                }
                for (int i = 0; i < cboBacSiForm.getItemCount(); i++) {
                    if (hoSoHienTai.getMaBacSi() != null && hoSoHienTai.getMaBacSi().equals(cboBacSiForm.getItemAt(i))) cboBacSiForm.setSelectedIndex(i);
                }
            }

            JTextField txtNgay = new JTextField(hoSoHienTai == null
                    ? DINH_DANG_NGAY_GIO.format(LocalDateTime.now().withSecond(0).withNano(0))
                    : DINH_DANG_NGAY_GIO.format(hoSoHienTai.getNgayKham()));
            if (hoSoHienTai != null) {
                txtNgay.setEditable(false);
                txtNgay.setEnabled(false);
                txtNgay.setToolTipText("Thời gian tạo hồ sơ khám không được chỉnh sửa.");
                txtNgay.setDisabledTextColor(RangBuocGiaoDien.MAU_CHU_CHINH);
            }
            JTextField txtTrieuChung = new JTextField(hoSoHienTai == null ? "" : value(hoSoHienTai.getTrieuChung()));
            JTextField txtChuanDoan = new JTextField(hoSoHienTai == null ? "" : value(hoSoHienTai.getChuanDoan()));
            JTextField txtCanNang = new JTextField(hoSoHienTai == null || hoSoHienTai.getCanNang() == null
                    ? "" : hoSoHienTai.getCanNang().toPlainString());

            for (JComponent component : new JComponent[] {
                    txtMa, txtTimThuCung, cboThuCung, cboBacSiForm,
                    txtNgay, txtTrieuChung, txtChuanDoan, txtCanNang
            }) {
                component.setFont(RangBuocGiaoDien.fontThuong(13));
            }
            if (hoSoHienTai == null) {
                locThuCung.run();
            }

            JPanel cardThuCung = taoTheFormHoSo("1  CHỌN THÚ CƯNG");
            themTruongHoSo(cardThuCung, "Tìm kiếm", txtTimThuCung);
            cardThuCung.add(lblKetQuaThuCung);
            cardThuCung.add(Box.createVerticalStrut(8));
            themTruongHoSo(cardThuCung, "Thú cưng", cboThuCung);

            JPanel cardKham = taoTheFormHoSo("2  THÔNG TIN KHÁM");
            themTruongHoSo(cardKham, "Mã hồ sơ", txtMa);
            themTruongHoSo(cardKham, "Bác sĩ phụ trách", cboBacSiForm);
            themTruongHoSo(cardKham, "Ngày khám (dd/MM/yyyy HH:mm)", txtNgay);
            themTruongHoSo(cardKham, "Cân nặng (kg)", txtCanNang);

            JPanel cardChanDoan = taoTheFormHoSo("3  TRIỆU CHỨNG & CHẨN ĐOÁN");
            themTruongHoSo(cardChanDoan, "Triệu chứng", txtTrieuChung);
            JTextArea txtChuanDoanArea = new JTextArea(
                    hoSoHienTai == null ? "" : value(hoSoHienTai.getChuanDoan()), 5, 28);
            txtChuanDoanArea.setText(txtChuanDoan.getText());
            txtChuanDoanArea.setLineWrap(true);
            txtChuanDoanArea.setWrapStyleWord(true);
            txtChuanDoanArea.setFont(RangBuocGiaoDien.fontThuong(13));
            txtChuanDoanArea.setBorder(new EmptyBorder(8, 10, 8, 10));
            JScrollPane cuonChanDoan = new JScrollPane(txtChuanDoanArea);
            cuonChanDoan.setBorder(BorderFactory.createLineBorder(
                    RangBuocGiaoDien.MAU_DUONG_VIEN, 1, true));
            themTruongHoSo(cardChanDoan, "Chẩn đoán", cuonChanDoan);

            JPanel noiDung = new JPanel(new GridLayout(1, 3, 14, 0));
            noiDung.setOpaque(false);
            noiDung.setBorder(new EmptyBorder(18, 22, 18, 22));
            noiDung.add(cardThuCung);
            noiDung.add(cardKham);
            noiDung.add(cardChanDoan);

            JScrollPane cuonNoiDung = new JScrollPane(noiDung,
                    JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                    JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            cuonNoiDung.setBorder(null);
            cuonNoiDung.getViewport().setBackground(RangBuocGiaoDien.MAU_NEN_TRANG);

            JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this),
                    hoSoHienTai == null ? "Thêm lượt khám" : "Cập nhật hồ sơ khám",
                    Dialog.ModalityType.APPLICATION_MODAL);
            dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
            dialog.setLayout(new BorderLayout());
            dialog.getContentPane().setBackground(RangBuocGiaoDien.MAU_NEN_TRANG);

            JPanel header = new JPanel();
            header.setOpaque(false);
            header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
            header.setBorder(new EmptyBorder(20, 24, 16, 24));
            JLabel lblTieuDe = new JLabel(hoSoHienTai == null
                    ? "Tạo hồ sơ khám mới" : "Cập nhật hồ sơ khám");
            lblTieuDe.setFont(RangBuocGiaoDien.fontDam(22));
            lblTieuDe.setForeground(RangBuocGiaoDien.MAU_CHU_CHINH);
            JLabel lblMoTa = new JLabel("Tìm và chọn thú cưng, sau đó nhập thông tin khám.");
            lblMoTa.setFont(RangBuocGiaoDien.fontThuong(13));
            lblMoTa.setForeground(RangBuocGiaoDien.MAU_CHU_PHU);
            header.add(lblTieuDe);
            header.add(Box.createVerticalStrut(5));
            header.add(lblMoTa);

            JLabel lblLoi = new JLabel(" ");
            lblLoi.setFont(RangBuocGiaoDien.fontThuong(12));
            lblLoi.setForeground(RangBuocGiaoDien.MAU_NGUY_HIEM_CHU);

            NutBoTron nutHuy = new NutBoTron("Hủy", Color.WHITE,
                    RangBuocGiaoDien.MAU_DONG_RE_CHUOT,
                    RangBuocGiaoDien.MAU_DUONG_VIEN,
                    RangBuocGiaoDien.MAU_CHU_CHINH, 8);
            NutBoTron nutLuu = new NutBoTron("Lưu hồ sơ",
                    RangBuocGiaoDien.MAU_CHU_DAO,
                    RangBuocGiaoDien.MAU_CHU_DAO_RE_CHUOT, null, Color.WHITE, 8);
            nutHuy.setPreferredSize(new Dimension(90, 38));
            nutLuu.setPreferredSize(new Dimension(130, 38));
            nutHuy.addActionListener(e -> dialog.dispose());

            String title = hoSoHienTai == null ? "Thêm lượt khám" : "Cập nhật hồ sơ khám";
            nutLuu.addActionListener(e -> {
                ThuCung_entity tc = (ThuCung_entity) cboThuCung.getSelectedItem();
                BacSi_entity bs = (BacSi_entity) cboBacSiForm.getSelectedItem();
                if (tc == null) {
                    lblLoi.setText("Hãy tìm và chọn một thú cưng.");
                    return;
                }
                try {
                    boolean saved = service.luu(new LichSuKhamService.ThongTinHoSo(
                            txtMa.getText(), hoSoHienTai == null, tc, bs, txtNgay.getText(),
                            txtTrieuChung.getText(), txtChuanDoanArea.getText(), txtCanNang.getText()));
                    if (saved) {
                        dialog.dispose();
                        JOptionPane.showMessageDialog(this, "Đã lưu hồ sơ khám.", "Thành công",
                                JOptionPane.INFORMATION_MESSAGE);
                        loadDataToTable();
                    } else {
                        lblLoi.setText("Không thể lưu hồ sơ khám.");
                    }
                } catch (IllegalArgumentException ex) {
                    lblLoi.setText(ex.getMessage());
                } catch (SQLException ex) {
                    lblLoi.setText("Lỗi cơ sở dữ liệu: " + ex.getMessage());
                } catch (RuntimeException ex) {
                    lblLoi.setText("Lỗi xử lý hồ sơ khám: " + ex.getMessage());
                }
            });

            JPanel nutBam = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            nutBam.setOpaque(false);
            nutBam.add(nutHuy);
            nutBam.add(nutLuu);
            JPanel footer = new JPanel(new BorderLayout(12, 0));
            footer.setBackground(Color.WHITE);
            footer.setBorder(new EmptyBorder(12, 24, 18, 24));
            footer.add(lblLoi, BorderLayout.CENTER);
            footer.add(nutBam, BorderLayout.EAST);

            dialog.add(header, BorderLayout.NORTH);
            dialog.add(cuonNoiDung, BorderLayout.CENTER);
            dialog.add(footer, BorderLayout.SOUTH);
            dialog.getRootPane().setDefaultButton(nutLuu);
            dialog.setResizable(true);
            dialog.setMinimumSize(new Dimension(980, 620));
            dialog.setSize(1100, 680);
            dialog.setLocationRelativeTo(this);
            dialog.setVisible(true);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Dữ liệu không hợp lệ", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi xử lý hồ sơ khám: " + e.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, "Lỗi xử lý hồ sơ khám: " + e.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    //(tự động bật/tắt nút Xem, Sửa, Xóa khi người dùng chọn dòng trên bảng).
    private void capNhatTrangThaiNutHanhDong() {
        boolean coMotDongDuocChon = bangLichSuKham.getSelectedRowCount() == 1;
        nutXemChiTiet.setEnabled(coMotDongDuocChon);
        nutChinhSua.setEnabled(coMotDongDuocChon);
        nutXoa.setEnabled(coMotDongDuocChon);
    }

    //ChonDongDaChon(): Lấy chỉ số dòng đã chọn trong bảng, trả về -1 nếu không có dòng nào được chọn.
    private int layDongDaChon() {
        if (bangLichSuKham.getSelectedRowCount() != 1) {
            return -1;
        }
        int dong = bangLichSuKham.getSelectedRow();
        return dong < 0 ? -1 : bangLichSuKham.convertRowIndexToModel(dong);
    }

    //Xem chi tiết hồ sơ sức khỏe của dòng được chọn, hiển thị thông tin trong một hộp thoại JOptionPane.
    private void xemDongDaChon() {
        String maHoSo = layMaHoSoDaChon();
        if (maHoSo == null) {
            return;
        }
        try {
            HoSoSucKhoe_entity hs = service.timTheoMa(maHoSo);
            if (hs == null) {
                JOptionPane.showMessageDialog(this, "Không tìm thấy hồ sơ " + maHoSo + ".",
                        "Không tìm thấy", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String chiTiet = "Mã hồ sơ: " + hs.getMaHSSK()
                    + "\nThú cưng: " + value(hs.getTenThuCung()) + " (" + (hs.getMaTC() != null ? hs.getMaTC().getMaTC() : "") + ")"
                    + "\nChủ nuôi: " + value(hs.getChuHo())
                    + "\nBác sĩ: " + value(hs.getTenBacSi()) + " (" + (hs.getMaBacSi() != null ? hs.getMaBacSi().getMaBacSi() : "") + ")"
                    + "\nNgày khám: " + (hs.getNgayKham() == null ? "" : DINH_DANG_NGAY_GIO.format(hs.getNgayKham()))
                    + "\nTriệu chứng: " + value(hs.getTrieuChung())
                    + "\nChẩn đoán: " + value(hs.getChuanDoan())
                    + "\nCân nặng (kg): " + (hs.getCanNang() == null ? "" : hs.getCanNang().toPlainString());
            JOptionPane.showMessageDialog(this, chiTiet, "Chi tiết lượt khám",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException | RuntimeException e) {
            JOptionPane.showMessageDialog(this, "Không thể tải chi tiết hồ sơ: " + e.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    //Chỉnh sửa hồ sơ sức khỏe của dòng được chọn, hiển thị thông tin trong một hộp thoại JOptionPane để người dùng có thể cập nhật.
    private void chinhSuaDongDaChon() {
        String maHoSo = layMaHoSoDaChon();
        if (maHoSo == null) {
            return;
        }
        try {
            HoSoSucKhoe_entity hs = service.timTheoMa(maHoSo);
            if (hs == null) {
                JOptionPane.showMessageDialog(this, "Không tìm thấy hồ sơ " + maHoSo + ".",
                        "Không tìm thấy", JOptionPane.WARNING_MESSAGE);
                return;
            }
            moFormHoSo(hs);
        } catch (SQLException | RuntimeException e) {
            JOptionPane.showMessageDialog(this, "Không thể tải hồ sơ để sửa: " + e.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    //Xóa hồ sơ sức khỏe của dòng được chọn, hiển thị hộp thoại xác nhận trước khi xóa. Nếu xóa thành công, nạp lại danh sách hồ sơ.
    private void xoaDongDaChon() {
        String maHoSo = layMaHoSoDaChon();
        if (maHoSo == null) {
            return;
        }
        int luaChon = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc chắn muốn xóa hồ sơ khám \"" + maHoSo + "\" không?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (luaChon == JOptionPane.YES_OPTION) {
            try {
                if (service.xoa(maHoSo)) {
                    JOptionPane.showMessageDialog(this, "Đã xóa hồ sơ khám.",
                            "Thành công", JOptionPane.INFORMATION_MESSAGE);
                    loadDataToTable();
                } else {
                    JOptionPane.showMessageDialog(this, "Không tìm thấy hồ sơ để xóa.",
                            "Xóa thất bại", JOptionPane.WARNING_MESSAGE);
                }
            } catch (SQLException | RuntimeException e) {
                JOptionPane.showMessageDialog(this, "Không thể xóa hồ sơ khám: " + e.getMessage(),
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    //Xuất danh sách hồ sơ sức khỏe hiện tại ra tệp CSV, hiển thị hộp thoại chọn tệp và cảnh báo nếu tệp đã tồn tại.
    private void xuatDanhSach() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("lich-su-kham.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        java.io.File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase(Locale.ROOT).endsWith(".csv")) {
            file = new java.io.File(file.getParentFile(), file.getName() + ".csv");
        }
        if (file.exists() && JOptionPane.showConfirmDialog(this, "Tệp đã tồn tại, ghi đè?",
                "Xác nhận", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            service.xuatDanhSach(file, danhSachDangHienThi);
            JOptionPane.showMessageDialog(this, "Đã xuất tệp: " + file.getAbsolutePath(),
                    "Xuất thành công", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Không thể xuất danh sách: " + e.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    // =========================================================================
    // CÁC HÀM TIỆN ÍCH TẠO THÀNH PHẦN
    // =========================================================================
    private JPanel taoTheFormHoSo(String tieuDe) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(RangBuocGiaoDien.MAU_DUONG_VIEN, 1, true),
                new EmptyBorder(18, 18, 18, 18)));
        JLabel lblTieuDe = new JLabel(tieuDe);
        lblTieuDe.setFont(RangBuocGiaoDien.fontDam(13));
        lblTieuDe.setForeground(RangBuocGiaoDien.MAU_CHU_DAO);
        lblTieuDe.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblTieuDe);
        card.add(Box.createVerticalStrut(16));
        return card;
    }

    private void themTruongHoSo(JPanel card, String nhan, JComponent truong) {
        JLabel lbl = new JLabel(nhan);
        lbl.setFont(RangBuocGiaoDien.fontDam(12));
        lbl.setForeground(RangBuocGiaoDien.MAU_CHU_PHU);

        truong.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(RangBuocGiaoDien.MAU_DUONG_VIEN, 1, true),
                new EmptyBorder(7, 9, 7, 9)));
        int cao = truong instanceof JScrollPane ? 128 : CHIEU_CAO_O_NHAP;
        truong.setPreferredSize(new Dimension(260, cao));
        truong.setMaximumSize(new Dimension(Integer.MAX_VALUE, cao));

        JPanel pnlTruong = new JPanel(new BorderLayout(0, 6));
        pnlTruong.setOpaque(false);
        pnlTruong.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlTruong.setMaximumSize(new Dimension(Integer.MAX_VALUE, cao + 28));
        pnlTruong.add(lbl, BorderLayout.NORTH);
        pnlTruong.add(truong, BorderLayout.CENTER);
        card.add(pnlTruong);
        card.add(Box.createVerticalStrut(12));
    }

    private static String chuanHoaTuKhoa(String giaTri) {
        return Normalizer.normalize(giaTri == null ? "" : giaTri, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .replace('đ', 'd')
                .replace('Đ', 'D')
                .toLowerCase(Locale.ROOT)
                .trim();
    }

    private JComboBox<String> taoOChon(String[] danhSach, int doRong) {
        JComboBox<String> o = new JComboBox<>(danhSach);
        o.setFont(RangBuocGiaoDien.fontThuong(13));
        o.setBackground(RangBuocGiaoDien.MAU_NEN_THE);
        o.setForeground(RangBuocGiaoDien.MAU_CHU_CHINH);
        o.setPreferredSize(new Dimension(doRong, CHIEU_CAO_O_NHAP));
        o.setMaximumSize(new Dimension(doRong, CHIEU_CAO_O_NHAP));
        return o;
    }

    private JButton taoNutLienKet(String chu, Color mauChu) {
        JButton nut = new JButton(chu);
        nut.setFont(RangBuocGiaoDien.fontThuong(12));
        nut.setForeground(mauChu);
        nut.setContentAreaFilled(false);
        nut.setBorderPainted(false);
        nut.setFocusPainted(false);
        nut.setMargin(new Insets(0, 0, 0, 0));
        nut.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return nut;
    }

    // =========================================================================
    // GETTERS (để nhóm làm chức năng truy cập khi cần)
    // =========================================================================
    public TableMau getBangLichSuKham() {
        return bangLichSuKham;
    }

    public OTimKiemGoiY getTxtTimKiem() {
        return txtTimKiem;
    }

    public JComboBox<String> getCboBacSi() {
        return cboBacSi;
    }

    public JComboBox<String> getCboThoiGian() {
        return cboThoiGian;
    }

    public JButton getNutThemLuotKham() {
        return nutThemLuotKham;
    }

    
}
