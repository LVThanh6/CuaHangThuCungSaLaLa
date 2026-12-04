package GUI;

import GUI.HoSoThuCungGUI.NutBoTron;
import GUI.HoSoThuCungGUI.OTimKiemGoiY;
import GUI.HoSoThuCungGUI.PanelBoTron;
import Service.DonThuocService;
import entity.BacSi_entity;
import entity.ChiTietDonThuoc_entity;
import entity.DonThuoc_entity;
import entity.HoSoSucKhoe_entity;
import entity.ThuCung_entity;
import entity.Thuoc_entity;
import java.awt.*;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

public class DonThuocGUI extends JPanel {

    private static final int KHOANG_CACH_LE = 20;
    private static final int KHOANG_CACH_THE = 16;
    private static final int BAN_KINH_THE = 12;
    private static final int CHIEU_CAO_THE_THONG_KE = 80;
    private static final int CHIEU_CAO_O_NHAP = 38;
    private static final DateTimeFormatter DINH_DANG_NGAY_GIO = DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm");
    private static final DateTimeFormatter DINH_DANG_NGAY = DateTimeFormatter.ofPattern("dd/MM/uuuu");

    private final String[] tieuDeCot = { "Mã đơn thuốc", "Thú cưng", "Mã hồ sơ", "Bác sĩ kê đơn", "Ngày kê đơn",
            "Số loại thuốc", "Ghi chú", "Trạng thái" };
    private final String[] dsTrangThaiLoc = { "Trạng thái: Tất cả", "Chờ lấy thuốc", "Đã cấp thuốc", "Hoàn thành" };

    private final String[] dsThoiGianLoc = {
        "Thời gian: Tất cả", "Hôm nay", "Tuần này",
        "Tháng 1", "Tháng 2", "Tháng 3", "Tháng 4", "Tháng 5", "Tháng 6",
        "Tháng 7", "Tháng 8", "Tháng 9", "Tháng 10", "Tháng 11", "Tháng 12",
        "Tùy chỉnh khoảng ngày..."
    };

    private final DonThuocService service = new DonThuocService();

    private List<DonThuoc_entity> danhSachDonThuoc = new ArrayList<>();
    private List<DonThuoc_entity> daLoc = new ArrayList<>();

    private LocalDate tuNgay;
    private LocalDate denNgay;

    private JPanel panelTieuDe, panelThongKe;
    private JLabel nhanSoTongDon, nhanSoDaCapThuoc, nhanSoChoLayThuoc, nhanTongSoThuoc;
    private PanelBoTron panelTheBang;
    private JPanel panelCongCu;
    private OTimKiemGoiY txtTimKiem;
    private JComboBox<String> cboTrangThai, cboThoiGian;

    private JButton nutChonKhoangNgay, nutXemChiTiet, nutChinhSua, nutXoa, nutXuatThuoc;
    private NutBoTron nutKeDonThuoc, nutXuatDanhSach;
    private TableMau bangDonThuoc;
    private JScrollPane thanhCuonBang;

    public DonThuocGUI() {
        khoiTaoGiaoDien();
        caiDatSuKien();
        loadDataToTable();
    }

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

    private void khoiTaoTieuDe() {
        panelTieuDe = new JPanel(new BorderLayout());
        panelTieuDe.setOpaque(false);
        panelTieuDe.setBorder(new EmptyBorder(0, 0, KHOANG_CACH_THE, 0));

        JPanel panelChu = new JPanel(); panelChu.setOpaque(false); panelChu.setLayout(new BoxLayout(panelChu, BoxLayout.Y_AXIS));
        JLabel nhanDuongDan = new JLabel("Thú cưng / Đơn thuốc"); nhanDuongDan.setFont(RangBuocGiaoDien.fontThuong(12)); nhanDuongDan.setForeground(RangBuocGiaoDien.MAU_CHU_PHU);
        JLabel nhanTieuDe = new JLabel("Đơn thuốc"); nhanTieuDe.setFont(RangBuocGiaoDien.fontDam(26)); nhanTieuDe.setForeground(RangBuocGiaoDien.MAU_CHU_CHINH);
        panelChu.add(nhanDuongDan); panelChu.add(Box.createVerticalStrut(4)); panelChu.add(nhanTieuDe);

        nutKeDonThuoc = new NutBoTron("+  Kê đơn thuốc", RangBuocGiaoDien.MAU_CHU_DAO, RangBuocGiaoDien.MAU_CHU_DAO_RE_CHUOT, null, Color.WHITE, 8);
        nutKeDonThuoc.setPreferredSize(new Dimension(146, 40));
        JPanel panelNut = new JPanel(new GridBagLayout()); panelNut.setOpaque(false); panelNut.add(nutKeDonThuoc);

        panelTieuDe.add(panelChu, BorderLayout.WEST); panelTieuDe.add(panelNut, BorderLayout.EAST);
    }

    private void khoiTaoThongKe() {
        panelThongKe = new JPanel(new GridLayout(1, 4, KHOANG_CACH_THE, 0));
        panelThongKe.setOpaque(false); panelThongKe.setPreferredSize(new Dimension(0, CHIEU_CAO_THE_THONG_KE));

        nhanSoTongDon = new JLabel("0"); nhanSoDaCapThuoc = new JLabel("0");
        nhanSoChoLayThuoc = new JLabel("0"); nhanTongSoThuoc = new JLabel("0");

        panelThongKe.add(taoTheThongKe("ĐT", "Tổng đơn thuốc", nhanSoTongDon, "Đơn đã kê"));
        panelThongKe.add(taoTheThongKe("CT", "Hoàn thành / Cấp", nhanSoDaCapThuoc, "Đã giao thuốc"));
        panelThongKe.add(taoTheThongKe("CL", "Chờ lấy thuốc", nhanSoChoLayThuoc, "Cần xử lý"));
        panelThongKe.add(taoTheThongKe("TH", "Tổng loại thuốc", nhanTongSoThuoc, "Trong các đơn thuốc"));
    }

    private PanelBoTron taoTheThongKe(String bieuTuong, String tieuDe, JLabel nhanSo, String moTa) {
        PanelBoTron the = new PanelBoTron(new BorderLayout(14, 0), BAN_KINH_THE, RangBuocGiaoDien.MAU_NEN_THE, RangBuocGiaoDien.MAU_DUONG_VIEN);
        the.setBorder(new EmptyBorder(0, 18, 0, 12));
        PanelBoTron khungBieuTuong = new PanelBoTron(new GridBagLayout(), 10, RangBuocGiaoDien.MAU_CHU_DAO_NHAT, RangBuocGiaoDien.MAU_CHU_DAO_NHAT);
        khungBieuTuong.setPreferredSize(new Dimension(40, 40));
        JLabel nhanBieuTuong = new JLabel(bieuTuong); nhanBieuTuong.setFont(RangBuocGiaoDien.fontDam(13)); nhanBieuTuong.setForeground(RangBuocGiaoDien.MAU_CHU_DAO);
        khungBieuTuong.add(nhanBieuTuong);
        JPanel boBieuTuong = new JPanel(new GridBagLayout()); boBieuTuong.setOpaque(false); boBieuTuong.add(khungBieuTuong);

        JLabel nhanTieuDeThe = new JLabel(tieuDe); nhanTieuDeThe.setFont(RangBuocGiaoDien.fontThuong(12)); nhanTieuDeThe.setForeground(RangBuocGiaoDien.MAU_CHU_PHU);
        nhanSo.setFont(RangBuocGiaoDien.fontDam(26)); nhanSo.setForeground(RangBuocGiaoDien.MAU_CHU_CHINH);
        JLabel nhanMoTaThe = new JLabel(moTa); nhanMoTaThe.setFont(RangBuocGiaoDien.fontThuong(12)); nhanMoTaThe.setForeground(RangBuocGiaoDien.MAU_CHU_PHU);

        JPanel dongSo = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)); dongSo.setOpaque(false); dongSo.add(nhanSo); dongSo.add(nhanMoTaThe);
        JPanel panelChu = new JPanel(); panelChu.setOpaque(false); panelChu.setLayout(new BoxLayout(panelChu, BoxLayout.Y_AXIS));
        nhanTieuDeThe.setAlignmentX(Component.LEFT_ALIGNMENT); dongSo.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelChu.add(Box.createVerticalGlue()); panelChu.add(nhanTieuDeThe); panelChu.add(dongSo); panelChu.add(Box.createVerticalGlue());

        the.add(boBieuTuong, BorderLayout.WEST); the.add(panelChu, BorderLayout.CENTER);
        return the;
    }

    private void khoiTaoTheBang() {
        panelTheBang = new PanelBoTron(new BorderLayout(), BAN_KINH_THE, RangBuocGiaoDien.MAU_NEN_THE, RangBuocGiaoDien.MAU_DUONG_VIEN);
        panelTheBang.setBorder(new EmptyBorder(1, 1, 1, 1));
        khoiTaoThanhCongCu();
        khoiTaoBang();
        panelTheBang.add(panelCongCu, BorderLayout.NORTH);
        panelTheBang.add(thanhCuonBang, BorderLayout.CENTER);
    }

    private void khoiTaoThanhCongCu() {
        panelCongCu = new JPanel(); panelCongCu.setOpaque(false); panelCongCu.setLayout(new BoxLayout(panelCongCu, BoxLayout.X_AXIS)); panelCongCu.setBorder(new EmptyBorder(16, 20, 16, 20));

        txtTimKiem = new OTimKiemGoiY("Tìm theo mã đơn, thú cưng, bác sĩ...");
        txtTimKiem.setPreferredSize(new Dimension(280, CHIEU_CAO_O_NHAP)); txtTimKiem.setMaximumSize(new Dimension(280, CHIEU_CAO_O_NHAP));

        cboTrangThai = taoOChon(dsTrangThaiLoc, 160);
        cboThoiGian = taoOChon(dsThoiGianLoc, 160);
        nutChonKhoangNgay = taoNutLienKet("Khoảng ngày", RangBuocGiaoDien.MAU_CHU_DAO);

        nutXemChiTiet = taoNutLienKet("Xem chi tiết", RangBuocGiaoDien.MAU_CHU_DAO);
        nutChinhSua = taoNutLienKet("Chỉnh sửa", RangBuocGiaoDien.MAU_CHU_DAO);
        nutXoa = taoNutLienKet("Xóa", RangBuocGiaoDien.MAU_NGUY_HIEM_CHU);
        nutXuatThuoc = taoNutLienKet("Xác nhận xuất thuốc", RangBuocGiaoDien.MAU_THANH_CONG_CHU);

        nutXemChiTiet.setEnabled(false); nutChinhSua.setEnabled(false); nutXoa.setEnabled(false); nutXuatThuoc.setEnabled(false);

        nutXuatDanhSach = new NutBoTron("Xuất danh sách", RangBuocGiaoDien.MAU_NEN_THE, RangBuocGiaoDien.MAU_DONG_RE_CHUOT, RangBuocGiaoDien.MAU_DUONG_VIEN, RangBuocGiaoDien.MAU_CHU_CHINH, 8);
        nutXuatDanhSach.setPreferredSize(new Dimension(140, CHIEU_CAO_O_NHAP)); nutXuatDanhSach.setMaximumSize(new Dimension(140, CHIEU_CAO_O_NHAP));

        panelCongCu.add(txtTimKiem); panelCongCu.add(Box.createHorizontalStrut(12)); panelCongCu.add(cboTrangThai); panelCongCu.add(Box.createHorizontalStrut(12)); panelCongCu.add(cboThoiGian);
        panelCongCu.add(Box.createHorizontalStrut(8)); panelCongCu.add(nutChonKhoangNgay); panelCongCu.add(Box.createHorizontalGlue());

        panelCongCu.add(nutXemChiTiet); panelCongCu.add(Box.createHorizontalStrut(14));
        panelCongCu.add(nutChinhSua); panelCongCu.add(Box.createHorizontalStrut(14));
        panelCongCu.add(nutXuatThuoc); panelCongCu.add(Box.createHorizontalStrut(14));
        panelCongCu.add(nutXoa); panelCongCu.add(Box.createHorizontalStrut(24));
        panelCongCu.add(nutXuatDanhSach);
    }

    private void khoiTaoBang() {
        bangDonThuoc = new TableMau(tieuDeCot, new Object[0][tieuDeCot.length]);
        bangDonThuoc.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        int cotTrangThai = tieuDeCot.length - 1;
        int[] doRongCot = { 100, 120, 80, 150, 140, 100, 160, 130 };
        for (int i = 0; i < doRongCot.length; i++) bangDonThuoc.getColumnModel().getColumn(i).setPreferredWidth(doRongCot[i]);
        bangDonThuoc.getColumnModel().getColumn(cotTrangThai).setCellRenderer(new OTrangThai(bangDonThuoc));
        bangDonThuoc.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) capNhatTrangThaiNutHanhDong(); });
        thanhCuonBang = new JScrollPane(bangDonThuoc);
        thanhCuonBang.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, RangBuocGiaoDien.MAU_DUONG_VIEN));
        thanhCuonBang.getViewport().setBackground(RangBuocGiaoDien.MAU_NEN_THE);
        thanhCuonBang.getVerticalScrollBar().setUnitIncrement(16);
    }

    private void caiDatSuKien() {
        nutKeDonThuoc.addActionListener(e -> moFormDonThuoc(null));
        nutXemChiTiet.addActionListener(e -> xemDongDaChon());
        nutChinhSua.addActionListener(e -> chinhSuaDongDaChon());
        nutXoa.addActionListener(e -> xoaDongDaChon());
        nutXuatDanhSach.addActionListener(e -> xuatDanhSach());
        nutChonKhoangNgay.addActionListener(e -> chonKhoangNgay());
        cboTrangThai.addActionListener(e -> locDuLieu());
        cboThoiGian.addActionListener(e -> locDuLieu());
        nutXuatThuoc.addActionListener(e -> xuatThuocVaTaoHoaDon());

        txtTimKiem.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { locDuLieu(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { locDuLieu(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { locDuLieu(); }
        });
        bangDonThuoc.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && bangDonThuoc.getSelectedRowCount() == 1) xemDongDaChon();
            }
        });
    }

    public void loadDataToTable() {
        try {
            danhSachDonThuoc = service.taiDanhSach();
            locDuLieu();
        } catch (SQLException | RuntimeException e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải dữ liệu: " + e.getMessage(), "Lỗi DB", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void locDuLieu() {
        String time = String.valueOf(cboThoiGian.getSelectedItem());
        if (!"Tùy chỉnh khoảng ngày...".equals(time)) {
            tuNgay = null;
            denNgay = null;
        }
        daLoc = service.loc(danhSachDonThuoc, txtTimKiem.getText(),
                String.valueOf(cboTrangThai.getSelectedItem()), time, tuNgay, denNgay, LocalDate.now());

        capNhatBang();
        capNhatThongKe();
    }

    private void capNhatBang() {
        int tong = daLoc.size();
        DefaultTableModel model = (DefaultTableModel) bangDonThuoc.getModel();
        model.setRowCount(0);

        for (int i = 0; i < tong; i++) {
            DonThuoc_entity don = daLoc.get(i);
            model.addRow(new Object[] { don.getMaDonThuoc(),
                    value(don.getTenThuCung()) + " (" + (don.getMaTC() != null ? don.getMaTC().getMaTC() : "") + ")",
                    don.getMaHSSK() != null ? don.getMaHSSK().getMaHSSK() : "",
                    don.getTenBacSi(), don.getNgayKeDon() == null ? "" : DINH_DANG_NGAY_GIO.format(don.getNgayKeDon()),
                    don.getSoLoaiThuoc(), value(don.getGhiChu()), don.getTrangThai() });
        }
        bangDonThuoc.clearSelection(); capNhatTrangThaiNutHanhDong();
    }

    private void capNhatThongKe() {
        DonThuocService.ThongKe thongKe = service.thongKe(daLoc);
        nhanSoTongDon.setText(String.valueOf(thongKe.tong));
        nhanSoDaCapThuoc.setText(String.valueOf(thongKe.daCap));
        nhanSoChoLayThuoc.setText(String.valueOf(thongKe.choLay));
        nhanTongSoThuoc.setText(String.valueOf(thongKe.loaiThuoc));
    }

    private String value(String text) {
        return text == null ? "" : text;
    }

    private void chonKhoangNgay() {
        JTextField tu = new JTextField(tuNgay == null ? "" : DINH_DANG_NGAY.format(tuNgay));
        JTextField den = new JTextField(denNgay == null ? "" : DINH_DANG_NGAY.format(denNgay));
        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8)); form.add(new JLabel("Từ ngày (dd/MM/yyyy):")); form.add(tu); form.add(new JLabel("Đến ngày (dd/MM/yyyy):")); form.add(den);

        if (JOptionPane.showConfirmDialog(this, form, "Lọc theo khoảng ngày", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        try {
            DonThuocService.KhoangNgay khoang = service.khoangNgay(tu.getText(), den.getText());
            tuNgay = khoang.tuNgay;
            denNgay = khoang.denNgay;
            cboThoiGian.setSelectedItem("Tùy chỉnh khoảng ngày...");
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Ngày nhập không hợp lệ: " + e.getMessage(), "Lỗi", JOptionPane.WARNING_MESSAGE);
        }
    }

    private String layMaDonDaChon() {
        if (bangDonThuoc.getSelectedRowCount() != 1) return null;
        int row = bangDonThuoc.getSelectedRow();
        return row < 0 ? null : String.valueOf(bangDonThuoc.getModel().getValueAt(bangDonThuoc.convertRowIndexToModel(row), 0));
    }

    private void moFormDonThuoc(DonThuoc_entity donHienTai) {
        try {
            DonThuocService.DuLieuForm duLieu = service.taiDuLieuForm();
            List<HoSoSucKhoe_entity> hoSoList = duLieu.hoSo;
            List<Thuoc_entity> thuocList = duLieu.thuoc;
            if (donHienTai != null && donHienTai.getMaHSSK() != null
                    && !hoSoList.contains(donHienTai.getMaHSSK())) {
                hoSoList.add(donHienTai.getMaHSSK());
            }

            JTextField txtMa = new JTextField(donHienTai == null
                    ? service.maTiepTheo() : donHienTai.getMaDonThuoc());
            txtMa.setEditable(false);
            txtMa.setFont(RangBuocGiaoDien.fontThuong(13));

            OTimKiemGoiY txtTimHoSo = new OTimKiemGoiY(
                    "Tìm theo mã hồ sơ, mã/tên thú cưng hoặc chủ nuôi...");
            txtTimHoSo.setPreferredSize(new Dimension(360, CHIEU_CAO_O_NHAP));
            txtTimHoSo.setFont(RangBuocGiaoDien.fontThuong(13));

            DefaultComboBoxModel<HoSoSucKhoe_entity> modelHoSo = new DefaultComboBoxModel<>();
            for (HoSoSucKhoe_entity item : hoSoList) {
                modelHoSo.addElement(item);
            }
            JComboBox<HoSoSucKhoe_entity> cboHoSo = new JComboBox<>(modelHoSo);
            cboHoSo.setFont(RangBuocGiaoDien.fontThuong(13));
            cboHoSo.setMaximumRowCount(8);
            cboHoSo.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object item, int index, boolean selected, boolean focus) {
                    JLabel label = (JLabel) super.getListCellRendererComponent(
                            list, item, index, selected, focus);
                    label.setBorder(new EmptyBorder(8, 10, 8, 10));
                    if (item instanceof HoSoSucKhoe_entity) {
                        HoSoSucKhoe_entity hoSoItem = (HoSoSucKhoe_entity) item;
                        String maTC = hoSoItem.getMaTC() == null ? "" : value(hoSoItem.getMaTC().getMaTC());
                        String tenTC = value(hoSoItem.getTenThuCung());
                        if (tenTC.isEmpty() && hoSoItem.getMaTC() != null)
                            tenTC = value(hoSoItem.getMaTC().getTenTC());
                        label.setText(value(hoSoItem.getMaHSSK()) + " - " + tenTC
                                + (maTC.isEmpty() ? "" : " (" + maTC + ")"));
                    } else {
                        label.setText("-- Chọn hồ sơ khám --");
                    }
                    return label;
                }
            });

            if (donHienTai != null) {
                for (int i = 0; i < cboHoSo.getItemCount(); i++) {
                    if (donHienTai.getMaHSSK() != null
                            && donHienTai.getMaHSSK().getMaHSSK().equals(cboHoSo.getItemAt(i).getMaHSSK())) {
                        cboHoSo.setSelectedIndex(i);
                        break;
                    }
                }
            }

            JLabel lblKetQuaHoSo = new JLabel();
            lblKetQuaHoSo.setFont(RangBuocGiaoDien.fontThuong(12));
            lblKetQuaHoSo.setForeground(RangBuocGiaoDien.MAU_CHU_PHU);
            Runnable locHoSo = () -> {
                HoSoSucKhoe_entity dangChon = (HoSoSucKhoe_entity) cboHoSo.getSelectedItem();
                List<HoSoSucKhoe_entity> ketQua = service.locHoSoTheoThuCung(
                        hoSoList, txtTimHoSo.getText());
                modelHoSo.removeAllElements();
                for (HoSoSucKhoe_entity item : ketQua)
                    modelHoSo.addElement(item);
                if (dangChon != null && ketQua.contains(dangChon)) {
                    cboHoSo.setSelectedItem(dangChon);
                } else if (!ketQua.isEmpty()) {
                    cboHoSo.setSelectedIndex(0);
                } else {
                    cboHoSo.setSelectedItem(null);
                }
                lblKetQuaHoSo.setText(ketQua.isEmpty()
                        ? "Không tìm thấy hồ sơ khám phù hợp."
                        : "Tìm thấy " + ketQua.size() + " hồ sơ khám.");
                lblKetQuaHoSo.setForeground(ketQua.isEmpty()
                        ? RangBuocGiaoDien.MAU_CANH_BAO_DO
                        : RangBuocGiaoDien.MAU_CHU_PHU);
            };
            txtTimHoSo.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                @Override
                public void insertUpdate(javax.swing.event.DocumentEvent e) {
                    locHoSo.run();
                }
                @Override
                public void removeUpdate(javax.swing.event.DocumentEvent e) {
                    locHoSo.run();
                }
                @Override
                public void changedUpdate(javax.swing.event.DocumentEvent e) {
                    locHoSo.run();
                }
            });

            JTextField txtNgay = new JTextField(donHienTai == null
                    ? DINH_DANG_NGAY_GIO.format(LocalDateTime.now().withSecond(0).withNano(0))
                    : DINH_DANG_NGAY_GIO.format(donHienTai.getNgayKeDon()));
            JTextField txtGhiChu = new JTextField(donHienTai == null ? "" : value(donHienTai.getGhiChu()));
            JComboBox<String> cboTrangThaiForm = new JComboBox<>(
                    new String[] { "Chờ lấy thuốc", "Đã cấp thuốc", "Chờ thanh toán", "Hoàn thành", "Đã hủy" });
            cboTrangThaiForm.setFont(RangBuocGiaoDien.fontThuong(13));
            if (donHienTai != null) {
                cboTrangThaiForm.setSelectedItem(donHienTai.getTrangThai());
            } else {
                cboTrangThaiForm.setSelectedItem("Chờ lấy thuốc");
                cboTrangThaiForm.setEnabled(false);
            }

            DefaultTableModel chiTietModel = new DefaultTableModel(
                    new String[] { "Mã thuốc", "Tên thuốc", "Đơn vị", "Số lượng", "Liều lượng" }, 0) {
                @Override
                public boolean isCellEditable(int r, int c) {
                    return false;
                }
            };
            if (donHienTai != null) {
                for (ChiTietDonThuoc_entity item : service.taiChiTiet(donHienTai.getMaDonThuoc())) {
                    chiTietModel.addRow(new Object[] {
                            item.getMaThuoc() != null ? item.getMaThuoc().getMaThuoc() : "",
                            item.getTenThuoc(), item.getDonViTinh(),
                            item.getSoLuong(), item.getLieuLuong()
                    });
                }
            }

            JTable bangChiTiet = new JTable(chiTietModel);
            bangChiTiet.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            bangChiTiet.setRowHeight(34);
            bangChiTiet.getTableHeader().setFont(RangBuocGiaoDien.fontDam(12));
            bangChiTiet.setFont(RangBuocGiaoDien.fontThuong(13));

            NutBoTron nutThemThuoc = new NutBoTron("Thêm thuốc",
                    RangBuocGiaoDien.MAU_CHU_DAO,
                    RangBuocGiaoDien.MAU_CHU_DAO_RE_CHUOT, null, Color.WHITE, 8);
            NutBoTron nutThemThuocMoi = new NutBoTron("Thêm thuốc mới",
                    RangBuocGiaoDien.MAU_NEN_THE,
                    RangBuocGiaoDien.MAU_DONG_RE_CHUOT,
                    RangBuocGiaoDien.MAU_DUONG_VIEN,
                    RangBuocGiaoDien.MAU_CHU_CHINH, 8);
            NutBoTron nutXoaThuoc = new NutBoTron("Xóa",
                    RangBuocGiaoDien.MAU_NEN_THE,
                    RangBuocGiaoDien.MAU_DONG_RE_CHUOT,
                    RangBuocGiaoDien.MAU_DUONG_VIEN,
                    RangBuocGiaoDien.MAU_NGUY_HIEM_CHU, 8);
            for (JButton nut : new JButton[] { nutThemThuoc, nutThemThuocMoi, nutXoaThuoc })
                nut.setPreferredSize(new Dimension(130, 36));
            nutThemThuoc.addActionListener(e -> themChiTietThuoc(chiTietModel, thuocList));
            nutThemThuocMoi.addActionListener(e -> themThuocMoi(thuocList));
            nutXoaThuoc.addActionListener(e -> {
                int r = bangChiTiet.getSelectedRow();
                if (r >= 0) chiTietModel.removeRow(bangChiTiet.convertRowIndexToModel(r));
            });

            JPanel panelNutThuoc = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            panelNutThuoc.setOpaque(false);
            panelNutThuoc.add(nutThemThuoc);
            panelNutThuoc.add(nutThemThuocMoi);
            panelNutThuoc.add(nutXoaThuoc);

            JPanel panelThuoc = new JPanel(new BorderLayout(0, 8));
            panelThuoc.setOpaque(false);
            JScrollPane cuonThuoc = new JScrollPane(bangChiTiet);
            cuonThuoc.setPreferredSize(new Dimension(650, 260));
            cuonThuoc.setBorder(BorderFactory.createLineBorder(
                    RangBuocGiaoDien.MAU_DUONG_VIEN, 1, true));
            panelThuoc.add(cuonThuoc, BorderLayout.CENTER);
            panelThuoc.add(panelNutThuoc, BorderLayout.SOUTH);

            JPanel cardHoSo = taoTheDonThuoc("1  CHỌN HỒ SƠ KHÁM");
            themTruongDonThuoc(cardHoSo, "Tìm kiếm hồ sơ", txtTimHoSo);
            cardHoSo.add(lblKetQuaHoSo);
            cardHoSo.add(Box.createVerticalStrut(8));
            themTruongDonThuoc(cardHoSo, "Hồ sơ khám", cboHoSo);

            JPanel cardThongTin = taoTheDonThuoc("2  THÔNG TIN ĐƠN");
            themTruongDonThuoc(cardThongTin, "Mã đơn thuốc", txtMa);
            themTruongDonThuoc(cardThongTin, "Ngày kê đơn", txtNgay);
            if (donHienTai != null) {
                txtNgay.setEditable(false);
                txtNgay.setEnabled(false);
                txtNgay.setToolTipText("Thời gian kê đơn không được chỉnh sửa.");
                txtNgay.setDisabledTextColor(RangBuocGiaoDien.MAU_CHU_CHINH);
            }
            themTruongDonThuoc(cardThongTin, "Trạng thái", cboTrangThaiForm);
            JTextArea txtGhiChuArea = new JTextArea(
                    donHienTai == null ? "" : value(donHienTai.getGhiChu()), 4, 22);
            txtGhiChuArea.setLineWrap(true);
            txtGhiChuArea.setWrapStyleWord(true);
            txtGhiChuArea.setFont(RangBuocGiaoDien.fontThuong(13));
            JScrollPane cuonGhiChu = new JScrollPane(txtGhiChuArea);
            cuonGhiChu.setBorder(BorderFactory.createLineBorder(
                    RangBuocGiaoDien.MAU_DUONG_VIEN, 1, true));
            themTruongDonThuoc(cardThongTin, "Ghi chú", cuonGhiChu);

            JPanel cardThuoc = taoTheDonThuoc("3  DANH SÁCH THUỐC");
            cardThuoc.add(panelThuoc);

            JPanel noiDung = new JPanel(new GridBagLayout());
            noiDung.setOpaque(false);
            noiDung.setBorder(new EmptyBorder(18, 22, 18, 22));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(0, 7, 0, 7);
            gbc.fill = GridBagConstraints.BOTH;
            gbc.gridy = 0;
            gbc.weighty = 1;
            gbc.gridx = 0;
            gbc.weightx = 0.28;
            noiDung.add(cardHoSo, gbc);
            gbc.gridx = 1;
            gbc.weightx = 0.28;
            noiDung.add(cardThongTin, gbc);
            gbc.gridx = 2;
            gbc.weightx = 0.44;
            noiDung.add(cardThuoc, gbc);

            JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this),
                    donHienTai == null ? "Kê đơn thuốc" : "Cập nhật đơn thuốc",
                    Dialog.ModalityType.APPLICATION_MODAL);
            dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
            dialog.setLayout(new BorderLayout());
            dialog.getContentPane().setBackground(RangBuocGiaoDien.MAU_NEN_TRANG);

            JPanel header = new JPanel();
            header.setOpaque(false);
            header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
            header.setBorder(new EmptyBorder(20, 24, 14, 24));
            JLabel lblTieuDe = new JLabel(donHienTai == null
                    ? "Tạo đơn thuốc mới" : "Cập nhật đơn thuốc");
            lblTieuDe.setFont(RangBuocGiaoDien.fontDam(22));
            lblTieuDe.setForeground(RangBuocGiaoDien.MAU_CHU_CHINH);
            JLabel lblMoTa = new JLabel("Chọn hồ sơ khám, nhập trạng thái và kê danh sách thuốc.");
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
            NutBoTron nutLuu = new NutBoTron("Lưu đơn",
                    RangBuocGiaoDien.MAU_CHU_DAO,
                    RangBuocGiaoDien.MAU_CHU_DAO_RE_CHUOT, null, Color.WHITE, 8);
            nutHuy.setPreferredSize(new Dimension(90, 38));
            nutLuu.setPreferredSize(new Dimension(120, 38));
            nutHuy.addActionListener(e -> dialog.dispose());
            nutLuu.addActionListener(e -> {
                HoSoSucKhoe_entity hs = (HoSoSucKhoe_entity) cboHoSo.getSelectedItem();
                if (hs == null) {
                    lblLoi.setText("Hãy tìm và chọn một hồ sơ khám.");
                    return;
                }
                try {
                    List<ChiTietDonThuoc_entity> chiTiet = new ArrayList<>();
                    for (int i = 0; i < chiTietModel.getRowCount(); i++) {
                        String maThuoc = String.valueOf(chiTietModel.getValueAt(i, 0));
                        Thuoc_entity thuoc = null;
                        for (Thuoc_entity item : thuocList) {
                            if (item.getMaThuoc().equals(maThuoc)) {
                                thuoc = item;
                                break;
                            }
                        }
                        chiTiet.add(service.taoChiTiet(thuoc,
                                String.valueOf(chiTietModel.getValueAt(i, 3)),
                                String.valueOf(chiTietModel.getValueAt(i, 4)),
                                txtMa.getText(), new ArrayList<ChiTietDonThuoc_entity>()));
                    }
                    boolean luuThanhCong = service.luu(new DonThuocService.ThongTinDonThuoc(
                            txtMa.getText(), donHienTai == null, hs, txtNgay.getText(),
                            txtGhiChuArea.getText(),
                            String.valueOf(cboTrangThaiForm.getSelectedItem()), chiTiet));
                    if (!luuThanhCong) {
                        lblLoi.setText("Không thể lưu đơn thuốc.");
                        return;
                    }
                    dialog.dispose();
                    JOptionPane.showMessageDialog(this, "Lưu thành công.");
                    loadDataToTable();
                } catch (IllegalArgumentException ex) {
                    lblLoi.setText(ex.getMessage());
                } catch (SQLException ex) {
                    lblLoi.setText("Lỗi cơ sở dữ liệu: " + ex.getMessage());
                } catch (RuntimeException ex) {
                    lblLoi.setText("Lỗi xử lý đơn thuốc: " + ex.getMessage());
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
            dialog.add(noiDung, BorderLayout.CENTER);
            dialog.add(footer, BorderLayout.SOUTH);
            dialog.getRootPane().setDefaultButton(nutLuu);
            dialog.setResizable(true);
            dialog.setMinimumSize(new Dimension(1120, 680));
            dialog.setSize(1280, 720);
            dialog.setLocationRelativeTo(this);
            locHoSo.run();
            if (donHienTai != null && donHienTai.getMaHSSK() != null) {
                String maHoSo = donHienTai.getMaHSSK().getMaHSSK();
                for (int i = 0; i < cboHoSo.getItemCount(); i++) {
                    HoSoSucKhoe_entity hs = cboHoSo.getItemAt(i);
                    if (hs != null && maHoSo.equals(hs.getMaHSSK())) {
                        cboHoSo.setSelectedIndex(i);
                        break;
                    }
                }
            }
            dialog.setVisible(true);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Dữ liệu không hợp lệ", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel taoTheDonThuoc(String tieuDe) {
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

    private void themTruongDonThuoc(JPanel card, String nhan, JComponent truong) {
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

    private void themThuocMoi(List<Thuoc_entity> thuocList) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this),
                "Thêm thuốc mới", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(RangBuocGiaoDien.MAU_NEN_TRANG);

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(new EmptyBorder(18, 24, 12, 24));
        JLabel lblTieuDe = new JLabel("Thêm thuốc vào danh mục");
        lblTieuDe.setFont(RangBuocGiaoDien.fontDam(20));
        lblTieuDe.setForeground(RangBuocGiaoDien.MAU_CHU_CHINH);
        JLabel lblMoTa = new JLabel("Thông tin thuốc sẽ dùng cho các đơn kê sau này.");
        lblMoTa.setFont(RangBuocGiaoDien.fontThuong(12));
        lblMoTa.setForeground(RangBuocGiaoDien.MAU_CHU_PHU);
        header.add(lblTieuDe);
        header.add(Box.createVerticalStrut(4));
        header.add(lblMoTa);

        JTextField txtTen = new JTextField();
        JTextField txtDonVi = new JTextField("Viên");
        JTextArea txtHuongDan = new JTextArea(4, 28);
        txtHuongDan.setLineWrap(true);
        txtHuongDan.setWrapStyleWord(true);
        for (JComponent component : new JComponent[] { txtTen, txtDonVi, txtHuongDan }) {
            component.setFont(RangBuocGiaoDien.fontThuong(13));
            component.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(RangBuocGiaoDien.MAU_DUONG_VIEN, 1, true),
                    new EmptyBorder(8, 10, 8, 10)));
        }

        JPanel card = taoTheDonThuoc("THÔNG TIN THUỐC");
        themTruongDonThuoc(card, "Tên thuốc *", txtTen);
        themTruongDonThuoc(card, "Đơn vị tính *", txtDonVi);
        JScrollPane cuonHuongDan = new JScrollPane(txtHuongDan);
        cuonHuongDan.setBorder(BorderFactory.createLineBorder(
                RangBuocGiaoDien.MAU_DUONG_VIEN, 1, true));
        themTruongDonThuoc(card, "Hướng dẫn sử dụng", cuonHuongDan);

        JLabel lblLoi = new JLabel(" ");
        lblLoi.setFont(RangBuocGiaoDien.fontThuong(12));
        lblLoi.setForeground(RangBuocGiaoDien.MAU_NGUY_HIEM_CHU);
        NutBoTron nutHuy = new NutBoTron("Hủy", Color.WHITE,
                RangBuocGiaoDien.MAU_DONG_RE_CHUOT,
                RangBuocGiaoDien.MAU_DUONG_VIEN,
                RangBuocGiaoDien.MAU_CHU_CHINH, 8);
        NutBoTron nutLuu = new NutBoTron("Thêm thuốc",
                RangBuocGiaoDien.MAU_CHU_DAO,
                RangBuocGiaoDien.MAU_CHU_DAO_RE_CHUOT, null, Color.WHITE, 8);
        nutHuy.setPreferredSize(new Dimension(90, 38));
        nutLuu.setPreferredSize(new Dimension(130, 38));
        nutHuy.addActionListener(e -> dialog.dispose());
        nutLuu.addActionListener(e -> {
            try {
                Thuoc_entity thuoc = service.themThuoc(
                        txtTen.getText(), txtDonVi.getText(), txtHuongDan.getText());
                thuocList.add(thuoc);
                dialog.dispose();
                JOptionPane.showMessageDialog(this,
                        "Đã thêm thuốc " + thuoc.getMaThuoc() + " - " + thuoc.getTenThuoc() + ".");
            } catch (IllegalArgumentException | SQLException ex) {
                lblLoi.setText(ex.getMessage());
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

        JPanel noiDung = new JPanel(new BorderLayout());
        noiDung.setOpaque(false);
        noiDung.setBorder(new EmptyBorder(8, 22, 8, 22));
        noiDung.add(card, BorderLayout.CENTER);
        dialog.add(header, BorderLayout.NORTH);
        dialog.add(noiDung, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.getRootPane().setDefaultButton(nutLuu);
        dialog.setMinimumSize(new Dimension(560, 520));
        dialog.setSize(620, 560);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void themChiTietThuoc(DefaultTableModel model, List<Thuoc_entity> ds) {
        if (ds.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Chưa có thuốc trong danh mục.",
                    "Không có thuốc", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this),
                "Thêm thuốc vào đơn", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(RangBuocGiaoDien.MAU_NEN_TRANG);

        OTimKiemGoiY txtTimThuoc = new OTimKiemGoiY("Tìm theo mã hoặc tên thuốc...");
        txtTimThuoc.setPreferredSize(new Dimension(380, CHIEU_CAO_O_NHAP));
        JTextField txtSL = new JTextField("1");
        JTextField txtLieu = new JTextField("1");
        DefaultListModel<Thuoc_entity> modelThuoc = new DefaultListModel<>();
        JList<Thuoc_entity> lstThuoc = new JList<>(modelThuoc);
        lstThuoc.setFont(RangBuocGiaoDien.fontThuong(13));
        lstThuoc.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lstThuoc.setFixedCellHeight(42);
        lstThuoc.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object item, int index,
                    boolean selected, boolean focus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, item, index, selected, focus);
                label.setBorder(new EmptyBorder(8, 10, 8, 10));
                if (item instanceof Thuoc_entity) {
                    Thuoc_entity thuoc = (Thuoc_entity) item;
                    label.setText(value(thuoc.getMaThuoc()) + " - " + value(thuoc.getTenThuoc())
                            + " (" + value(thuoc.getDonViTinh()) + ")");
                }
                return label;
            }
        });
        JScrollPane cuonThuoc = new JScrollPane(lstThuoc);
        cuonThuoc.setPreferredSize(new Dimension(380, 220));
        cuonThuoc.setBorder(BorderFactory.createLineBorder(
                RangBuocGiaoDien.MAU_DUONG_VIEN, 1, true));

        JLabel lblKetQua = new JLabel();
        lblKetQua.setFont(RangBuocGiaoDien.fontThuong(12));
        lblKetQua.setForeground(RangBuocGiaoDien.MAU_CHU_PHU);
        Runnable locThuoc = () -> {
            List<Thuoc_entity> ketQua = service.locThuoc(ds, txtTimThuoc.getText());
            modelThuoc.removeAllElements();
            for (Thuoc_entity thuoc : ketQua)
                modelThuoc.addElement(thuoc);
            if (!ketQua.isEmpty())
                lstThuoc.setSelectedIndex(0);
            lblKetQua.setText(ketQua.isEmpty()
                    ? "Không tìm thấy thuốc phù hợp."
                    : "Tìm thấy " + ketQua.size() + " thuốc.");
            lblKetQua.setForeground(ketQua.isEmpty()
                    ? RangBuocGiaoDien.MAU_CANH_BAO_DO
                    : RangBuocGiaoDien.MAU_CHU_PHU);
        };
        txtTimThuoc.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { locThuoc.run(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { locThuoc.run(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { locThuoc.run(); }
        });

        JPanel card = taoTheDonThuoc("CHỌN THUỐC");
        themTruongDonThuoc(card, "Tìm kiếm mã hoặc tên thuốc", txtTimThuoc);
        card.add(lblKetQua);
        card.add(Box.createVerticalStrut(8));
        JLabel lblDanhSachThuoc = new JLabel("Thuốc");
        lblDanhSachThuoc.setFont(RangBuocGiaoDien.fontDam(12));
        lblDanhSachThuoc.setForeground(RangBuocGiaoDien.MAU_CHU_PHU);
        card.add(lblDanhSachThuoc);
        card.add(Box.createVerticalStrut(6));
        cuonThuoc.setAlignmentX(Component.LEFT_ALIGNMENT);
        cuonThuoc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));
        card.add(cuonThuoc);
        card.add(Box.createVerticalStrut(12));
        themTruongDonThuoc(card, "Số lượng", txtSL);
        themTruongDonThuoc(card, "Liều lượng", txtLieu);

        JLabel lblLoi = new JLabel(" ");
        lblLoi.setFont(RangBuocGiaoDien.fontThuong(12));
        lblLoi.setForeground(RangBuocGiaoDien.MAU_NGUY_HIEM_CHU);
        NutBoTron nutHuy = new NutBoTron("Hủy", Color.WHITE,
                RangBuocGiaoDien.MAU_DONG_RE_CHUOT,
                RangBuocGiaoDien.MAU_DUONG_VIEN,
                RangBuocGiaoDien.MAU_CHU_CHINH, 8);
        NutBoTron nutThem = new NutBoTron("Thêm vào đơn",
                RangBuocGiaoDien.MAU_CHU_DAO,
                RangBuocGiaoDien.MAU_CHU_DAO_RE_CHUOT, null, Color.WHITE, 8);
        nutHuy.setPreferredSize(new Dimension(90, 38));
        nutThem.setPreferredSize(new Dimension(150, 38));
        nutHuy.addActionListener(e -> dialog.dispose());
        nutThem.addActionListener(e -> {
            try {
                Thuoc_entity thuoc = lstThuoc.getSelectedValue();
                if (thuoc == null) {
                    lblLoi.setText("Hãy tìm và chọn một thuốc.");
                    return;
                }
                List<ChiTietDonThuoc_entity> dangCo = new ArrayList<>();
                for (int i = 0; i < model.getRowCount(); i++) {
                    String maThuoc = String.valueOf(model.getValueAt(i, 0));
                    for (Thuoc_entity item : ds) {
                        if (item.getMaThuoc().equals(maThuoc)) {
                            dangCo.add(service.taoChiTiet(item,
                                    String.valueOf(model.getValueAt(i, 3)),
                                    String.valueOf(model.getValueAt(i, 4)),
                                    "", new ArrayList<ChiTietDonThuoc_entity>()));
                            break;
                        }
                    }
                }
                ChiTietDonThuoc_entity chiTiet = service.taoChiTiet(
                        thuoc, txtSL.getText(), txtLieu.getText(), "", dangCo);
                model.addRow(new Object[] {
                        thuoc.getMaThuoc(), thuoc.getTenThuoc(), thuoc.getDonViTinh(),
                        chiTiet.getSoLuong(), chiTiet.getLieuLuong()
                });
                dialog.dispose();
            } catch (IllegalArgumentException ex) {
                lblLoi.setText(ex.getMessage());
            }
        });

        JPanel nutBam = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        nutBam.setOpaque(false);
        nutBam.add(nutHuy);
        nutBam.add(nutThem);
        JPanel footer = new JPanel(new BorderLayout(12, 0));
        footer.setBackground(Color.WHITE);
        footer.setBorder(new EmptyBorder(12, 24, 18, 24));
        footer.add(lblLoi, BorderLayout.CENTER);
        footer.add(nutBam, BorderLayout.EAST);

        JPanel noiDung = new JPanel(new BorderLayout());
        noiDung.setOpaque(false);
        noiDung.setBorder(new EmptyBorder(8, 22, 8, 22));
        noiDung.add(card, BorderLayout.CENTER);
        dialog.add(noiDung, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.getRootPane().setDefaultButton(nutThem);
        dialog.setMinimumSize(new Dimension(560, 620));
        dialog.setSize(620, 660);
        dialog.setLocationRelativeTo(this);
        locThuoc.run();
        dialog.setVisible(true);
    }

    private void capNhatTrangThaiNutHanhDong() {
        boolean ch = bangDonThuoc.getSelectedRowCount() == 1;
        nutXemChiTiet.setEnabled(ch); nutChinhSua.setEnabled(ch); nutXoa.setEnabled(ch);

        if (ch) {
            int row = bangDonThuoc.getSelectedRow();
            String trangThai = String.valueOf(bangDonThuoc.getModel().getValueAt(row, 7));
            nutXuatThuoc.setEnabled(trangThai.equals("Chờ lấy thuốc"));
        } else {
            nutXuatThuoc.setEnabled(false);
        }
    }

    private void xemDongDaChon() {
        String ma = layMaDonDaChon(); if (ma == null) return;
        try {
            DonThuoc_entity don = service.timTheoMa(ma); if (don == null) return;
            DefaultTableModel model = new DefaultTableModel(new String[] { "Mã thuốc", "Tên thuốc", "Đơn vị", "Số lượng", "Liều lượng" }, 0);
            for (ChiTietDonThuoc_entity item : service.taiChiTietDon(ma)) model.addRow(new Object[] { item.getMaThuoc() != null ? item.getMaThuoc().getMaThuoc() : "", item.getTenThuoc(), item.getDonViTinh(), item.getSoLuong(), item.getLieuLuong() });
            JPanel panel = new JPanel(new BorderLayout(0, 8)); panel.add(new JLabel("Đơn " + don.getMaDonThuoc() + " | " + value(don.getTenThuCung()) + " | " + don.getTrangThai()), BorderLayout.NORTH); panel.add(new JScrollPane(new JTable(model)), BorderLayout.CENTER); panel.setPreferredSize(new Dimension(620, 280));
            JOptionPane.showMessageDialog(this, panel, "Chi tiết", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException | RuntimeException e) { JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE); }
    }

    private void chinhSuaDongDaChon() {
        String ma = layMaDonDaChon(); if (ma == null) return;
        try {
            DonThuoc_entity don = service.timTheoMa(ma); if (don != null) moFormDonThuoc(don);
        } catch (SQLException | RuntimeException e) { JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE); }
    }

    private void xoaDongDaChon() {
        String ma = layMaDonDaChon(); if (ma == null) return;
        if (JOptionPane.showConfirmDialog(this, "Xóa đơn thuốc \"" + ma + "\"?", "Xác nhận", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION) {
            try {
                if (service.xoa(ma)) { JOptionPane.showMessageDialog(this, "Đã xóa."); loadDataToTable(); }
                else JOptionPane.showMessageDialog(this, "Lỗi xóa.", "Lỗi", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException | RuntimeException e) { JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE); }
        }
    }

    private void xuatThuocVaTaoHoaDon() {
        String maDon = layMaDonDaChon();
        if (maDon == null) return;
        int confirm = JOptionPane.showConfirmDialog(this,
                "Xác nhận xuất thuốc cho đơn \"" + maDon + "\"?\nThao tác này sẽ đổi trạng thái thành 'Hoàn thành' và tự động tạo 1 Hóa Đơn có thú cưng và chi tiết tiền thuốc.",
                "Xác nhận xuất thuốc", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            entity.NhanVien_entity nhanVien = LapHoaDon_gui.layNhanVienDangNhapHienTai();
            DonThuocService.KetQuaXuatThuoc ketQua = service.xuatVaTaoHoaDon(maDon, nhanVien);
            java.text.DecimalFormat dinhDangTien = new java.text.DecimalFormat("#,##0 ₫");
            JOptionPane.showMessageDialog(this,
                    "Đã xuất đơn thuốc thành công!\nHóa đơn [" + ketQua.maHoaDon
                            + "] đã được tạo tự động cho thú cưng " + ketQua.tenThuCung
                            + ".\nTổng tiền thuốc: " + dinhDangTien.format(ketQua.tongTien),
                    "Thành công", JOptionPane.INFORMATION_MESSAGE);
            loadDataToTable();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Không thể xuất thuốc", JOptionPane.WARNING_MESSAGE);
        } catch (java.sql.SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi quá trình xuất thuốc: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xuatDanhSach() {
        JFileChooser chooser = new JFileChooser(); chooser.setSelectedFile(new java.io.File("don-thuoc.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        java.io.File file = chooser.getSelectedFile(); if (!file.getName().toLowerCase().endsWith(".csv")) file = new java.io.File(file.getParentFile(), file.getName() + ".csv");
        try {
            service.xuatDanhSach(file, daLoc);
            JOptionPane.showMessageDialog(this, "Xuất thành công.");
        } catch (IOException e) { JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE); }
    }

    private JComboBox<String> taoOChon(String[] ds, int rong) { JComboBox<String> o = new JComboBox<>(ds); o.setFont(RangBuocGiaoDien.fontThuong(13)); o.setBackground(RangBuocGiaoDien.MAU_NEN_THE); o.setPreferredSize(new Dimension(rong, CHIEU_CAO_O_NHAP)); return o; }
    private JButton taoNutLienKet(String chu, Color mau) { JButton nut = new JButton(chu); nut.setFont(RangBuocGiaoDien.fontThuong(12)); nut.setForeground(mau); nut.setContentAreaFilled(false); nut.setBorderPainted(false); nut.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); return nut; }
    private static class OTrangThai extends JPanel implements TableCellRenderer {
        private final JTable bang; private String chu = ""; private Color mauNen = RangBuocGiaoDien.MAU_TRUNG_TINH_NEN, mauChu = RangBuocGiaoDien.MAU_TRUNG_TINH_CHU;
        OTrangThai(JTable bang) { this.bang = bang; }
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            chu = v == null ? "" : v.toString();
            if (chu.equals("Chờ lấy thuốc") || chu.equals("Chờ thanh toán")) { mauNen = RangBuocGiaoDien.MAU_CANH_BAO_NEN; mauChu = RangBuocGiaoDien.MAU_CANH_BAO_CHU; }
            else if (chu.equals("Đã cấp thuốc") || chu.equals("Hoàn thành")) { mauNen = RangBuocGiaoDien.MAU_THONG_TIN_NEN; mauChu = RangBuocGiaoDien.MAU_THONG_TIN_CHU; }
            else if (chu.equals("Đã hủy")) { mauNen = RangBuocGiaoDien.MAU_NGUY_HIEM_NEN; mauChu = RangBuocGiaoDien.MAU_NGUY_HIEM_CHU; }
            setBackground(s ? bang.getSelectionBackground() : (r % 2 == 0 ? Color.WHITE : RangBuocGiaoDien.MAU_TIEU_DE_BANG)); return this;
        }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g); Graphics2D g2 = (Graphics2D) g.create(); RangBuocGiaoDien.batKhuRangCua(g2);
            g2.setFont(RangBuocGiaoDien.fontDam(12)); FontMetrics fm = g2.getFontMetrics();
            int h = 24, w = fm.stringWidth(chu) + 28, x = 12, y = (getHeight() - h) / 2;
            g2.setColor(mauNen); g2.fillRoundRect(x, y, w, h, h, h); g2.setColor(mauChu); g2.fillOval(x + 9, y + h / 2 - 3, 6, 6);
            g2.drawString(chu, x + 20, y + (h - fm.getHeight()) / 2 + fm.getAscent()); g2.dispose();
        }
    }
}