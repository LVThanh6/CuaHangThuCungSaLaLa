package GUI;

import GUI.RangBuocGiaoDien;
import GUI.TableMau;
import GUI.GiaoDienChinhGUI;
import Service.HoSoThuCungService;
import entity.KhachHang;
import entity.ThuCung_entity;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.text.Normalizer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class HoSoThuCungGUI extends JPanel {

    private static final DateTimeFormatter DINH_DANG_NGAY = DateTimeFormatter.ofPattern("dd/MM/uuuu");

    private static final int KHOANG_CACH_LE = 20;
    private static final int KHOANG_CACH_THE = 16;
    private static final int BAN_KINH_THE = 12;
    private static final int CHIEU_CAO_THE_THONG_KE = 80;
    private static final int CHIEU_CAO_O_NHAP = 38;

    private final String[] tieuDeCot = { "Mã thú cưng", "Tên thú cưng", "Loài", "Giới tính", "Ngày sinh",
            "Chủ nuôi", "SĐT chủ", "Đặc điểm nhận diện" };
    private final String[] dsLoaiLoc = { "Loài: Tất cả", "Chó", "Mèo", "Thỏ", "Hamster" };
    private final HoSoThuCungService service = new HoSoThuCungService();

    // --- DỮ LIỆU & KẾT QUẢ LỌC ---
    private List<ThuCung_entity> danhSachThuCung = new ArrayList<>();
    private List<ThuCung_entity> daLoc = new ArrayList<>();

    private JPanel panelTieuDe, panelThongKe;
    private JLabel nhanSoTongThuCung, nhanSoCho, nhanSoMeo, nhanSoLoaiKhac;
    private PanelBoTron panelTheBang;
    private JPanel panelCongCu;
    private OTimKiemGoiY txtTimKiem;
    private JComboBox<String> cboLoai;
    private JButton nutXemHoSo, nutChinhSua, nutXoa;
    private NutBoTron nutThemThuCung, nutXuatDanhSach;
    private TableMau bangThuCung;
    private JScrollPane thanhCuonBang;


    public HoSoThuCungGUI() {
        khoiTaoGiaoDien();
        caiDatSuKien();
        loadDataToTable();
    }

    // KHỞI TẠO GIAO DIỆN TỔNG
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

    // Tạo thanh tiêu đề và nút "+ Thêm thú cưng"
    private void khoiTaoTieuDe() {
        panelTieuDe = new JPanel(new BorderLayout());
        panelTieuDe.setOpaque(false);
        panelTieuDe.setBorder(new EmptyBorder(0, 0, KHOANG_CACH_THE, 0));

        JPanel panelChu = new JPanel();
        panelChu.setOpaque(false);
        panelChu.setLayout(new BoxLayout(panelChu, BoxLayout.Y_AXIS));
        JLabel nhanDuongDan = new JLabel("Thú cưng / Danh sách thú cưng");
        nhanDuongDan.setFont(RangBuocGiaoDien.fontThuong(12));
        nhanDuongDan.setForeground(RangBuocGiaoDien.MAU_CHU_PHU);
        JLabel nhanTieuDe = new JLabel("Danh sách thú cưng");
        nhanTieuDe.setFont(RangBuocGiaoDien.fontDam(26));
        nhanTieuDe.setForeground(RangBuocGiaoDien.MAU_CHU_CHINH);
        JLabel nhanMoTa = new JLabel("Quản lý hồ sơ thú cưng, thông tin chủ nuôi và tình trạng sức khỏe.");
        nhanMoTa.setFont(RangBuocGiaoDien.fontThuong(12));
        nhanMoTa.setForeground(RangBuocGiaoDien.MAU_CHU_PHU);

        panelChu.add(nhanDuongDan);
        panelChu.add(Box.createVerticalStrut(4));
        panelChu.add(nhanTieuDe);
        panelChu.add(Box.createVerticalStrut(2));
        panelChu.add(nhanMoTa);

        nutThemThuCung = new NutBoTron("+  Thêm thú cưng", RangBuocGiaoDien.MAU_CHU_DAO,
                RangBuocGiaoDien.MAU_CHU_DAO_RE_CHUOT, null, Color.WHITE, 8);
        nutThemThuCung.setPreferredSize(new Dimension(152, 40));

        JPanel panelNut = new JPanel(new GridBagLayout());
        panelNut.setOpaque(false);
        panelNut.add(nutThemThuCung);
        panelTieuDe.add(panelChu, BorderLayout.WEST);
        panelTieuDe.add(panelNut, BorderLayout.EAST);
    }

    // Tạo 4 thẻ hiển thị số lượng (Tổng, Chó, Mèo, Khác)
    private void khoiTaoThongKe() {
        panelThongKe = new JPanel(new GridLayout(1, 4, KHOANG_CACH_THE, 0));
        panelThongKe.setOpaque(false);
        panelThongKe.setPreferredSize(new Dimension(0, CHIEU_CAO_THE_THONG_KE));

        nhanSoTongThuCung = new JLabel("0");
        nhanSoCho = new JLabel("0");
        nhanSoMeo = new JLabel("0");
        nhanSoLoaiKhac = new JLabel("0");

        panelThongKe.add(taoTheThongKe("TC", "Tổng số thú cưng", nhanSoTongThuCung, "Hồ sơ đã đăng ký"));
        panelThongKe.add(taoTheThongKe("C", "Chó", nhanSoCho, "Thú cưng loại Chó"));
        panelThongKe.add(taoTheThongKe("M", "Mèo", nhanSoMeo, "Thú cưng loại Mèo"));
        panelThongKe.add(taoTheThongKe("K", "Loài khác", nhanSoLoaiKhac, "Thỏ, Hamster..."));
    }

    private PanelBoTron taoTheThongKe(String bieuTuong, String tieuDe, JLabel nhanSo, String moTa) {
        PanelBoTron the = new PanelBoTron(new BorderLayout(14, 0), BAN_KINH_THE, RangBuocGiaoDien.MAU_NEN_THE,
                RangBuocGiaoDien.MAU_DUONG_VIEN);
        the.setBorder(new EmptyBorder(0, 18, 0, 12));
        PanelBoTron khungBieuTuong = new PanelBoTron(new GridBagLayout(), 10, RangBuocGiaoDien.MAU_CHU_DAO_NHAT,
                RangBuocGiaoDien.MAU_CHU_DAO_NHAT);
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

    // Nhóm thanh công cụ và bảng vào một khung bo tròn
    private void khoiTaoTheBang() {
        panelTheBang = new PanelBoTron(new BorderLayout(), BAN_KINH_THE, RangBuocGiaoDien.MAU_NEN_THE,
                RangBuocGiaoDien.MAU_DUONG_VIEN);
        panelTheBang.setBorder(new EmptyBorder(1, 1, 1, 1));
        khoiTaoThanhCongCu();
        khoiTaoBang();
        panelTheBang.add(panelCongCu, BorderLayout.NORTH);
        panelTheBang.add(thanhCuonBang, BorderLayout.CENTER);
    }

    // Vẽ thanh tìm kiếm, combobox lọc, và các nút (Xem, Sửa, Xóa, Xuất)
    private void khoiTaoThanhCongCu() {
        panelCongCu = new JPanel();
        panelCongCu.setOpaque(false);
        panelCongCu.setLayout(new BoxLayout(panelCongCu, BoxLayout.X_AXIS));
        panelCongCu.setBorder(new EmptyBorder(16, 20, 16, 20));

        txtTimKiem = new OTimKiemGoiY("Tìm theo mã thú cưng, tên thú cưng, chủ nuôi...");
        txtTimKiem.setPreferredSize(new Dimension(400, CHIEU_CAO_O_NHAP));
        txtTimKiem.setMaximumSize(new Dimension(400, CHIEU_CAO_O_NHAP));

        cboLoai = new JComboBox<>(dsLoaiLoc);
        cboLoai.setFont(RangBuocGiaoDien.fontThuong(13));
        cboLoai.setBackground(RangBuocGiaoDien.MAU_NEN_THE);
        cboLoai.setForeground(RangBuocGiaoDien.MAU_CHU_CHINH);
        cboLoai.setPreferredSize(new Dimension(210, CHIEU_CAO_O_NHAP));
        cboLoai.setMaximumSize(new Dimension(210, CHIEU_CAO_O_NHAP));

        nutXemHoSo = taoNutLienKet("Xem chi tiết", RangBuocGiaoDien.MAU_CHU_DAO);
        nutChinhSua = taoNutLienKet("Chỉnh sửa", RangBuocGiaoDien.MAU_CHU_DAO);
        nutXoa = taoNutLienKet("Xóa", RangBuocGiaoDien.MAU_NGUY_HIEM_CHU);
        nutXemHoSo.setEnabled(false);
        nutChinhSua.setEnabled(false);
        nutXoa.setEnabled(false);

        nutXuatDanhSach = new NutBoTron("Xuất danh sách", RangBuocGiaoDien.MAU_NEN_THE,
                RangBuocGiaoDien.MAU_DONG_RE_CHUOT, RangBuocGiaoDien.MAU_DUONG_VIEN, RangBuocGiaoDien.MAU_CHU_CHINH, 8);
        nutXuatDanhSach.setPreferredSize(new Dimension(154, CHIEU_CAO_O_NHAP));
        nutXuatDanhSach.setMaximumSize(new Dimension(154, CHIEU_CAO_O_NHAP));

        panelCongCu.add(txtTimKiem);
        panelCongCu.add(Box.createHorizontalStrut(12));
        panelCongCu.add(cboLoai);
        panelCongCu.add(Box.createHorizontalGlue());
        panelCongCu.add(nutXemHoSo);
        panelCongCu.add(Box.createHorizontalStrut(14));
        panelCongCu.add(nutChinhSua);
        panelCongCu.add(Box.createHorizontalStrut(14));
        panelCongCu.add(nutXoa);
        panelCongCu.add(Box.createHorizontalStrut(40));
        panelCongCu.add(nutXuatDanhSach);
    }

    // Định nghĩa cột, chiều rộng và thanh cuộn cho bảng danh sách.
    private void khoiTaoBang() {
        bangThuCung = new TableMau(tieuDeCot, new Object[0][tieuDeCot.length]);
        bangThuCung.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        int[] doRongCot = { 100, 130, 90, 90, 110, 170, 120, 250 };
        for (int i = 0; i < doRongCot.length; i++)
            bangThuCung.getColumnModel().getColumn(i).setPreferredWidth(doRongCot[i]);

        bangThuCung.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting())
                capNhatTrangThaiNutHanhDong();
        });
        thanhCuonBang = new JScrollPane(bangThuCung);
        thanhCuonBang.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, RangBuocGiaoDien.MAU_DUONG_VIEN));
        thanhCuonBang.getViewport().setBackground(RangBuocGiaoDien.MAU_NEN_THE);
        thanhCuonBang.getVerticalScrollBar().setUnitIncrement(16);
    }

    // Gắn mọi Action/Listener cho các nút và ô tìm kiếm
    private void caiDatSuKien() {
        nutThemThuCung.addActionListener(e -> moFormThemThuCung());
        nutXemHoSo.addActionListener(e -> xemDongDaChon());
        nutChinhSua.addActionListener(e -> chinhSuaDongDaChon());
        nutXoa.addActionListener(e -> xoaDongDaChon());
        nutXuatDanhSach.addActionListener(e -> xuatDanhSach());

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
        cboLoai.addActionListener(e -> locDuLieu());
        bangThuCung.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && bangThuCung.getSelectedRowCount() == 1)
                    xemDongDaChon();
            }
        });
    }

    // Tải và Lọc dữ liệu: locDuLieu(), capNhatBang(), capNhatThongKe().
    // (lấy từ database lên)
    public void loadDataToTable() {
        try {
            danhSachThuCung = service.taiDanhSach();
            locDuLieu();
            capNhatThongKe();
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, "Không thể tải danh sách thú cưng: " + e.getMessage(),
                    "Lỗi tải dữ liệu", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void locDuLieu() {
        if (bangThuCung == null)
            return;
        daLoc = service.loc(danhSachThuCung, txtTimKiem.getText(), String.valueOf(cboLoai.getSelectedItem()));
        capNhatBang();
    }

    private void capNhatBang() {
        int tong = daLoc.size();
        DefaultTableModel model = (DefaultTableModel) bangThuCung.getModel();
        model.setRowCount(0);

        for (int i = 0; i < tong; i++) {
            ThuCung_entity tc = daLoc.get(i);
            String ngaySinh = tc.getNgaySinh() == null ? "" : DINH_DANG_NGAY.format(tc.getNgaySinh());
            String sdt = tc.getMaKH() == null ? "" : giaTri(tc.getMaKH().getSdt());
            model.addRow(new Object[] { giaTri(tc.getMaTC()), giaTri(tc.getTenTC()), giaTri(tc.getLoai()),
                    giaTri(tc.getGioiTinh()), ngaySinh, giaTri(tc.getChuHo()), sdt, giaTri(tc.getDacDiemNhanDien()) });
        }
        bangThuCung.clearSelection();
        capNhatTrangThaiNutHanhDong();
    }

    private void capNhatThongKe() {
        HoSoThuCungService.ThongKe thongKe = service.thongKe(danhSachThuCung);
        nhanSoTongThuCung.setText(String.valueOf(thongKe.tong));
        nhanSoCho.setText(String.valueOf(thongKe.cho));
        nhanSoMeo.setText(String.valueOf(thongKe.meo));
        nhanSoLoaiKhac.setText(String.valueOf(thongKe.tong - thongKe.cho - thongKe.meo));
    }

    // Tiện ích trích xuất dòng: giaTri(), layDongDaChon(), layMaThuCungDaChon().
    private String giaTri(String value) {
        return value == null ? "" : value;
    }

    // (ẩn/hiện nút tự động)
    private void capNhatTrangThaiNutHanhDong() {
        boolean coMotDongDuocChon = bangThuCung.getSelectedRowCount() == 1;
        nutXemHoSo.setEnabled(coMotDongDuocChon);
        nutChinhSua.setEnabled(coMotDongDuocChon);
        nutXoa.setEnabled(coMotDongDuocChon);
    }

    private int layDongDaChon() {
        if (bangThuCung.getSelectedRowCount() != 1)
            return -1;
        int dong = bangThuCung.getSelectedRow();
        return dong < 0 ? -1 : bangThuCung.convertRowIndexToModel(dong);
    }

    private String layMaThuCungDaChon() {
        int dong = layDongDaChon();
        return dong < 0 ? null : String.valueOf(bangThuCung.getModel().getValueAt(dong, 0));
    }

    // Xem
    private void xemDongDaChon() {
        String maThuCung = layMaThuCungDaChon();
        if (maThuCung == null)
            return;
        try {
            ThuCung_entity tc = service.timTheoMa(maThuCung);
            if (tc == null) {
                JOptionPane.showMessageDialog(this, "Không tìm thấy thú cưng.", "Cảnh báo",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            hienThiFormThuCung(tc, true, false);
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Chỉnh sửa
    private void chinhSuaDongDaChon() {
        String maThuCung = layMaThuCungDaChon();
        if (maThuCung == null)
            return;
        try {
            ThuCung_entity tc = service.timTheoMa(maThuCung);
            if (tc == null)
                return;
            hienThiFormThuCung(tc, false, true);
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Xóa
    private void xoaDongDaChon() {
        String maThuCung = layMaThuCungDaChon();
        if (maThuCung == null)
            return;
        int dong = layDongDaChon();
        String tenThuCung = String.valueOf(bangThuCung.getModel().getValueAt(dong, 1));
        if (JOptionPane.showConfirmDialog(this, "Xóa hồ sơ thú cưng \"" + tenThuCung + "\"?\nKhông thể hoàn tác.",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION) {
            try {
                if (service.xoa(maThuCung)) {
                    JOptionPane.showMessageDialog(this, "Đã xóa thành công.");
                    loadDataToTable();
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Không xóa được. Có thể thú cưng này đang có hóa đơn/đơn thuốc.", "Xóa thất bại",
                            JOptionPane.WARNING_MESSAGE);
                }
            } catch (RuntimeException e) {
                JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // hienThiFormThuCung() hiển thị thông tin thú cưng và chủ nuôi trong một hộp
    // thoại riêng.
    private void moFormThemThuCung() {
        hienThiFormThuCung(null, false, true);
    }

    private void hienThiFormThuCung(ThuCung_entity thuCung, boolean chiDoc, boolean luuDuoc) {
        try {
            List<KhachHang> dsKhach = service.taiKhachHang();
            if (dsKhach == null || dsKhach.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Cần có khách hàng trước.", "Cảnh báo",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            JTextField txtMa = new JTextField(
                    thuCung == null ? service.phatSinhMa(danhSachThuCung) : giaTri(thuCung.getMaTC()));
            txtMa.setEditable(false);
            JTextField txtTen = new JTextField(thuCung == null ? "" : giaTri(thuCung.getTenTC()));
            JComboBox<String> cboLoaiNhap = new JComboBox<>(new String[] { "Chó", "Mèo", "Thỏ", "Hamster", "Khác" });
            cboLoaiNhap.setEditable(true);
            if (thuCung != null)
                cboLoaiNhap.setSelectedItem(giaTri(thuCung.getLoai()));
            JComboBox<String> cboGioiTinh = new JComboBox<>(new String[] { "", "Đực", "Cái" });
            if (thuCung != null)
                cboGioiTinh.setSelectedItem(giaTri(thuCung.getGioiTinh()));
            JTextField txtNgaySinh = new JTextField(
                    thuCung == null || thuCung.getNgaySinh() == null ? ""
                            : DINH_DANG_NGAY.format(thuCung.getNgaySinh()));

            DefaultComboBoxModel<KhachHang> modelKhachHang = new DefaultComboBoxModel<>();
            for (KhachHang kh : dsKhach)
                modelKhachHang.addElement(kh);
            JComboBox<KhachHang> cboKhachHang = new JComboBox<>(modelKhachHang);
            cboKhachHang.setSelectedItem(null);
            cboKhachHang.setMaximumRowCount(8);
            cboKhachHang.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                        boolean isSelected, boolean cellHasFocus) {
                    super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    if (value instanceof KhachHang) {
                        KhachHang kh = (KhachHang) value;
                        setText(giaTri(kh.getHoTen()) + " (" + giaTri(kh.getMaKH()) + ") - " + giaTri(kh.getSdt()));
                    } else {
                        setText("Chọn khách hàng");
                    }
                    return this;
                }
            });
            if (thuCung != null && thuCung.getMaKH() != null) {
                for (KhachHang kh : dsKhach) {
                    if (thuCung.getMaKH().getMaKH().equals(kh.getMaKH())) {
                        cboKhachHang.setSelectedItem(kh);
                        break;
                    }
                }
            }
            JTextField txtChuHo = new JTextField(thuCung == null ? "" : giaTri(thuCung.getChuHo()));
            JTextField txtTimKhachHang = new OTimKiemGoiY("Nhập mã, tên, số điện thoại hoặc email...");
            JLabel lblSoKhachHang = new JLabel();

            boolean[] dangLocKhachHang = { false };
            cboKhachHang.addActionListener(e -> {
                if (dangLocKhachHang[0])
                    return;
                KhachHang kh = (KhachHang) cboKhachHang.getSelectedItem();
                if (kh != null)
                    txtChuHo.setText(giaTri(kh.getHoTen()));
            });

            Runnable locKhachHang = () -> {
                String tuKhoa = chuanHoaTimKhachHang(txtTimKhachHang.getText());
                KhachHang dangChon = (KhachHang) cboKhachHang.getSelectedItem();
                List<KhachHang> ketQua = new ArrayList<>();
                for (KhachHang kh : dsKhach) {
                    String thongTin = chuanHoaTimKhachHang(giaTri(kh.getMaKH()) + " "
                            + giaTri(kh.getHoTen()) + " " + giaTri(kh.getSdt()) + " "
                            + giaTri(kh.getEmail()) + " " + giaTri(kh.getDiaChi()));
                    if (tuKhoa.isEmpty() || thongTin.contains(tuKhoa))
                        ketQua.add(kh);
                }

                boolean giuLuaChon = dangChon != null && ketQua.stream()
                        .anyMatch(kh -> giaTri(kh.getMaKH()).equals(giaTri(dangChon.getMaKH())));
                dangLocKhachHang[0] = true;
                modelKhachHang.removeAllElements();
                for (KhachHang kh : ketQua)
                    modelKhachHang.addElement(kh);
                cboKhachHang.setSelectedItem(giuLuaChon ? dangChon : null);
                dangLocKhachHang[0] = false;

                if (!giuLuaChon && dangChon != null
                        && txtChuHo.getText().equals(giaTri(dangChon.getHoTen())))
                    txtChuHo.setText("");
                lblSoKhachHang.setText(ketQua.isEmpty()
                        ? "Không tìm thấy khách hàng phù hợp."
                        : "Tìm thấy " + ketQua.size() + " khách hàng. Chọn chủ nuôi trong danh sách.");
                if (!chiDoc && !tuKhoa.isEmpty() && !ketQua.isEmpty()) {
                    cboKhachHang.showPopup();
                } else if (cboKhachHang.isPopupVisible()) {
                    cboKhachHang.hidePopup();
                }
            };
            txtTimKhachHang.getDocument().addDocumentListener(new DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent e) {
                    locKhachHang.run();
                }

                @Override
                public void removeUpdate(DocumentEvent e) {
                    locKhachHang.run();
                }

                @Override
                public void changedUpdate(DocumentEvent e) {
                    locKhachHang.run();
                }
            });
            lblSoKhachHang.setText("Nhập thông tin khách hàng để lọc danh sách.");

            for (JComponent component : new JComponent[] {
                    txtMa, txtTen, cboLoaiNhap, cboGioiTinh, txtNgaySinh, txtTimKhachHang, cboKhachHang,
                    txtChuHo
            }) {
                component.setEnabled(!chiDoc);
                component.setFont(RangBuocGiaoDien.fontThuong(13));
                if (component instanceof JTextField) {
                    ((JTextField) component).setBorder(BorderFactory.createCompoundBorder(
                            new LineBorder(RangBuocGiaoDien.MAU_DUONG_VIEN, 1, true),
                            new EmptyBorder(8, 10, 8, 10)));
                } else if (component instanceof JComboBox<?>) {
                    component.setBorder(new LineBorder(RangBuocGiaoDien.MAU_DUONG_VIEN, 1, true));
                }
            }
            txtMa.setBackground(RangBuocGiaoDien.MAU_NEN_TRANG);
            txtMa.setForeground(RangBuocGiaoDien.MAU_CHU_PHU);
            cboLoaiNhap.setEditable(!chiDoc);

            JPanel cardThuCung = taoTheForm("THÔNG TIN THÚ CƯNG");
            themTruongForm(cardThuCung, "Mã thú cưng", txtMa);
            themTruongForm(cardThuCung, "Tên thú cưng *", txtTen);
            themTruongForm(cardThuCung, "Loài *", cboLoaiNhap);
            themTruongForm(cardThuCung, "Giới tính", cboGioiTinh);
            themTruongForm(cardThuCung, "Ngày sinh (dd/MM/yyyy)", txtNgaySinh);
            JTextArea txtDacDiemArea = new JTextArea(giaTri(thuCung == null ? null : thuCung.getDacDiemNhanDien()), 4,
                    20);
            txtDacDiemArea.setLineWrap(true);
            txtDacDiemArea.setWrapStyleWord(true);
            txtDacDiemArea.setFont(RangBuocGiaoDien.fontThuong(13));
            txtDacDiemArea.setEnabled(!chiDoc);
            txtDacDiemArea.setBorder(new EmptyBorder(8, 10, 8, 10));
            JScrollPane scrollDacDiem = new JScrollPane(txtDacDiemArea);
            scrollDacDiem.setBorder(new LineBorder(RangBuocGiaoDien.MAU_DUONG_VIEN, 1, true));
            themTruongForm(cardThuCung, "Đặc điểm nhận diện", scrollDacDiem);

            JPanel cardChuNuoi = taoTheForm("THÔNG TIN CHỦ NUÔI");
            themTruongForm(cardChuNuoi, "Tìm khách hàng", txtTimKhachHang);
            themTruongForm(cardChuNuoi, "Khách hàng (người đại diện) *", cboKhachHang);
            lblSoKhachHang.setFont(RangBuocGiaoDien.fontThuong(12));
            lblSoKhachHang.setForeground(RangBuocGiaoDien.MAU_CHU_PHU);
            lblSoKhachHang.setAlignmentX(Component.LEFT_ALIGNMENT);
            cardChuNuoi.add(lblSoKhachHang);
            cardChuNuoi.add(Box.createVerticalStrut(12));
            themTruongForm(cardChuNuoi, "Tên chủ nuôi *", txtChuHo);

            if (chiDoc) {
                txtDacDiemArea.setEditable(false);
            }

            JPanel noiDung = new JPanel(new GridLayout(1, 2, 18, 0));
            noiDung.setBackground(RangBuocGiaoDien.MAU_NEN_TRANG);
            noiDung.setBorder(new EmptyBorder(18, 22, 18, 22));
            noiDung.add(cardThuCung);
            noiDung.add(cardChuNuoi);

            JScrollPane cuonNoiDung = new JScrollPane(noiDung,
                    ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                    ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
            cuonNoiDung.setBorder(null);
            cuonNoiDung.getViewport().setBackground(RangBuocGiaoDien.MAU_NEN_TRANG);

            String tieuDe = chiDoc ? "Chi tiết hồ sơ thú cưng"
                    : thuCung == null ? "Thêm thú cưng mới" : "Cập nhật hồ sơ thú cưng";
            JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), tieuDe,
                    Dialog.ModalityType.APPLICATION_MODAL);
            dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
            dialog.setResizable(true);

            JPanel header = new JPanel(new BorderLayout(0, 5));
            header.setBackground(Color.WHITE);
            header.setBorder(new EmptyBorder(22, 26, 18, 26));
            JLabel lblTieuDe = new JLabel(tieuDe);
            lblTieuDe.setFont(RangBuocGiaoDien.fontDam(22));
            lblTieuDe.setForeground(RangBuocGiaoDien.MAU_CHU_CHINH);
            JLabel lblMoTa = new JLabel(chiDoc
                    ? "Thông tin thú cưng và khách hàng đại diện."
                    : "Nhập hồ sơ thú cưng, sau đó tìm và chọn đúng chủ nuôi.");
            lblMoTa.setFont(RangBuocGiaoDien.fontThuong(13));
            lblMoTa.setForeground(RangBuocGiaoDien.MAU_CHU_PHU);
            header.add(lblTieuDe, BorderLayout.NORTH);
            header.add(lblMoTa, BorderLayout.CENTER);

            JLabel lblLoi = new JLabel(" ");
            lblLoi.setFont(RangBuocGiaoDien.fontThuong(12));
            lblLoi.setForeground(RangBuocGiaoDien.MAU_NGUY_HIEM_CHU);
            JButton btnDong = taoNutForm(chiDoc ? "Đóng" : "Hủy", false);
            btnDong.addActionListener(e -> dialog.dispose());
            JButton btnLuu = taoNutForm("Lưu hồ sơ", true);
            btnLuu.setForeground(Color.BLACK);
            btnLuu.addActionListener(e -> {
                KhachHang kh = (KhachHang) cboKhachHang.getSelectedItem();
                if (kh == null) {
                    lblLoi.setText("Hãy tìm và chọn khách hàng làm chủ nuôi.");
                    return;
                }
                try {
                    String loai = String.valueOf(cboLoaiNhap.getSelectedItem()).trim();
                    boolean daLuu = service.luu(new HoSoThuCungService.ThongTinThuCung(
                            txtMa.getText(), thuCung == null, kh, txtTen.getText(), loai,
                            String.valueOf(cboGioiTinh.getSelectedItem()), txtNgaySinh.getText(),
                            txtChuHo.getText(), txtDacDiemArea.getText()));
                    if (!daLuu) {
                        lblLoi.setText("Không lưu được hồ sơ thú cưng. Vui lòng kiểm tra dữ liệu và thử lại.");
                        return;
                    }
                    dialog.dispose();
                    JOptionPane.showMessageDialog(this, "Lưu thành công.");
                    loadDataToTable();
                } catch (IllegalArgumentException ex) {
                    lblLoi.setText(ex.getMessage());
                }
            });

            JPanel footer = new JPanel(new BorderLayout(12, 0));
            footer.setBackground(Color.WHITE);
            footer.setBorder(new EmptyBorder(14, 26, 20, 26));
            JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            buttons.setOpaque(false);
            buttons.add(btnDong);
            if (luuDuoc)
                buttons.add(btnLuu);
            footer.add(lblLoi, BorderLayout.CENTER);
            footer.add(buttons, BorderLayout.EAST);

            dialog.getContentPane().setLayout(new BorderLayout());
            dialog.getContentPane().setBackground(RangBuocGiaoDien.MAU_NEN_TRANG);
            dialog.getContentPane().add(header, BorderLayout.NORTH);
            dialog.getContentPane().add(cuonNoiDung, BorderLayout.CENTER);
            dialog.getContentPane().add(footer, BorderLayout.SOUTH);
            dialog.getRootPane().setDefaultButton(luuDuoc ? btnLuu : btnDong);
            Rectangle vungHienThi = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
            int rong = Math.min(920, Math.max(760, vungHienThi.width - 40));
            int cao = Math.min(720, Math.max(560, vungHienThi.height - 40));
            dialog.setMinimumSize(new Dimension(Math.min(760, rong), Math.min(560, cao)));
            dialog.setSize(rong, cao);
            dialog.setLocationRelativeTo(this);
            dialog.setVisible(true);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Dữ liệu không hợp lệ", JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel taoTheForm(String tieuDe) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(RangBuocGiaoDien.MAU_DUONG_VIEN, 1, true),
                new EmptyBorder(20, 22, 18, 22)));
        JLabel lblTieuDe = new JLabel(tieuDe);
        lblTieuDe.setFont(RangBuocGiaoDien.fontDam(14));
        lblTieuDe.setForeground(RangBuocGiaoDien.MAU_CHU_DAO);
        lblTieuDe.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblTieuDe);
        card.add(Box.createVerticalStrut(18));
        return card;
    }

    private void themTruongForm(JPanel card, String tieuDe, JComponent component) {
        JLabel lbl = new JLabel(tieuDe);
        lbl.setFont(RangBuocGiaoDien.fontDam(12));
        lbl.setForeground(RangBuocGiaoDien.MAU_CHU_PHU);
        int chieuCao = component instanceof JScrollPane ? 110
                : component instanceof JPanel ? 92 : CHIEU_CAO_O_NHAP;
        component.setPreferredSize(new Dimension(220, chieuCao));
        component.setMaximumSize(new Dimension(Integer.MAX_VALUE, chieuCao));
        JPanel truong = new JPanel(new BorderLayout(0, 6));
        truong.setOpaque(false);
        truong.setAlignmentX(Component.LEFT_ALIGNMENT);
        truong.setMaximumSize(new Dimension(Integer.MAX_VALUE, chieuCao + lbl.getPreferredSize().height + 6));
        truong.add(lbl, BorderLayout.NORTH);
        truong.add(component, BorderLayout.CENTER);
        card.add(truong);
        card.add(Box.createVerticalStrut(14));
    }

    private JButton taoNutForm(String nhan, boolean nutChinh) {
        JButton button = new JButton(nhan);
        button.setFont(RangBuocGiaoDien.fontDam(13));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBackground(nutChinh ? RangBuocGiaoDien.MAU_CHU_DAO : Color.WHITE);
        button.setForeground(nutChinh ? Color.WHITE : RangBuocGiaoDien.MAU_CHU_CHINH);
        button.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(nutChinh ? RangBuocGiaoDien.MAU_CHU_DAO : RangBuocGiaoDien.MAU_DUONG_VIEN, 1, true),
                new EmptyBorder(9, 18, 9, 18)));
        return button;
    }

    private static String chuanHoaTimKhachHang(String giaTri) {
        return Normalizer.normalize(giaTri == null ? "" : giaTri, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").replace('đ', 'd').replace('Đ', 'D')
                .toLowerCase(Locale.ROOT).trim();
    }

    // Xuất danh sách thú cưng ra file CSV
    private void xuatDanhSach() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("danh-sach-thu-cung.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION)
            return;
        java.io.File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase(Locale.ROOT).endsWith(".csv"))
            file = new java.io.File(file.getParentFile(), file.getName() + ".csv");
        try {
            service.xuatDanhSach(file, daLoc);
            JOptionPane.showMessageDialog(this, "Xuất thành công.");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Lỗi xuất file.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Tạo nút liên kết (JButton) với màu chữ và hiệu ứng hover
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

    // --- LỚP NỘI BỘ ---
    public static class PanelBoTron extends JPanel {
        private final int banKinh;
        private final Color mauNen, mauVien;

        public PanelBoTron(LayoutManager boCuc, int banKinh, Color mauNen, Color mauVien) {
            super(boCuc);
            this.banKinh = banKinh;
            this.mauNen = mauNen;
            this.mauVien = mauVien;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            RangBuocGiaoDien.batKhuRangCua(g2);
            g2.setColor(mauNen);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, banKinh, banKinh);
            if (mauVien != null) {
                g2.setColor(mauVien);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, banKinh, banKinh);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class NutBoTron extends JButton {
        private final Color mauNen, mauReChuot, mauVien;
        private final int banKinh;
        private boolean dangReChuot = false;

        public NutBoTron(String chu, Color mauNen, Color mauReChuot, Color mauVien, Color mauChu, int banKinh) {
            super(chu);
            this.mauNen = mauNen;
            this.mauReChuot = mauReChuot;
            this.mauVien = mauVien;
            this.banKinh = banKinh;
            setForeground(mauChu);
            setFont(RangBuocGiaoDien.fontDam(13));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setMargin(new Insets(0, 0, 0, 0));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    dangReChuot = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    dangReChuot = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            RangBuocGiaoDien.batKhuRangCua(g2);
            g2.setColor(dangReChuot ? mauReChuot : mauNen);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, banKinh, banKinh);
            if (mauVien != null) {
                g2.setColor(mauVien);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, banKinh, banKinh);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class OTimKiemGoiY extends JTextField {
        private final String goiY;

        public OTimKiemGoiY(String goiY) {
            this.goiY = goiY;
            setFont(RangBuocGiaoDien.fontThuong(13));
            setForeground(RangBuocGiaoDien.MAU_CHU_CHINH);
            setBorder(BorderFactory.createCompoundBorder(new LineBorder(RangBuocGiaoDien.MAU_DUONG_VIEN, 1, true),
                    new EmptyBorder(0, 12, 0, 12)));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty() && !isFocusOwner()) {
                Graphics2D g2 = (Graphics2D) g.create();
                RangBuocGiaoDien.batKhuRangCua(g2);
                g2.setColor(RangBuocGiaoDien.MAU_CHU_GOI_Y);
                g2.setFont(getFont());
                Insets le = getInsets();
                int y = (getHeight() - g2.getFontMetrics().getHeight()) / 2 + g2.getFontMetrics().getAscent();
                g2.drawString(goiY, le.left, y);
                g2.dispose();
            }
        }
    }
}