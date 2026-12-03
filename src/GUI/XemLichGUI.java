package GUI;

import GUI.TableMau;
import GUI.RangBuocGiaoDien;
import Service.XemLichService;
import entity.DichVu_entity;
import entity.LichHen_entity;
import entity.NhanVien_entity;
import entity.BacSi_entity;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.geom.RoundRectangle2D;
import java.awt.print.PrinterException;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.SwingConstants;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;
import javax.swing.JFileChooser;
import javax.swing.JTextField;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

public class XemLichGUI extends JPanel {

    private static final int BAN_KINH_THE = 12;
    private static final int BAN_KINH_O = 8;
    private static final int CHIEU_CAO_O = 38;
    private static final int LE_TRANG = 20;
    private static final int KHOANG_CACH = 16;

    private static final int COT_THOI_GIAN = 0;
    private static final int COT_TRANG_THAI = 5;

    private static final String[] TIEU_DE_BANG = {
            "Thời gian", "Tên thú cưng", "Chủ nuôi", "Người phụ trách", "Nội dung khám", "Trạng thái"
    };
    private static final int[] DO_RONG_COT = { 170, 150, 215, 190, 300, 165 };

    private static final String[] DANH_SACH_NHAN_VIEN = { "Nhân viên: Tất cả" };
    private static final String[] DANH_SACH_TRANG_THAI = {
            "Trạng thái: Tất cả", "Chờ khám", "Đang khám", "Đã khám", "Đã hủy"
    };
    private static final DateTimeFormatter DINH_DANG_NGAY_GIO = DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm");
    private static final DateTimeFormatter DINH_DANG_NGAY = DateTimeFormatter.ofPattern("dd/MM/uuuu");
    private final XemLichService service = new XemLichService();
    private List<LichHen_entity> danhSachLichHen = new ArrayList<>();
    private List<LichHen_entity> danhSachDangHienThi = new ArrayList<>();
    private LocalDate tuNgay;
    private LocalDate denNgay;

    private JPanel panelPhanTren;
    private JPanel panelDauTrang;
    private JLabel nhanDuongDan;
    private JLabel nhanTieuDe;
    private NutBo nutTaoLichKham;

    private JPanel panelThongKe;
    private TheThongKe theLichHomNay;
    private TheThongKe theChoKham;
    private TheThongKe theDangKham;
    private TheThongKe theDaKhamDaHuy;

    private TheBoGoc theDanhSach;

    private JPanel panelThanhCongCu;
    private JTextField txtTimKiem;
    private ComboHienDai cboBacSi;
    private ComboHienDai cboTrangThai;
    private ComboHienDai cboKhoangThoiGian;
    private String khoangThoiGianDangChon = "Thời gian: Tháng này";

    private NutBo nutXemChiTiet;
    private NutBo nutXacNhan;
    private NutBo nutSuaLich;
    private NutBo nutHuyLich;
    private NutBo nutXuatDanhSach;

    private TableMau bangLichKham;
    private JScrollPane khungCuonBang;

    public XemLichGUI() {
        tuNgay = LocalDate.now().withDayOfMonth(1);
        denNgay = tuNgay.withDayOfMonth(tuNgay.lengthOfMonth());
        khoiTaoGiaoDien();
        caiDatSuKien();
        apDungThangHienTai();
        loadDataToTable();
    }

    //Hàm gốc định hình toàn bộ khung màn hình chính
    private void khoiTaoGiaoDien() {
        setLayout(new BorderLayout(0, KHOANG_CACH));
        setBackground(RangBuocGiaoDien.MAU_NEN_TRANG);
        setBorder(BorderFactory.createEmptyBorder(16, LE_TRANG, 20, LE_TRANG));

        panelPhanTren = new JPanel(new BorderLayout(0, KHOANG_CACH));
        panelPhanTren.setOpaque(false);
        panelPhanTren.add(taoPhanDauTrang(), BorderLayout.NORTH);
        panelPhanTren.add(taoHangThongKe(), BorderLayout.CENTER);
        add(panelPhanTren, BorderLayout.NORTH);

        add(taoTheDanhSach(), BorderLayout.CENTER);
    }

    //Tạo dòng chữ "Lịch khám sức khỏe" và đặt nút bấm "Tạo lịch khám" ở góc phải.
    private JPanel taoPhanDauTrang() {
        panelDauTrang = new JPanel(new BorderLayout(0, 8));
        panelDauTrang.setOpaque(false);

        nhanDuongDan = new JLabel("Lịch hẹn / Lịch khám sức khỏe");
        nhanDuongDan.setFont(RangBuocGiaoDien.fontThuong(12));
        nhanDuongDan.setForeground(RangBuocGiaoDien.MAU_CHU_PHU);

        nhanTieuDe = new JLabel("Lịch khám sức khỏe");
        nhanTieuDe.setFont(RangBuocGiaoDien.fontDam(26));
        nhanTieuDe.setForeground(RangBuocGiaoDien.MAU_CHU_CHINH);

        JPanel khoiTieuDe = new JPanel(new BorderLayout(0, 2));
        khoiTieuDe.setOpaque(false);
        khoiTieuDe.add(nhanTieuDe, BorderLayout.NORTH);

        nutTaoLichKham = new NutBo("Tạo lịch khám", NutBo.KIEU_CHINH);
        nutTaoLichKham.setFont(RangBuocGiaoDien.fontDam(13));
        nutTaoLichKham.setPreferredSize(new Dimension(135, 40));

        nutXuatDanhSach = new NutBo("Xuất danh sách", NutBo.KIEU_VIEN);
        nutXuatDanhSach.setPreferredSize(new Dimension(140, 40));

        JPanel khoiNut = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        khoiNut.setOpaque(false);
        khoiNut.add(nutXuatDanhSach);
        khoiNut.add(nutTaoLichKham);

        JPanel hangTieuDe = new JPanel(new BorderLayout());
        hangTieuDe.setOpaque(false);
        hangTieuDe.add(khoiTieuDe, BorderLayout.WEST);
        hangTieuDe.add(khoiNut, BorderLayout.EAST);

        panelDauTrang.add(nhanDuongDan, BorderLayout.NORTH);
        panelDauTrang.add(hangTieuDe, BorderLayout.CENTER);
        return panelDauTrang;
    }

    //Dựng 4 thẻ hiển thị con số nằm ngang (Lịch hôm nay, Chờ khám, Đang khám, Đã khám/Hủy).
    private JPanel taoHangThongKe() {
        panelThongKe = new JPanel(new GridLayout(1, 4, KHOANG_CACH, 0));
        panelThongKe.setOpaque(false);

        theLichHomNay = new TheThongKe(null, "Lịch khám hôm nay", "0",
                "Ngày " + DINH_DANG_NGAY.format(LocalDate.now()));
        theChoKham = new TheThongKe(null, "Chờ khám", "0", "Chưa tiếp nhận");
        theDangKham = new TheThongKe(null, "Đang khám", "0", "Đang xử lý");
        theDaKhamDaHuy = new TheThongKe(null, "Đã khám / đã hủy", "0 / 0", "Trong hôm nay");

        panelThongKe.add(theLichHomNay);
        panelThongKe.add(theChoKham);
        panelThongKe.add(theDangKham);
        panelThongKe.add(theDaKhamDaHuy);
        return panelThongKe;
    }

    //Dựng một khung bo tròn lớn để bao bọc thanh công cụ và bảng danh sách bên trong
    private TheBoGoc taoTheDanhSach() {
        theDanhSach = new TheBoGoc(BAN_KINH_THE, RangBuocGiaoDien.MAU_NEN_THE, RangBuocGiaoDien.MAU_DUONG_VIEN);
        theDanhSach.add(taoThanhCongCu(), BorderLayout.NORTH);
        theDanhSach.add(taoBang(), BorderLayout.CENTER);
        return theDanhSach;
    }
    
    //Thiết kế tìm kiếm, bộ lọc thời gian và cụm nút thao tác của bảng lịch hẹn.
    private JPanel taoThanhCongCu() {
        panelThanhCongCu = new JPanel(new BorderLayout());
        panelThanhCongCu.setOpaque(false);
        panelThanhCongCu.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        cboBacSi = new ComboHienDai(DANH_SACH_NHAN_VIEN, 240, CHIEU_CAO_O);
        cboTrangThai = new ComboHienDai(DANH_SACH_TRANG_THAI, 230, CHIEU_CAO_O);
        cboKhoangThoiGian = new ComboHienDai(new String[] {
                "Thời gian: Tháng này", "Hôm nay", "7 ngày tới", "Tùy chỉnh...", "Tất cả thời gian"
        }, 190, CHIEU_CAO_O);
        txtTimKiem = new HoSoThuCungGUI.OTimKiemGoiY(
                "Tìm SĐT, khách hàng, thú cưng, nhân viên hoặc bác sĩ...");
        txtTimKiem.setToolTipText("Tìm theo số điện thoại, tên khách hàng/thú cưng hoặc người phụ trách");
        txtTimKiem.setPreferredSize(new Dimension(360, CHIEU_CAO_O));
        txtTimKiem.setMinimumSize(new Dimension(220, CHIEU_CAO_O));

        JPanel hangTimKiem = new JPanel(new BorderLayout(12, 0));
        hangTimKiem.setOpaque(false);
        hangTimKiem.add(txtTimKiem, BorderLayout.CENTER);
        hangTimKiem.add(cboKhoangThoiGian, BorderLayout.EAST);

        JPanel nhomBoLoc = new JPanel();
        nhomBoLoc.setOpaque(false);
        nhomBoLoc.setLayout(new BoxLayout(nhomBoLoc, BoxLayout.X_AXIS));
        nhomBoLoc.add(cboBacSi);
        nhomBoLoc.add(Box.createHorizontalStrut(12));
        nhomBoLoc.add(cboTrangThai);

        nutXemChiTiet = new NutBo("Xem chi tiết", NutBo.KIEU_VIEN);
        nutXacNhan = new NutBo("Xác nhận", NutBo.KIEU_VIEN);
        nutSuaLich = new NutBo("Sửa lịch", NutBo.KIEU_VIEN);
        nutHuyLich = new NutBo("Hủy lịch", NutBo.KIEU_VIEN);
        nutXemChiTiet.setPreferredSize(new Dimension(112, 34));
        nutXacNhan.setPreferredSize(new Dimension(132, 34));
        nutSuaLich.setPreferredSize(new Dimension(92, 34));
        nutHuyLich.setPreferredSize(new Dimension(92, 34));
        nutXemChiTiet.setEnabled(false);
        nutXacNhan.setEnabled(false);
        nutSuaLich.setEnabled(false);
        nutHuyLich.setEnabled(false);
        nutXemChiTiet.addActionListener(e -> xemChiTietLich());
        nutXacNhan.addActionListener(e -> chuyenTrangThaiLich(layLichHenDaChon(), this));
        nutSuaLich.addActionListener(e -> suaLich());
        nutHuyLich.addActionListener(e -> huyLich());


        JPanel nhomThaoTac = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        nhomThaoTac.setOpaque(false);
        nhomThaoTac.add(nutXemChiTiet);
        nhomThaoTac.add(nutXacNhan);
        nhomThaoTac.add(nutSuaLich);
        nhomThaoTac.add(nutHuyLich);
        nhomThaoTac.add(nutXuatDanhSach);

        JPanel khoiPhai = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        khoiPhai.setOpaque(false);
        khoiPhai.add(nhomThaoTac);

        JPanel hangDieuKhien = new JPanel(new BorderLayout(12, 0));
        hangDieuKhien.setOpaque(false);
        hangDieuKhien.add(nhomBoLoc, BorderLayout.WEST);
        hangDieuKhien.add(khoiPhai, BorderLayout.EAST);

        JPanel noiDung = new JPanel(new GridLayout(2, 1, 0, 12));
        noiDung.setOpaque(false);
        noiDung.add(hangTimKiem);
        noiDung.add(hangDieuKhien);
        panelThanhCongCu.add(noiDung, BorderLayout.CENTER);
        return panelThanhCongCu;
    }

    //Khai báo các cột cho bảng lịch khám, căn chỉnh chiều rộng và gắn màu cho tiêu đề cột.
    private JScrollPane taoBang() {
        bangLichKham = new TableMau(TIEU_DE_BANG, new Object[0][TIEU_DE_BANG.length]);
        bangLichKham.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        bangLichKham.getTableHeader().setDefaultRenderer(new RendererTieuDe());
        bangLichKham.getTableHeader().setPreferredSize(new Dimension(0, 42));
        bangLichKham.setIntercellSpacing(new Dimension(0, 1));

        for (int i = 0; i < DO_RONG_COT.length; i++) {
            bangLichKham.getColumnModel().getColumn(i).setPreferredWidth(DO_RONG_COT[i]);
        }
        bangLichKham.getColumnModel().getColumn(COT_THOI_GIAN)
                .setCellRenderer(new RendererVanBanMau(RangBuocGiaoDien.MAU_LIEN_KET));
        bangLichKham.getColumnModel().getColumn(COT_TRANG_THAI)
                .setCellRenderer(new RendererTrangThai());
        bangLichKham.setRowSelectionAllowed(true);
        bangLichKham.setColumnSelectionAllowed(false);
        bangLichKham.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                capNhatNutThaoTac();
            }
        });

        khungCuonBang = new JScrollPane(bangLichKham);
        khungCuonBang.setBorder(null);
        khungCuonBang.getViewport().setBackground(RangBuocGiaoDien.MAU_NEN_THE);
        khungCuonBang.getVerticalScrollBar().setUnitIncrement(16);
        return khungCuonBang;
    }

    //Cập nhật trạng thái và nhãn nút thao tác theo lịch đang chọn.
    private void capNhatNutThaoTac() {
        boolean chonMot = bangLichKham != null && bangLichKham.getSelectedRowCount() == 1;
        LichHen_entity lich = chonMot ? layLichHenDaChon() : null;
        if (nutXemChiTiet != null)
            nutXemChiTiet.setEnabled(chonMot);
        if (nutXacNhan != null) {
            String trangThaiHienTai = lich == null ? null : lich.getTrangThai();
            String trangThaiTiepTheo = XemLichService.trangThaiTiepTheo(trangThaiHienTai);
            nutXacNhan.setText("Chờ khám".equalsIgnoreCase(trangThaiHienTai)
                    ? "Tiếp nhận khám"
                    : "Đang khám".equalsIgnoreCase(trangThaiHienTai) ? "Hoàn tất khám" : "Xác nhận");
            nutXacNhan.setEnabled(trangThaiTiepTheo != null);
        }
        if (nutSuaLich != null)
            nutSuaLich.setEnabled(chonMot);
        if (nutHuyLich != null)
            nutHuyLich.setEnabled(chonMot);
    }

    //Trung tâm gắn Listener (hành động) cho các nút bấm, combobox và thao tác double-click chuột.
    private void caiDatSuKien() {
        nutTaoLichKham.addActionListener(e -> moFormDatLich());
        nutXuatDanhSach.addActionListener(e -> xuatDanhSach());
        cboBacSi.addActionListener(e -> locDuLieu());
        cboTrangThai.addActionListener(e -> locDuLieu());
        cboKhoangThoiGian.addActionListener(e -> apDungBoLocThoiGian());
        txtTimKiem.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                locDuLieu();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                locDuLieu();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                locDuLieu();
            }
        });
        bangLichKham.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && bangLichKham.getSelectedRowCount() == 1) {
                    xemChiTietLich();
                }
            }
        });
    }

    //Gọi Service để lấy toàn bộ dữ liệu lịch hẹn và danh sách nhân viên từ cơ sở dữ liệu lên.
    public void loadDataToTable() {
        try {
            XemLichService.DuLieuManHinh duLieu = service.taiDuLieu();
            danhSachLichHen = duLieu.lichHen;
            List<NhanVien_entity> nhanVien = duLieu.nhanVien;
            Object selected = cboBacSi.getSelectedItem();
            cboBacSi.removeAllItems();
            cboBacSi.addItem("Nhân viên: Tất cả");
            for (NhanVien_entity item : nhanVien) {
                cboBacSi.addItem(item.getHoTen() + " (" + item.getMaNhanVien() + ")");
            }
            for (BacSi_entity item : duLieu.bacSi) {
                cboBacSi.addItem(item.getHoTen() + " (" + item.getMaBacSi() + ")");
            }
            if (selected != null && !selected.toString().startsWith("Nhân viên:")) {
                cboBacSi.setSelectedItem(selected);
            } else {
                cboBacSi.setSelectedIndex(0);
            }
            locDuLieu();
            capNhatThongKeTuDuLieu();
        } catch (SQLException | RuntimeException e) {
            JOptionPane.showMessageDialog(this, "Không thể tải lịch hẹn: " + e.getMessage(),
                    "Lỗi tải dữ liệu", JOptionPane.ERROR_MESSAGE);
        }
    }

    //Lọc lại bảng danh sách lịch hẹn mỗi khi người dùng thay đổi ngày, đổi nhân viên hoặc đổi trạng thái.
    private void locDuLieu() {
        if (bangLichKham == null)
            return;
        List<LichHen_entity> ketQua = service.loc(danhSachLichHen,
                String.valueOf(cboBacSi.getSelectedItem()),
                String.valueOf(cboTrangThai.getSelectedItem()), tuNgay, denNgay, txtTimKiem.getText());
        DefaultTableModel model = (DefaultTableModel) bangLichKham.getModel();
        model.setRowCount(0);
        danhSachDangHienThi = ketQua;
        for (LichHen_entity lich : danhSachDangHienThi) {
            String tenNguoiPhuTrach = lich.getNhanVien() != null
                    ? lich.getNhanVien().getHoTen()
                    : lich.getBacSi() != null ? lich.getBacSi().getHoTen() : "";
            String trangThai = lich.getTrangThai() == null ? "" : lich.getTrangThai();
            model.addRow(new Object[] {
                    lich.getNgayGio() == null ? "" : DINH_DANG_NGAY_GIO.format(lich.getNgayGio()),
                    lich.getThuCung() == null ? "" : lich.getThuCung().getTenTC(),
                    lich.getKhachHang() == null ? "" : lich.getKhachHang().getHoTen(),
                    tenNguoiPhuTrach, lich.getLyDo(), trangThai
            });
        }
        bangLichKham.clearSelection();
        capNhatNutThaoTac();
    }

    //Đếm và tính toán lại các con số (tổng, chờ khám, đang khám...) của ngày hôm nay để đưa lên 4 thẻ thống kê.
    private void capNhatThongKeTuDuLieu() {
        LocalDate homNay = LocalDate.now();
        XemLichService.ThongKe thongKe = service.thongKeHomNay(danhSachLichHen, homNay);
        capNhatThongKe(DINH_DANG_NGAY.format(homNay), thongKe.tong, thongKe.choKham,
                thongKe.dangKham, thongKe.daKham, thongKe.daHuy);
    }

    private void apDungThangHienTai() {
        LocalDate homNay = LocalDate.now();
        tuNgay = homNay.withDayOfMonth(1);
        denNgay = homNay.withDayOfMonth(homNay.lengthOfMonth());
        khoangThoiGianDangChon = "Thời gian: Tháng này";
        locDuLieu();
    }

    private void apDungBoLocThoiGian() {
        String luaChon = String.valueOf(cboKhoangThoiGian.getSelectedItem());
        LocalDate homNay = LocalDate.now();
        if ("Hôm nay".equals(luaChon)) {
            tuNgay = homNay;
            denNgay = homNay;
        } else if ("7 ngày tới".equals(luaChon)) {
            tuNgay = homNay;
            denNgay = homNay.plusDays(6);
        } else if ("Tất cả thời gian".equals(luaChon)) {
            tuNgay = null;
            denNgay = null;
        } else if ("Tùy chỉnh...".equals(luaChon)) {
            if (!chonKhoangNgayTuyChon()) {
                cboKhoangThoiGian.setSelectedItem(khoangThoiGianDangChon);
                return;
            }
        } else {
            tuNgay = homNay.withDayOfMonth(1);
            denNgay = homNay.withDayOfMonth(homNay.lengthOfMonth());
        }
        khoangThoiGianDangChon = luaChon;
        locDuLieu();
    }

    private boolean chonKhoangNgayTuyChon() {
        LocalDate ngayBatDau = tuNgay == null ? LocalDate.now() : tuNgay;
        LocalDate ngayKetThuc = denNgay == null ? ngayBatDau : denNgay;
        JSpinner spTuNgay = taoSpinnerNgay(ngayBatDau);
        JSpinner spDenNgay = taoSpinnerNgay(ngayKetThuc);

        JPanel form = new JPanel(new GridLayout(2, 2, 10, 10));
        form.add(new JLabel("Từ ngày:"));
        form.add(spTuNgay);
        form.add(new JLabel("Đến ngày:"));
        form.add(spDenNgay);
        if (JOptionPane.showConfirmDialog(this, form, "Lọc theo khoảng thời gian",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return false;
        }

        LocalDate tu = layNgay(spTuNgay);
        LocalDate den = layNgay(spDenNgay);
        if (tu.isAfter(den)) {
            JOptionPane.showMessageDialog(this, "Ngày bắt đầu không được sau ngày kết thúc.",
                    "Khoảng thời gian không hợp lệ", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        tuNgay = tu;
        denNgay = den;
        return true;
    }

    private JSpinner taoSpinnerNgay(LocalDate ngay) {
        Date giaTri = Date.from(ngay.atStartOfDay(ZoneId.systemDefault()).toInstant());
        JSpinner spinner = new JSpinner(new SpinnerDateModel(
                giaTri, null, null, java.util.Calendar.DAY_OF_MONTH));
        JSpinner.DateEditor editor = new JSpinner.DateEditor(spinner, "dd/MM/yyyy");
        spinner.setEditor(editor);
        editor.getTextField().setFont(RangBuocGiaoDien.fontThuong(13));
        return spinner;
    }

    private LocalDate layNgay(JSpinner spinner) {
        Date giaTri = (Date) spinner.getValue();
        return giaTri.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private static void themTruongSuaLich(JPanel form, GridBagConstraints gbc, int hang,
            String nhan, JComponent truong) {
        JLabel label = new JLabel(nhan);
        themTruongSuaLich(form, gbc, hang, label, truong);
    }

    private static void themTruongSuaLich(JPanel form, GridBagConstraints gbc, int hang,
            JLabel label, JComponent truong) {
        gbc.gridy = hang;
        gbc.gridx = 0;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        label.setFont(RangBuocGiaoDien.fontDam(12));
        label.setForeground(RangBuocGiaoDien.MAU_CHU_CHINH);
        form.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        truong.setPreferredSize(new Dimension(340,
                truong instanceof JScrollPane ? 84 : CHIEU_CAO_O));
        form.add(truong, gbc);
    }

    private String moTaKhoangNgay() {
        if (tuNgay == null && denNgay == null) return "Ngày: Tất cả";
        return "Ngày: " + (tuNgay == null ? "…" : DINH_DANG_NGAY.format(tuNgay))
                + " – " + (denNgay == null ? "…" : DINH_DANG_NGAY.format(denNgay));
    }

    //Mở giao diện DatLichMoiGUI để người dùng thêm lịch khám mới.
    private void moFormDatLich() {
        DatLichMoiGUI form = new DatLichMoiGUI();
        form.setXuLySauKhiDatLich(this::loadDataToTable);
        JDialog dialog = new JDialog(
                SwingUtilities.getWindowAncestor(this), "Tạo lịch khám", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setContentPane(form);
        dialog.setResizable(true);

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int width = Math.min(1200, (int) (screen.width * 0.9));
        int height = Math.min(850, (int) (screen.height * 0.9));
        dialog.setMinimumSize(new Dimension(Math.min(900, width), Math.min(600, height)));
        dialog.setSize(width, height);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    //Lấy dòng đã chọn
    private int layDongDaChon() {
        if (bangLichKham == null || bangLichKham.getSelectedRowCount() != 1)
            return -1;
        int dongHienThi = bangLichKham.getSelectedRow();
        return dongHienThi < 0 ? -1 : bangLichKham.convertRowIndexToModel(dongHienThi);
    }

    //Xem chi tiết lịch
    private void xemChiTietLich() {
        LichHen_entity lich = layLichHenDaChon();
        if (lich == null)
            return;
        try {
            LichHen_entity chiTiet = service.timTheoMa(lich.getMaLichHen());
            if (chiTiet == null) {
                JOptionPane.showMessageDialog(this, "Không tìm thấy lịch hẹn " + lich.getMaLichHen() + ".",
                        "Không tìm thấy", JOptionPane.WARNING_MESSAGE);
                return;
            }
            hienThiChiTietLich(chiTiet);
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, "Không thể tải lịch hẹn: " + e.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hienThiChiTietLich(LichHen_entity lich) {
        String trangThai = lich.getTrangThai() == null ? "" : lich.getTrangThai();
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Chi tiết lịch hẹn",
                Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createEmptyBorder(22, 26, 20, 26));
        JPanel tieuDe = new JPanel();
        tieuDe.setOpaque(false);
        tieuDe.setLayout(new BoxLayout(tieuDe, BoxLayout.Y_AXIS));
        JLabel lblTieuDe = new JLabel("Chi tiết lịch khám");
        lblTieuDe.setFont(RangBuocGiaoDien.fontDam(22));
        lblTieuDe.setForeground(RangBuocGiaoDien.MAU_CHU_CHINH);
        JLabel lblMa = new JLabel("Mã lịch hẹn: " + giaTri(lich.getMaLichHen()));
        lblMa.setFont(RangBuocGiaoDien.fontThuong(13));
        lblMa.setForeground(RangBuocGiaoDien.MAU_CHU_PHU);
        tieuDe.add(lblTieuDe);
        tieuDe.add(Box.createVerticalStrut(5));
        tieuDe.add(lblMa);

        Color[] mauTrangThai = layMauTrangThai(trangThai);
        JLabel lblTrangThai = new JLabel(trangThai.isEmpty() ? "Chưa có trạng thái" : trangThai);
        lblTrangThai.setFont(RangBuocGiaoDien.fontDam(12));
        lblTrangThai.setForeground(mauTrangThai[1]);
        lblTrangThai.setOpaque(true);
        lblTrangThai.setBackground(mauTrangThai[0]);
        lblTrangThai.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(mauTrangThai[0], 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        header.add(tieuDe, BorderLayout.CENTER);
        header.add(lblTrangThai, BorderLayout.EAST);

        JPanel noiDung = new JPanel(new GridLayout(0, 2, 12, 12));
        noiDung.setBackground(RangBuocGiaoDien.MAU_NEN_TRANG);
        noiDung.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        noiDung.add(taoTheThongTin("THỜI GIAN",
                lich.getNgayGio() == null ? "" : DINH_DANG_NGAY_GIO.format(lich.getNgayGio())));
        noiDung.add(taoTheThongTin("THÚ CƯNG",
                lich.getThuCung() == null ? "" : lich.getThuCung().getTenTC()));
        noiDung.add(taoTheThongTin("CHỦ NUÔI",
                lich.getKhachHang() == null ? "" : lich.getKhachHang().getHoTen()));
        noiDung.add(taoTheThongTin("SỐ ĐIỆN THOẠI",
                lich.getKhachHang() == null ? "" : lich.getKhachHang().getSdt()));
        noiDung.add(taoTheThongTin("NHÂN VIÊN PHỤ TRÁCH",
                lich.getNhanVien() == null ? "" : lich.getNhanVien().getHoTen()));
        noiDung.add(taoTheThongTin("DỊCH VỤ",
                lich.getDichVu() == null ? "" : lich.getDichVu().getTenDV()));
        noiDung.add(taoTheThongTin("NỘI DUNG KHÁM", lich.getLyDo()));
        noiDung.add(taoTheThongTin("LOẠI HẸN", lich.getLoaiHen()));
        noiDung.add(taoTheThongTin("GHI CHÚ", lich.getGhiChu()));

        JScrollPane cuon = new JScrollPane(noiDung,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        cuon.setBorder(null);
        cuon.getViewport().setBackground(RangBuocGiaoDien.MAU_NEN_TRANG);

        NutBo nutIn = new NutBo("In lịch hẹn", NutBo.KIEU_VIEN);
        nutIn.setPreferredSize(new Dimension(120, 38));
        nutIn.addActionListener(e -> inLichHen(lich, dialog));
        JButton nutTienTrinh = null;
        String trangThaiTiepTheo = XemLichService.trangThaiTiepTheo(trangThai);
        if (trangThaiTiepTheo != null) {
            String nhanNut = "Chờ khám".equalsIgnoreCase(trangThai) ? "Tiếp nhận khám" : "Hoàn tất khám";
            nutTienTrinh = new NutBo(nhanNut, NutBo.KIEU_CHINH);
            nutTienTrinh.setPreferredSize(new Dimension(150, 38));
        }
        JButton nutDong = new NutBo("Đóng", NutBo.KIEU_VIEN);
        nutDong.setPreferredSize(new Dimension(92, 38));
        nutDong.addActionListener(e -> dialog.dispose());
        if (nutTienTrinh != null) {
            nutTienTrinh.addActionListener(e -> {
                if (chuyenTrangThaiLich(lich, dialog))
                    dialog.dispose();
            });
        }

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(nutIn);
        if (nutTienTrinh != null)
            actions.add(nutTienTrinh);
        actions.add(nutDong);
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Color.WHITE);
        footer.setBorder(BorderFactory.createEmptyBorder(14, 22, 20, 22));
        footer.add(actions, BorderLayout.EAST);

        dialog.getContentPane().setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(RangBuocGiaoDien.MAU_NEN_TRANG);
        dialog.getContentPane().add(header, BorderLayout.NORTH);
        dialog.getContentPane().add(cuon, BorderLayout.CENTER);
        dialog.getContentPane().add(footer, BorderLayout.SOUTH);
        dialog.getRootPane().setDefaultButton(nutDong);
        dialog.setResizable(true);
        Rectangle vungHienThi = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getMaximumWindowBounds();
        int rong = Math.min(850, Math.max(720, vungHienThi.width - 40));
        int cao = Math.min(700, Math.max(560, vungHienThi.height - 40));
        dialog.setMinimumSize(new Dimension(Math.min(720, rong), Math.min(560, cao)));
        dialog.setSize(rong, cao);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private JPanel taoTheThongTin(String nhan, String giaTri) {
        JPanel the = new JPanel(new BorderLayout(0, 7));
        the.setBackground(Color.WHITE);
        the.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(RangBuocGiaoDien.MAU_DUONG_VIEN, 1, true),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        JLabel lblNhan = new JLabel(nhan);
        lblNhan.setFont(RangBuocGiaoDien.fontDam(10));
        lblNhan.setForeground(RangBuocGiaoDien.MAU_CHU_PHU);
        JTextArea txtGiaTri = new JTextArea(giaTri == null || giaTri.trim().isEmpty() ? "—" : giaTri, 2, 24);
        txtGiaTri.setEditable(false);
        txtGiaTri.setLineWrap(true);
        txtGiaTri.setWrapStyleWord(true);
        txtGiaTri.setFont(RangBuocGiaoDien.fontThuong(14));
        txtGiaTri.setForeground(RangBuocGiaoDien.MAU_CHU_CHINH);
        txtGiaTri.setBackground(Color.WHITE);
        txtGiaTri.setBorder(null);
        the.add(lblNhan, BorderLayout.NORTH);
        the.add(txtGiaTri, BorderLayout.CENTER);
        return the;
    }

    private void inLichHen(LichHen_entity lich, java.awt.Window owner) {
        StringBuilder text = new StringBuilder();
        text.append("SALALA PET SHOP\n");
        text.append("PHIẾU LỊCH HẸN KHÁM\n");
        text.append("============================================================\n");
        text.append("Mã lịch hẹn: ").append(giaTri(lich.getMaLichHen())).append('\n');
        text.append("Thời gian: ").append(lich.getNgayGio() == null ? ""
                : DINH_DANG_NGAY_GIO.format(lich.getNgayGio())).append('\n');
        text.append("Thú cưng: ").append(lich.getThuCung() == null ? ""
                : giaTri(lich.getThuCung().getTenTC())).append('\n');
        text.append("Chủ nuôi: ").append(lich.getKhachHang() == null ? ""
                : giaTri(lich.getKhachHang().getHoTen())).append('\n');
        text.append("Số điện thoại: ").append(lich.getKhachHang() == null ? ""
                : giaTri(lich.getKhachHang().getSdt())).append('\n');
        text.append("Nhân viên phụ trách: ").append(lich.getNhanVien() == null ? ""
                : giaTri(lich.getNhanVien().getHoTen())).append('\n');
        text.append("Nội dung khám: ").append(giaTri(lich.getLyDo())).append('\n');
        text.append("Dịch vụ: ").append(lich.getDichVu() == null ? ""
                : giaTri(lich.getDichVu().getTenDV())).append('\n');
        text.append("Loại hẹn: ").append(giaTri(lich.getLoaiHen())).append('\n');
        text.append("Trạng thái: ").append(giaTri(lich.getTrangThai())).append('\n');
        text.append("Ghi chú: ").append(giaTri(lich.getGhiChu())).append('\n');

        JTextArea printable = new JTextArea(text.toString());
        printable.setEditable(false);
        printable.setLineWrap(true);
        printable.setWrapStyleWord(true);
        printable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        printable.setMargin(new Insets(36, 36, 36, 36));
        try {
            printable.print();
        } catch (PrinterException e) {
            JOptionPane.showMessageDialog(owner, "Không thể in lịch hẹn: " + e.getMessage(),
                    "Lỗi in", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String giaTri(String value) {
        return value == null ? "" : value;
    }

    private boolean chuyenTrangThaiLich(LichHen_entity lich, Component parent) {
        if (lich == null)
            return false;
        String trangThaiHienTai = lich.getTrangThai();
        String trangThaiMoi = XemLichService.trangThaiTiepTheo(trangThaiHienTai);
        if (trangThaiMoi == null) {
            JOptionPane.showMessageDialog(parent, "Lịch hẹn này không còn bước khám cần xác nhận.",
                    "Không thể chuyển trạng thái", JOptionPane.INFORMATION_MESSAGE);
            return false;
        }
        int luaChon = JOptionPane.showConfirmDialog(parent,
                "Xác nhận chuyển lịch " + giaTri(lich.getMaLichHen()) + " từ “"
                        + trangThaiHienTai + "” sang “" + trangThaiMoi + "”?",
                "Xác nhận tiến trình khám", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (luaChon != JOptionPane.YES_OPTION)
            return false;

        XemLichService.KetQuaCapNhatTrangThai ketQua =
                service.capNhatTrangThai(lich.getMaLichHen(), trangThaiHienTai);
        switch (ketQua) {
            case THANH_CONG:
                JOptionPane.showMessageDialog(parent, "Đã chuyển lịch sang trạng thái “" + trangThaiMoi + "”.",
                        "Cập nhật thành công", JOptionPane.INFORMATION_MESSAGE);
                loadDataToTable();
                return true;
            case KHONG_TIM_THAY:
                JOptionPane.showMessageDialog(parent, "Không tìm thấy lịch hẹn cần cập nhật.",
                        "Không tìm thấy", JOptionPane.WARNING_MESSAGE);
                break;
            case TRANG_THAI_DA_THAY_DOI:
                JOptionPane.showMessageDialog(parent, "Trạng thái lịch đã được thay đổi. Danh sách sẽ được tải lại.",
                        "Dữ liệu đã thay đổi", JOptionPane.WARNING_MESSAGE);
                loadDataToTable();
                break;
            case KHONG_THE_CHUYEN:
                JOptionPane.showMessageDialog(parent, "Lịch hẹn không thể chuyển sang bước tiếp theo.",
                        "Không thể chuyển trạng thái", JOptionPane.WARNING_MESSAGE);
                break;
            default:
                JOptionPane.showMessageDialog(parent, "Không cập nhật được trạng thái lịch hẹn.",
                        "Thao tác thất bại", JOptionPane.ERROR_MESSAGE);
                break;
        }
        return false;
    }

    //Chỉnh sửa lịch
    private void suaLich() {
        LichHen_entity lich = layLichHenDaChon();
        if (lich == null)
            return;
        try {
            lich = service.timTheoMa(lich.getMaLichHen());
            if (lich == null) {
                JOptionPane.showMessageDialog(this, "Không tìm thấy lịch hẹn cần sửa.",
                        "Không tìm thấy", JOptionPane.WARNING_MESSAGE);
                return;
            }
            final LichHen_entity lichDangSua = lich;
            List<DichVu_entity> dichVu = service.taiDichVu();
            JSpinner spNgay = taoSpinnerNgay(lich.getNgayGio().toLocalDate());
            String gioBanDau = lich.getNgayGio().toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm"));
            JComboBox<String> cboGio = new JComboBox<>(DatLichMoiGUI.danhSachGioKham());
            cboGio.setFont(RangBuocGiaoDien.fontThuong(13));
            boolean gioCuLaKhungGio = false;
            for (String khungGio : DatLichMoiGUI.danhSachGioKham()) {
                if (khungGio.equals(gioBanDau)) {
                    gioCuLaKhungGio = true;
                    break;
                }
            }
            if (!gioCuLaKhungGio) {
                cboGio.insertItemAt(gioBanDau + " (hiện tại)", 0);
            }
            cboGio.setSelectedItem(gioCuLaKhungGio ? gioBanDau : gioBanDau + " (hiện tại)");
            JTextField txtLyDo = new JTextField(lich.getLyDo());
            txtLyDo.setFont(RangBuocGiaoDien.fontThuong(13));
            ComboHienDai cboLoaiHen = new ComboHienDai(new String[] { "Dịch vụ", "Khám" }, 340, CHIEU_CAO_O);
            cboLoaiHen.setSelectedItem("Khám".equalsIgnoreCase(lich.getLoaiHen()) ? "Khám" : "Dịch vụ");
            JTextArea txtGhiChu = new JTextArea(lich.getGhiChu(), 3, 25);
            txtGhiChu.setFont(RangBuocGiaoDien.fontThuong(13));
            txtGhiChu.setLineWrap(true);
            txtGhiChu.setWrapStyleWord(true);
            txtGhiChu.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(RangBuocGiaoDien.MAU_DUONG_VIEN, 1, true),
                    BorderFactory.createEmptyBorder(8, 10, 8, 10)));

            JComboBox<NhanVien_entity> cboNhanVien = new JComboBox<>();
            cboNhanVien.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                        boolean isSelected, boolean cellHasFocus) {
                    super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    if (value instanceof NhanVien_entity)
                        setText(((NhanVien_entity) value).getHoTen());
                    return this;
                }
            });
            cboNhanVien.setFont(RangBuocGiaoDien.fontThuong(13));
            JComboBox<BacSi_entity> cboBacSi = new JComboBox<>();
            cboBacSi.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                        boolean isSelected, boolean cellHasFocus) {
                    super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    if (value instanceof BacSi_entity)
                        setText(((BacSi_entity) value).getHoTen());
                    return this;
                }
            });
            cboBacSi.setFont(RangBuocGiaoDien.fontThuong(13));
            JComboBox<DichVu_entity> cboDichVu = new JComboBox<>();
            cboDichVu.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                        boolean isSelected, boolean cellHasFocus) {
                    super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    if (value instanceof DichVu_entity)
                        setText(((DichVu_entity) value).getTenDV());
                    else
                        setText("-- Không chọn --");
                    return this;
                }
            });
            cboDichVu.setFont(RangBuocGiaoDien.fontThuong(13));

            CardLayout cardNguoiPhuTrach = new CardLayout();
            JPanel panelNguoiPhuTrach = new JPanel(cardNguoiPhuTrach);
            JLabel lblKhongCoNhanVien = new JLabel("Không có nhân viên có ca trong ngày này.");
            JLabel lblKhongCoBacSi = new JLabel("Không có bác sĩ có ca trong ngày này.");
            lblKhongCoNhanVien.setForeground(RangBuocGiaoDien.MAU_CANH_BAO_DO);
            lblKhongCoBacSi.setForeground(RangBuocGiaoDien.MAU_CANH_BAO_DO);
            JPanel panelNhanVien = new JPanel(new BorderLayout(0, 4));
            panelNhanVien.setOpaque(false);
            panelNhanVien.add(cboNhanVien, BorderLayout.NORTH);
            panelNhanVien.add(lblKhongCoNhanVien, BorderLayout.SOUTH);
            JPanel panelBacSi = new JPanel(new BorderLayout(0, 4));
            panelBacSi.setOpaque(false);
            panelBacSi.add(cboBacSi, BorderLayout.NORTH);
            panelBacSi.add(lblKhongCoBacSi, BorderLayout.SOUTH);
            panelNguoiPhuTrach.add(panelNhanVien, "NHAN_VIEN");
            panelNguoiPhuTrach.add(panelBacSi, "BAC_SI");
            JLabel lblNguoiPhuTrach = new JLabel();

            JPanel panelNgayGio = new JPanel(new GridLayout(1, 2, 8, 0));
            panelNgayGio.setOpaque(false);
            panelNgayGio.add(spNgay);
            panelNgayGio.add(cboGio);

            JPanel form = new JPanel(new GridBagLayout());
            form.setOpaque(false);
            form.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(7, 4, 7, 12);
            gbc.anchor = GridBagConstraints.WEST;

            themTruongSuaLich(form, gbc, 0, "Loại hẹn", cboLoaiHen);
            themTruongSuaLich(form, gbc, 1, "Ngày và giờ hẹn", panelNgayGio);
            themTruongSuaLich(form, gbc, 2, "Dịch vụ / gói khám", cboDichVu);
            themTruongSuaLich(form, gbc, 3, lblNguoiPhuTrach, panelNguoiPhuTrach);
            themTruongSuaLich(form, gbc, 4, "Nội dung hẹn", txtLyDo);
            themTruongSuaLich(form, gbc, 5, "Ghi chú", new JScrollPane(txtGhiChu));
            gbc.gridy = 6;
            gbc.gridx = 1;
            gbc.weightx = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            JLabel lblGoiYGio = new JLabel("Có thể chọn khung giờ cách nhau 30 phút.");
            lblGoiYGio.setFont(RangBuocGiaoDien.fontThuong(11));
            lblGoiYGio.setForeground(RangBuocGiaoDien.MAU_CHU_PHU);
            form.add(lblGoiYGio, gbc);

            JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Sửa lịch hẹn",
                    Dialog.ModalityType.APPLICATION_MODAL);
            dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
            dialog.setLayout(new BorderLayout());
            dialog.getContentPane().setBackground(RangBuocGiaoDien.MAU_NEN_TRANG);

            JPanel header = new JPanel();
            header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
            header.setBackground(Color.WHITE);
            header.setBorder(BorderFactory.createEmptyBorder(20, 24, 16, 24));
            JLabel lblTieuDe = new JLabel("Cập nhật lịch hẹn");
            lblTieuDe.setFont(RangBuocGiaoDien.fontDam(20));
            lblTieuDe.setForeground(RangBuocGiaoDien.MAU_CHU_CHINH);
            JLabel lblMaLich = new JLabel("Mã lịch: " + lich.getMaLichHen());
            lblMaLich.setFont(RangBuocGiaoDien.fontThuong(12));
            lblMaLich.setForeground(RangBuocGiaoDien.MAU_CHU_PHU);
            header.add(lblTieuDe);
            header.add(Box.createVerticalStrut(5));
            header.add(lblMaLich);
            dialog.add(header, BorderLayout.NORTH);
            dialog.add(form, BorderLayout.CENTER);

            NutBo nutLuu = new NutBo("Lưu thay đổi", NutBo.KIEU_CHINH);
            NutBo nutHuy = new NutBo("Hủy", NutBo.KIEU_VIEN);
            nutLuu.setPreferredSize(new Dimension(130, 38));
            nutHuy.setPreferredSize(new Dimension(90, 38));
            JPanel nutBam = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            nutBam.setOpaque(false);
            nutBam.add(nutHuy);
            nutBam.add(nutLuu);
            JPanel chan = new JPanel(new BorderLayout());
            chan.setBackground(Color.WHITE);
            chan.setBorder(BorderFactory.createEmptyBorder(12, 24, 18, 24));
            chan.add(nutBam, BorderLayout.EAST);
            dialog.add(chan, BorderLayout.SOUTH);
            nutHuy.addActionListener(e -> dialog.dispose());

            Runnable capNhatTheoNgay = () -> {
                try {
                    LocalDate ngay = layNgay(spNgay);
                    String loai = String.valueOf(cboLoaiHen.getSelectedItem());
                    boolean laKham = "Khám".equals(loai);
                    NhanVien_entity nhanVienDangChon = (NhanVien_entity) cboNhanVien.getSelectedItem();
                    BacSi_entity bacSiDangChon = (BacSi_entity) cboBacSi.getSelectedItem();
                    DichVu_entity dichVuDangChon = (DichVu_entity) cboDichVu.getSelectedItem();
                    cboNhanVien.removeAllItems();
                    cboBacSi.removeAllItems();
                    cboDichVu.removeAllItems();
                    cboDichVu.addItem(null);
                    if (laKham) {
                        for (BacSi_entity item : service.taiBacSiCoCa(ngay)) {
                            cboBacSi.addItem(item);
                        }
                        for (DichVu_entity item : dichVu) {
                            if ("Khám".equalsIgnoreCase(item.getLoaiDV()))
                                cboDichVu.addItem(item);
                        }
                    } else {
                        for (NhanVien_entity item : service.taiNhanVienCoCa(ngay)) {
                            cboNhanVien.addItem(item);
                        }
                        for (DichVu_entity item : dichVu) {
                            if ("Dịch vụ".equalsIgnoreCase(item.getLoaiDV()))
                                cboDichVu.addItem(item);
                        }
                    }
                    if (!laKham) {
                        NhanVien_entity canKhoiPhuc = nhanVienDangChon != null
                                ? nhanVienDangChon : lichDangSua.getNhanVien();
                        for (int i = 0; i < cboNhanVien.getItemCount(); i++) {
                            if (canKhoiPhuc != null && canKhoiPhuc.getMaNhanVien()
                                    .equals(cboNhanVien.getItemAt(i).getMaNhanVien()))
                                cboNhanVien.setSelectedIndex(i);
                        }
                    } else {
                        BacSi_entity canKhoiPhuc = bacSiDangChon != null
                                ? bacSiDangChon : lichDangSua.getBacSi();
                        for (int i = 0; i < cboBacSi.getItemCount(); i++) {
                            if (canKhoiPhuc != null && canKhoiPhuc.getMaBacSi()
                                    .equals(cboBacSi.getItemAt(i).getMaBacSi()))
                                cboBacSi.setSelectedIndex(i);
                        }
                    }
                    DichVu_entity canKhoiPhucDichVu = dichVuDangChon != null
                            ? dichVuDangChon : lichDangSua.getDichVu();
                    if (canKhoiPhucDichVu != null) {
                        for (int i = 1; i < cboDichVu.getItemCount(); i++) {
                            if (canKhoiPhucDichVu.getMaDV().equals(cboDichVu.getItemAt(i).getMaDV()))
                                cboDichVu.setSelectedIndex(i);
                        }
                    }
                    lblNguoiPhuTrach.setText(laKham ? "Bác sĩ phụ trách" : "Nhân viên phụ trách");
                    cardNguoiPhuTrach.show(panelNguoiPhuTrach, laKham ? "BAC_SI" : "NHAN_VIEN");
                    lblKhongCoNhanVien.setVisible(!laKham && cboNhanVien.getItemCount() == 0);
                    lblKhongCoBacSi.setVisible(laKham && cboBacSi.getItemCount() == 0);
                    cboNhanVien.setEnabled(!laKham && cboNhanVien.getItemCount() > 0);
                    cboBacSi.setEnabled(laKham && cboBacSi.getItemCount() > 0);
                    panelNguoiPhuTrach.revalidate();
                } catch (RuntimeException | SQLException ex) {
                    JOptionPane.showMessageDialog(this,
                            "Không thể lọc nhân sự theo ngày: " + ex.getMessage(),
                            "Lỗi", JOptionPane.WARNING_MESSAGE);
                }
            };
            spNgay.addChangeListener(e -> capNhatTheoNgay.run());
            cboLoaiHen.addActionListener(e -> capNhatTheoNgay.run());
            capNhatTheoNgay.run();
            nutLuu.addActionListener(e -> {
                try {
                    LocalDateTime ngayGio = LocalDateTime.of(
                            layNgay(spNgay), java.time.LocalTime.parse(
                                    ((String) cboGio.getSelectedItem()).replace(" (hiện tại)", "")));
                    NhanVien_entity nv = (NhanVien_entity) cboNhanVien.getSelectedItem();
                    BacSi_entity bs = (BacSi_entity) cboBacSi.getSelectedItem();
                    boolean capNhatThanhCong = service.capNhat(lichDangSua,
                            new XemLichService.ThongTinCapNhat(
                                    DINH_DANG_NGAY_GIO.format(ngayGio), nv, bs, txtLyDo.getText(),
                                    String.valueOf(cboLoaiHen.getSelectedItem()),
                                    (DichVu_entity) cboDichVu.getSelectedItem(), txtGhiChu.getText()));
                    if (!capNhatThanhCong) {
                        JOptionPane.showMessageDialog(dialog, "Không cập nhật được lịch hẹn.",
                                "Thao tác thất bại", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    dialog.dispose();
                    JOptionPane.showMessageDialog(this, "Đã cập nhật lịch hẹn.",
                            "Thành công", JOptionPane.INFORMATION_MESSAGE);
                    loadDataToTable();
                } catch (IllegalArgumentException ex) {
                    JOptionPane.showMessageDialog(dialog, ex.getMessage(),
                            "Dữ liệu không hợp lệ", JOptionPane.WARNING_MESSAGE);
                } catch (RuntimeException ex) {
                    JOptionPane.showMessageDialog(dialog, "Lỗi sửa lịch hẹn: " + ex.getMessage(),
                            "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            });

            dialog.getRootPane().setDefaultButton(nutLuu);
            dialog.setResizable(false);
            dialog.pack();
            dialog.setMinimumSize(new Dimension(620, 560));
            dialog.setSize(650, 600);
            dialog.setLocationRelativeTo(this);
            dialog.setVisible(true);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Dữ liệu không hợp lệ", JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, "Lỗi sửa lịch hẹn: " + e.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    //Hiện cảnh báo xác nhận, nếu đồng ý sẽ đổi trạng thái của lịch thành "Đã hủy".
    private void huyLich() {
        LichHen_entity lichChon = layLichHenDaChon();
        if (lichChon == null)
            return;
        int luaChon = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc muốn hủy lịch " + lichChon.getMaLichHen() + " của "
                        + lichChon.getThuCung().getTenTC() + " không?",
                "Xác nhận hủy lịch", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (luaChon != JOptionPane.YES_OPTION)
            return;

        try {
            XemLichService.KetQuaHuyLich ketQua = service.huy(lichChon.getMaLichHen());
            if (ketQua == XemLichService.KetQuaHuyLich.KHONG_TIM_THAY) {
                JOptionPane.showMessageDialog(this, "Không tìm thấy lịch hẹn để hủy.",
                        "Không tìm thấy", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (ketQua == XemLichService.KetQuaHuyLich.DA_HUY) {
                JOptionPane.showMessageDialog(this, "Lịch hẹn này đã được hủy trước đó.",
                        "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            if (ketQua == XemLichService.KetQuaHuyLich.THANH_CONG) {
                JOptionPane.showMessageDialog(this, "Đã hủy lịch hẹn.",
                        "Thành công", JOptionPane.INFORMATION_MESSAGE);
                loadDataToTable();
            } else {
                JOptionPane.showMessageDialog(this, "Không thể cập nhật trạng thái lịch hẹn.",
                        "Thao tác thất bại", JOptionPane.WARNING_MESSAGE);
            }
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, "Lỗi hủy lịch hẹn: " + e.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private LichHen_entity layLichHenDaChon() {
        int row = layDongDaChon();
        return row < 0 || row >= danhSachDangHienThi.size() ? null : danhSachDangHienThi.get(row);
    }

    //Xuất danh sách lịch hẹn ra tệp CSV
    private void xuatDanhSach() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("danh-sach-lich-hen.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION)
            return;
        java.io.File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase(Locale.ROOT).endsWith(".csv")) {
            file = new java.io.File(file.getParentFile(), file.getName() + ".csv");
        }
        if (file.exists() && JOptionPane.showConfirmDialog(this, "Tệp đã tồn tại, ghi đè?",
                "Xác nhận", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION)
            return;
        try {
            service.xuatDanhSach(file, danhSachDangHienThi);
            JOptionPane.showMessageDialog(this, "Đã xuất danh sách ra:\n" + file.getAbsolutePath(),
                    "Xuất thành công", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Không thể xuất danh sách: " + e.getMessage(),
                    "Lỗi xuất tệp", JOptionPane.ERROR_MESSAGE);
        }
    }

    //Đưa các con số đã tính toán hiển thị lên 4 thẻ giao diện thống kê.
    public void capNhatThongKe(String ngayHienThi, int soHomNay, int soChoKham, int soDangKham, int soDaKham,
            int soDaHuy) {
        theLichHomNay.datGiaTri(String.valueOf(soHomNay), "Ngày " + ngayHienThi);
        theChoKham.datGiaTri(String.valueOf(soChoKham), "Chưa tiếp nhận");
        theDangKham.datGiaTri(String.valueOf(soDangKham), "Đang xử lý");
        theDaKhamDaHuy.datGiaTri(soDaKham + " / " + soDaHuy, "Trong hôm nay");
    }

    public TableMau getBangLichKham() {
        return bangLichKham;
    }

    public JButton getNutTaoLichKham() {
        return nutTaoLichKham;
    }

    public JComboBox<String> getCboBacSi() {
        return cboBacSi;
    }

    public JComboBox<String> getCboTrangThai() {
        return cboTrangThai;
    }

    private static Color[] layMauTrangThai(String trangThai) {
        switch (trangThai) {
            case "Chờ khám":
                return new Color[] { RangBuocGiaoDien.MAU_CANH_BAO_NEN, RangBuocGiaoDien.MAU_CANH_BAO_CHU };
            case "Đang khám":
                return new Color[] { RangBuocGiaoDien.MAU_THONG_TIN_NEN, RangBuocGiaoDien.MAU_THONG_TIN_CHU };
            case "Đã khám":
                return new Color[] { RangBuocGiaoDien.MAU_THANH_CONG_NEN, RangBuocGiaoDien.MAU_THANH_CONG_CHU };
            case "Đã hủy":
                return new Color[] { RangBuocGiaoDien.MAU_NGUY_HIEM_NEN, RangBuocGiaoDien.MAU_NGUY_HIEM_CHU };
            default:
                return new Color[] { RangBuocGiaoDien.MAU_TRUNG_TINH_NEN, RangBuocGiaoDien.MAU_TRUNG_TINH_CHU };
        }
    }

    //từ class TheBoGoc cho đến RendererTrangThai đều là các Class kế thừa dùng để tùy chỉnh giao diện cho đẹp hơn
    private static class TheBoGoc extends JPanel {
        private int banKinh;
        private Color mauNen;
        private Color mauVien;

        TheBoGoc(int banKinh, Color mauNen, Color mauVien) {
            super(new BorderLayout());
            this.banKinh = banKinh;
            this.mauNen = mauNen;
            this.mauVien = mauVien;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            RangBuocGiaoDien.batKhuRangCua(g2);
            RoundRectangle2D.Double hinh = new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1, getHeight() - 1,
                    banKinh * 2, banKinh * 2);
            g2.setColor(mauNen);
            g2.fill(hinh);
            if (mauVien != null) {
                g2.setColor(mauVien);
                g2.draw(hinh);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class TheThongKe extends TheBoGoc {
        private JLabel nhanTieuDe;
        private JLabel nhanGiaTri;
        private JLabel nhanChuThich;

        TheThongKe(String nhanGhiChu, String tieuDe, String giaTri, String chuThich) {
            super(BAN_KINH_THE, RangBuocGiaoDien.MAU_NEN_THE, RangBuocGiaoDien.MAU_DUONG_VIEN);
            setLayout(new BorderLayout(12, 0));
            setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

            JLabel lblNhanGhiChu = new JLabel(nhanGhiChu);
            lblNhanGhiChu.setFont(RangBuocGiaoDien.fontDam(11));
            lblNhanGhiChu.setForeground(RangBuocGiaoDien.MAU_CHU_DAO);

            JPanel khoiNhan = new JPanel(new GridBagLayout());
            khoiNhan.setOpaque(false);
            khoiNhan.add(lblNhanGhiChu);

            nhanTieuDe = new JLabel(tieuDe);
            nhanTieuDe.setFont(RangBuocGiaoDien.fontThuong(12));
            nhanTieuDe.setForeground(RangBuocGiaoDien.MAU_CHU_PHU);

            nhanGiaTri = new JLabel(giaTri);
            nhanGiaTri.setFont(RangBuocGiaoDien.fontDam(26));
            nhanGiaTri.setForeground(RangBuocGiaoDien.MAU_CHU_CHINH);

            nhanChuThich = new JLabel(chuThich);
            nhanChuThich.setFont(RangBuocGiaoDien.fontThuong(11));
            nhanChuThich.setForeground(RangBuocGiaoDien.MAU_CHU_PHU);

            JPanel khoiChu = new JPanel(new GridBagLayout());
            khoiChu.setOpaque(false);
            GridBagConstraints gc = new GridBagConstraints();
            gc.gridx = 0;
            gc.gridy = 0;
            gc.gridwidth = 2;
            gc.weightx = 1;
            gc.anchor = GridBagConstraints.WEST;
            khoiChu.add(nhanTieuDe, gc);

            gc.gridy = 1;
            gc.gridwidth = 1;
            gc.weightx = 0;
            gc.anchor = GridBagConstraints.BASELINE_LEADING;
            khoiChu.add(nhanGiaTri, gc);

            gc.gridx = 1;
            gc.weightx = 1;
            gc.insets = new Insets(0, 10, 0, 0);
            khoiChu.add(nhanChuThich, gc);

            add(khoiNhan, BorderLayout.WEST);
            add(khoiChu, BorderLayout.CENTER);
        }

        void datGiaTri(String giaTri, String chuThich) {
            nhanGiaTri.setText(giaTri);
            nhanChuThich.setText(chuThich);
        }
    }

    private static class NutBo extends JButton {
        static final int KIEU_CHINH = 0;
        static final int KIEU_VIEN = 1;
        static final int KIEU_PHANG = 2;

        private int kieu;
        private boolean chon;

        NutBo(String chu, int kieu) {
            super(chu);
            this.kieu = kieu;
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setMargin(new Insets(0, 0, 0, 0));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setFont(RangBuocGiaoDien.fontVua(13));
        }

        void datChon(boolean chon) {
            this.chon = chon;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            RangBuocGiaoDien.batKhuRangCua(g2);

            boolean reChuot = getModel().isRollover();
            boolean noi = (kieu == KIEU_CHINH) || chon;
            Color nen;
            Color vien;
            Color chu;
            if (noi) {
                nen = reChuot ? RangBuocGiaoDien.MAU_CHU_DAO_RE_CHUOT : RangBuocGiaoDien.MAU_CHU_DAO;
                vien = nen;
                chu = Color.WHITE;
            } else if (kieu == KIEU_VIEN) {
                nen = reChuot ? RangBuocGiaoDien.MAU_DONG_RE_CHUOT : RangBuocGiaoDien.MAU_NEN_THE;
                vien = RangBuocGiaoDien.MAU_DUONG_VIEN;
                chu = RangBuocGiaoDien.MAU_TRUNG_TINH_CHU;
            } else {
                nen = reChuot ? RangBuocGiaoDien.MAU_DONG_RE_CHUOT : null;
                vien = null;
                chu = RangBuocGiaoDien.MAU_TRUNG_TINH_CHU;
            }

            int rong = getWidth();
            int cao = getHeight();
            RoundRectangle2D.Double hinh = new RoundRectangle2D.Double(0.5, 0.5, rong - 1, cao - 1, 12, 12);
            if (nen != null) {
                g2.setColor(nen);
                g2.fill(hinh);
            }
            if (vien != null) {
                g2.setColor(vien);
                g2.draw(hinh);
            }

            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int rongChu = fm.stringWidth(getText());
            int x = (rong - rongChu) / 2;
            g2.setColor(chu);
            g2.drawString(getText(), x, (cao + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }

    private static class ComboHienDai extends JComboBox<String> {

        ComboHienDai(String[] mucChon, int rong, int cao) {
            super(mucChon);
            setUI(new GiaoDienCombo());
            setOpaque(false);
            setFont(RangBuocGiaoDien.fontThuong(13));
            setForeground(RangBuocGiaoDien.MAU_TRUNG_TINH_CHU);
            setBorder(BorderFactory.createEmptyBorder());
            setPreferredSize(new Dimension(rong, cao));
            setMaximumRowCount(8);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                        boolean isSelected, boolean cellHasFocus) {
                    JLabel nhan = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected,
                            cellHasFocus);
                    nhan.setFont(RangBuocGiaoDien.fontThuong(13));
                    nhan.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
                    nhan.setForeground(isSelected ? RangBuocGiaoDien.MAU_CHU_DAO : RangBuocGiaoDien.MAU_TRUNG_TINH_CHU);
                    nhan.setBackground(isSelected ? RangBuocGiaoDien.MAU_CHU_DAO_NHAT : RangBuocGiaoDien.MAU_NEN_THE);
                    return nhan;
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            RangBuocGiaoDien.batKhuRangCua(g2);
            RoundRectangle2D.Double hinh = new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1, getHeight() - 1,
                    BAN_KINH_O * 2, BAN_KINH_O * 2);
            g2.setColor(RangBuocGiaoDien.MAU_NEN_THE);
            g2.fill(hinh);
            g2.setColor((isPopupVisible() || hasFocus()) ? RangBuocGiaoDien.MAU_CHU_DAO
                    : RangBuocGiaoDien.MAU_DUONG_VIEN);
            g2.draw(hinh);
            g2.dispose();
            RangBuocGiaoDien.batKhuRangCua(g);
            super.paintComponent(g);
        }
    }

    private static class GiaoDienCombo extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            JButton nut = new JButton("▼");
            nut.setFont(RangBuocGiaoDien.fontThuong(10));
            nut.setForeground(RangBuocGiaoDien.MAU_CHU_PHU);
            nut.setBorder(BorderFactory.createEmptyBorder());
            nut.setContentAreaFilled(false);
            nut.setFocusPainted(false);
            nut.setOpaque(false);
            return nut;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
        }

        @Override
        public void paintCurrentValue(Graphics g, Rectangle bounds, boolean hasFocus) {
            Object giaTri = comboBox.getSelectedItem();
            if (giaTri == null)
                return;
            g.setFont(comboBox.getFont());
            g.setColor(RangBuocGiaoDien.MAU_TRUNG_TINH_CHU);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(giaTri.toString(), bounds.x + 12,
                    bounds.y + (bounds.height + fm.getAscent() - fm.getDescent()) / 2);
        }

        @Override
        protected ComboPopup createPopup() {
            BasicComboPopup popup = new BasicComboPopup(comboBox);
            popup.setBorder(BorderFactory.createLineBorder(RangBuocGiaoDien.MAU_DUONG_VIEN));
            return popup;
        }
    }

    private static class RendererTieuDe extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column);
            setFont(RangBuocGiaoDien.fontDam(12));
            setForeground(RangBuocGiaoDien.MAU_CHU_PHU);
            setBackground(RangBuocGiaoDien.MAU_TIEU_DE_BANG);
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(1, 0, 1, 0, RangBuocGiaoDien.MAU_DUONG_VIEN),
                    BorderFactory.createEmptyBorder(0, 12, 0, 12)));
            return this;
        }
    }

    private static class RendererVanBanMau extends DefaultTableCellRenderer {
        private Color mauChu;

        RendererVanBanMau(Color mauChu) {
            this.mauChu = mauChu;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            setForeground(mauChu);
            if (!isSelected) {
                setBackground(row % 2 == 0 ? RangBuocGiaoDien.MAU_NEN_THE : RangBuocGiaoDien.MAU_NEN_TRANG);
            }
            return this;
        }
    }

    private static class RendererTrangThai extends JPanel implements TableCellRenderer {
        private String trangThai = "";

        RendererTrangThai() {
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            trangThai = (value == null) ? "" : value.toString();
            if (isSelected) {
                setBackground(table.getSelectionBackground());
            } else {
                setBackground(row % 2 == 0 ? RangBuocGiaoDien.MAU_NEN_THE : RangBuocGiaoDien.MAU_NEN_TRANG);
            }
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (trangThai.isEmpty())
                return;
            Graphics2D g2 = (Graphics2D) g.create();
            RangBuocGiaoDien.batKhuRangCua(g2);
            Color[] mau = layMauTrangThai(trangThai);

            g2.setFont(RangBuocGiaoDien.fontDam(11));
            FontMetrics fm = g2.getFontMetrics();
            int cao = 22;
            int rong = 16 + fm.stringWidth(trangThai);
            int x = 12;
            int y = (getHeight() - cao) / 2;

            g2.setColor(mau[0]);
            g2.fill(new RoundRectangle2D.Double(x, y, rong, cao, cao, cao));
            g2.setColor(mau[1]);
            g2.drawString(trangThai, x + 8, y + (cao + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }
}