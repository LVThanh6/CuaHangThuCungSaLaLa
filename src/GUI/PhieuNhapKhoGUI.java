package GUI;

import GUI.RangBuocGiaoDien;
import Service.PhieuNhapKhoService;
import Service.PhieuNhapKhoService.Dong;
import Service.PhieuNhapKhoService.CatalogItem;
import Service.PhieuNhapKhoService.Filter;
import Service.PhieuNhapKhoService.Phieu;
import Service.PhieuNhapKhoService.TrangThai;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.TableModelEvent;
import javax.swing.table.*;
import java.awt.*;
import java.awt.print.PrinterException;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class PhieuNhapKhoGUI extends JPanel {

    private static final String FONT = "Segoe UI";
    private static final DateTimeFormatter DF = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final DecimalFormat MONEY;
    static {
        DecimalFormatSymbols s = new DecimalFormatSymbols(Locale.US);
        s.setGroupingSeparator('.');
        MONEY = new DecimalFormat("#,##0", s);
    }

    private final Runnable onLapPhieuXuat;
    private final Runnable onTonKhoThayDoi;
    private final PhieuNhapKhoService service = new PhieuNhapKhoService();

    private java.util.List<Phieu> filtered = new ArrayList<>();
    private final java.util.List<Phieu> pageRows = new ArrayList<>();

    private LocalDate tuNgay, denNgay;
    private JTextField txtSearch;
    private RoundButton btnDate;
    private JComboBox<String> cboTrangThai;
    private JTable table;
    private DefaultTableModel model;
    private boolean daBaoLoiKetNoi;

    @Deprecated
    public PhieuNhapKhoGUI(Supplier<java.util.List<Object[]>> catalogSupplier,
            BiConsumer<String, Integer> stockUpdater,
            Runnable onLapPhieuXuat) {
        this(onLapPhieuXuat, null);
    }

    public PhieuNhapKhoGUI(Runnable onLapPhieuXuat, Runnable onTonKhoThayDoi) {
        this.onLapPhieuXuat = onLapPhieuXuat;
        this.onTonKhoThayDoi = onTonKhoThayDoi;

        setLayout(new BorderLayout(0, 14));
        setBackground(RangBuocGiaoDien.MAU_NEN_TRANG);
        setBorder(new EmptyBorder(16, 24, 24, 24));

        add(createHeader(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);

        reload(true);
    }

    public void taiLai() {
        service.refresh();
        reload(true);
    }

    private JComponent createHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        JLabel t = new JLabel("Phiếu nhập kho");
        t.setFont(new Font(FONT, Font.BOLD, 18));
        t.setForeground(RangBuocGiaoDien.MAU_CHU_CHINH);
        t.setAlignmentX(LEFT_ALIGNMENT);
        left.add(t);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        RoundButton btnLap = new RoundButton("Lập phiếu nhập", RangBuocGiaoDien.MAU_CHU_DAO, RangBuocGiaoDien.MAU_CHU_DAO, RangBuocGiaoDien.MAU_NEN_THE);
        RoundButton btnXuat = new RoundButton("Lập phiếu xuất", RangBuocGiaoDien.MAU_NEN_THE, RangBuocGiaoDien.MAU_CHU_DAO, RangBuocGiaoDien.MAU_CHU_DAO);
        btnLap.addActionListener(e -> lapPhieu());
        btnXuat.addActionListener(e -> {
            if (onLapPhieuXuat != null)
                onLapPhieuXuat.run();
        });
        right.add(btnLap);
        right.add(btnXuat);

        p.add(left, BorderLayout.WEST);
        p.add(right, BorderLayout.EAST);
        return p;
    }

    private JComponent createTablePanel() {
        RoundedPanel box = new RoundedPanel(12, RangBuocGiaoDien.MAU_NEN_THE, RangBuocGiaoDien.MAU_DUONG_VIEN);
        box.setLayout(new BorderLayout());

        txtSearch = new JTextField();
        txtSearch.putClientProperty("JTextField.placeholderText", "Tìm theo mã phiếu, nhân viên, NCC...");
        txtSearch.setPreferredSize(new Dimension(260, 34));
        txtSearch.setFont(new Font(FONT, Font.PLAIN, 12));
        txtSearch.getDocument().addDocumentListener(new SimpleDocListener(() -> reload(true)));

        btnDate = new RoundButton("Ngày lập: Tất cả", RangBuocGiaoDien.MAU_NEN_THE, RangBuocGiaoDien.MAU_DUONG_VIEN, RangBuocGiaoDien.MAU_CHU_CHINH);
        btnDate.setFont(new Font(FONT, Font.PLAIN, 12));
        btnDate.setPreferredSize(new Dimension(230, 34));
        btnDate.addActionListener(e -> showDateFilter());

        cboTrangThai = new JComboBox<>(new String[] {
                "Trạng thái: Tất cả", "Trạng thái: Chờ xác nhận", "Trạng thái: Đã xác nhận", "Trạng thái: Đã hủy" });
        cboTrangThai.setFont(new Font(FONT, Font.PLAIN, 12));
        cboTrangThai.setBackground(RangBuocGiaoDien.MAU_NEN_THE);
        cboTrangThai.setPreferredSize(new Dimension(180, 34));
        cboTrangThai.addActionListener(e -> reload(true));

        JPanel filterLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterLeft.setOpaque(false);
        filterLeft.add(txtSearch);
        filterLeft.add(btnDate);
        filterLeft.add(cboTrangThai);

        RoundButton btnXem = new RoundButton("Xem", RangBuocGiaoDien.MAU_NEN_THE, RangBuocGiaoDien.MAU_DUONG_VIEN, RangBuocGiaoDien.MAU_CHU_CHINH);
        RoundButton btnSua = new RoundButton("Sửa", RangBuocGiaoDien.MAU_NEN_THE, RangBuocGiaoDien.MAU_DUONG_VIEN, RangBuocGiaoDien.MAU_CHU_CHINH);
        RoundButton btnExport = new RoundButton("Xuất danh sách", RangBuocGiaoDien.MAU_NEN_THE, RangBuocGiaoDien.MAU_DUONG_VIEN, RangBuocGiaoDien.MAU_CHU_CHINH);

        btnXem.addActionListener(e -> {
            int sel = table.getSelectedRow();
            if (sel < 0) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn một phiếu nhập trong danh sách để xem.",
                        "Chưa chọn phiếu", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int mr = table.convertRowIndexToModel(sel);
            if (mr >= 0 && mr < pageRows.size())
                xemPhieu(pageRows.get(mr));
        });

        btnSua.addActionListener(e -> {
            int sel = table.getSelectedRow();
            if (sel < 0) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn một phiếu nhập trong danh sách để sửa.",
                        "Chưa chọn phiếu", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int mr = table.convertRowIndexToModel(sel);
            if (mr >= 0 && mr < pageRows.size())
                suaPhieu(pageRows.get(mr));
        });

        btnExport.addActionListener(e -> xuatDanhSach());

        JPanel filterRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filterRight.setOpaque(false);
        filterRight.add(btnXem);
        filterRight.add(btnSua);
        filterRight.add(btnExport);

        JPanel filter = new JPanel(new BorderLayout());
        filter.setOpaque(false);
        filter.setBorder(new EmptyBorder(14, 16, 14, 16));
        filter.add(filterLeft, BorderLayout.WEST);
        filter.add(filterRight, BorderLayout.EAST);

        String[] cols = { "Mã phiếu nhập", "Ngày lập", "Nhân viên", "Nhà cung cấp",
                "Số lượng mặt hàng", "Tổng giá trị", "Trạng thái" };
        model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        table = new JTable(model);
        table.setRowHeight(42);
        table.setFont(new Font(FONT, Font.PLAIN, 12));
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(RangBuocGiaoDien.MAU_LUOI_BANG);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(RangBuocGiaoDien.MAU_CHU_DAO_NHAT);
        table.setSelectionForeground(RangBuocGiaoDien.MAU_CHU_CHINH);
        table.setFillsViewportHeight(true);
        table.setFocusable(false);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        JTableHeader h = table.getTableHeader();
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(0, 36));
        h.setDefaultRenderer(new HeaderRenderer(4, 5));

        table.getColumnModel().getColumn(0).setCellRenderer(new Cell(RangBuocGiaoDien.MAU_CHU_DAO, Font.BOLD, SwingConstants.LEFT, false));
        table.getColumnModel().getColumn(1)
                .setCellRenderer(new Cell(RangBuocGiaoDien.MAU_CHU_CHINH, Font.PLAIN, SwingConstants.LEFT, false));
        table.getColumnModel().getColumn(2)
                .setCellRenderer(new Cell(RangBuocGiaoDien.MAU_CHU_CHINH, Font.PLAIN, SwingConstants.LEFT, false));
        table.getColumnModel().getColumn(3)
                .setCellRenderer(new Cell(RangBuocGiaoDien.MAU_CHU_CHINH, Font.PLAIN, SwingConstants.LEFT, false));
        table.getColumnModel().getColumn(4)
                .setCellRenderer(new Cell(RangBuocGiaoDien.MAU_CHU_CHINH, Font.PLAIN, SwingConstants.RIGHT, false));
        table.getColumnModel().getColumn(5)
                .setCellRenderer(new Cell(RangBuocGiaoDien.MAU_CHU_CHINH, Font.PLAIN, SwingConstants.RIGHT, true));
        table.getColumnModel().getColumn(6).setCellRenderer(new StatusRenderer());
        int[] widths = { 100, 100, 130, 220, 120, 120, 120 };
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        filterRight.add(createTableZoomControls(table));

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, RangBuocGiaoDien.MAU_DUONG_VIEN));
        sp.getViewport().setBackground(RangBuocGiaoDien.MAU_NEN_THE);
        sp.getVerticalScrollBar().setUnitIncrement(16);

        box.add(filter, BorderLayout.NORTH);
        box.add(sp, BorderLayout.CENTER);
        return box;
    }

    private void reload(boolean resetPage) {
        int stIdx = cboTrangThai.getSelectedIndex();
        TrangThai[] stMap = { null, TrangThai.CHO_XAC_NHAN, TrangThai.DA_XAC_NHAN, TrangThai.DA_HUY };
        filtered = service.loc(new Filter(txtSearch.getText(), stMap[stIdx], tuNgay, denNgay));

        model.setRowCount(0);
        pageRows.clear();
        for (int i = 0; i < filtered.size(); i++) {
            Phieu p = filtered.get(i);
            pageRows.add(p);
            model.addRow(new Object[] {
                    p.so,
                    p.ngay.format(DF),
                    p.nhanVien,
                    p.nhaCungCap,
                    p.dong.size(),
                    PhieuNhapKhoService.tongTien(p),
                    p.tt.text
            });
        }

        if (!service.isConnected() && !daBaoLoiKetNoi) {
            daBaoLoiKetNoi = true;
            JOptionPane.showMessageDialog(this, "Không kết nối được CSDL SALALA - hãy kiểm tra SQL Server",
                    "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
        } else if (service.isConnected()) {
            daBaoLoiKetNoi = false;
        }
    }

    private void showDateFilter() {
        JTextField from = new JTextField(tuNgay == null ? "" : tuNgay.format(DF), 10);
        JTextField to = new JTextField(denNgay == null ? "" : denNgay.format(DF), 10);
        JPanel p = new JPanel(new GridLayout(0, 2, 8, 8));
        p.add(new JLabel("Từ ngày (dd/MM/yyyy)"));
        p.add(from);
        p.add(new JLabel("Đến ngày (dd/MM/yyyy)"));
        p.add(to);
        p.add(new JLabel(""));
        p.add(new JLabel("Để trống = không giới hạn"));
        int ok = JOptionPane.showConfirmDialog(this, p, "Lọc theo ngày lập",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION)
            return;
        try {
            LocalDate f = PhieuNhapKhoService.parseDate(from.getText(), DF);
            LocalDate t = PhieuNhapKhoService.parseDate(to.getText(), DF);
            String rangeError = PhieuNhapKhoService.validateDateRange(f, t);
            if (rangeError != null) {
                JOptionPane.showMessageDialog(this, rangeError, "Lỗi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            tuNgay = f;
            denNgay = t;
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Ngày không hợp lệ (định dạng dd/MM/yyyy).", "Lỗi",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        String text;
        if (tuNgay == null && denNgay == null)
            text = "Ngày lập: Tất cả";
        else if (tuNgay != null && denNgay != null)
            text = "Ngày lập: " + tuNgay.format(DF) + " – " + denNgay.format(DF);
        else if (tuNgay != null)
            text = "Ngày lập: từ " + tuNgay.format(DF);
        else
            text = "Ngày lập: đến " + denNgay.format(DF);
        btnDate.setText(text);
        reload(true);
    }

    private void lapPhieu() {
        Phieu p = openEditor(null);
        if (p != null) {
            if (!service.add(p)) {
                JOptionPane.showMessageDialog(this, "Không lưu được phiếu nhập vào CSDL. Xem chi tiết lỗi ở console.",
                        "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
            }
            reload(true);
        }
    }

    private void xemPhieu(Phieu p) {
        openDetail(p);
    }

    private void suaPhieu(Phieu p) {
        if (p.tt != TrangThai.CHO_XAC_NHAN) {
            JOptionPane.showMessageDialog(this, "Chỉ sửa được phiếu đang ở trạng thái Chờ xác nhận.", "Không thể sửa",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Phieu np = openEditor(p);
        if (np != null) {
            if (!service.update(p, np)) {
                JOptionPane.showMessageDialog(this,
                        "Không cập nhật được phiếu (phiếu đã đổi trạng thái hoặc lỗi CSDL).",
                        "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
            }
            reload(false);
        }
    }

    private void openDetail(Phieu p) {
        JDialog d = new JDialog(SwingUtilities.getWindowAncestor(this),
                "Chi tiết phiếu nhập: " + p.so, Dialog.ModalityType.APPLICATION_MODAL);

        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.setBorder(new EmptyBorder(14, 18, 12, 18));
        content.setBackground(RangBuocGiaoDien.MAU_NEN_THE);

        JPanel info = new JPanel(new GridLayout(2, 2, 16, 8));
        info.setOpaque(false);
        info.add(detailItem("Số phiếu", p.so));
        info.add(detailItem("Ngày lập", p.ngay.format(DF)));
        info.add(detailItem("Nhân viên lập", p.nhanVien));
        info.add(detailItem("Nhà cung cấp", p.nhaCungCap));

        String[] cols = { "Tên vật tư", "Đơn vị", "SL", "Đơn giá", "Thành tiền" };
        DefaultTableModel m = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        for (Dong dItem : p.dong) {
            m.addRow(new Object[] { dItem.ten, dItem.donVi, dItem.sl, MONEY.format(dItem.donGia) + " đ",
                    MONEY.format(PhieuNhapKhoService.thanhTien(dItem)) + " đ" });
        }
        JTable tbl = new JTable(m);
        tbl.setRowHeight(30);
        tbl.setFont(new Font(FONT, Font.PLAIN, 12));
        JPanel tableArea = new JPanel(new BorderLayout(0, 4));
        tableArea.setOpaque(false);
        tableArea.add(createTableZoomControls(tbl), BorderLayout.NORTH);
        tableArea.add(new JScrollPane(tbl), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        JLabel lblSum = new JLabel("Tổng số lượng: " + PhieuNhapKhoService.tongSoLuong(p)
                + "    Tổng giá trị: " + MONEY.format(PhieuNhapKhoService.tongTien(p)) + " đ");
        lblSum.setFont(new Font(FONT, Font.BOLD, 13));
        lblSum.setForeground(RangBuocGiaoDien.MAU_CHU_DAO);
        bottom.add(lblSum, BorderLayout.WEST);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        btnBar.setOpaque(false);

        RoundButton btnXN = new RoundButton("Xác nhận & Cập nhật tồn", RangBuocGiaoDien.MAU_CHU_DAO, RangBuocGiaoDien.MAU_CHU_DAO, RangBuocGiaoDien.MAU_NEN_THE);
        RoundButton btnHuyP = new RoundButton("Hủy phiếu", RangBuocGiaoDien.MAU_NEN_THE, RangBuocGiaoDien.MAU_NGUY_HIEM_CHAM, RangBuocGiaoDien.MAU_NGUY_HIEM_CHU);
        RoundButton btnIn = new RoundButton("In / Xuất", RangBuocGiaoDien.MAU_NEN_THE, RangBuocGiaoDien.MAU_DUONG_VIEN, RangBuocGiaoDien.MAU_CHU_CHINH);
        RoundButton btnDong = new RoundButton("Đóng", RangBuocGiaoDien.MAU_NEN_THE, RangBuocGiaoDien.MAU_DUONG_VIEN, RangBuocGiaoDien.MAU_CHU_CHINH);

        boolean cho = p.tt == TrangThai.CHO_XAC_NHAN;
        btnXN.setEnabled(cho);
        btnHuyP.setEnabled(cho);

        btnXN.addActionListener(e -> {
            if (p.dong.isEmpty()) {
                JOptionPane.showMessageDialog(d, "Phiếu chưa có vật tư nào.", "Lỗi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int ok = JOptionPane.showConfirmDialog(d,
                    "Xác nhận phiếu nhập " + p.so + " và cộng "
                            + PhieuNhapKhoService.tongSoLuong(p) + " đơn vị vào tồn kho?",
                    "Xác nhận nhập kho", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (ok != JOptionPane.YES_OPTION)
                return;

            if (!service.confirm(p)) {
                JOptionPane.showMessageDialog(d, "Không xác nhận được phiếu (phiếu đã đổi trạng thái hoặc lỗi CSDL).",
                        "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
                reload(false);
                return;
            }
            if (onTonKhoThayDoi != null)
                onTonKhoThayDoi.run();
            reload(false);
            JOptionPane.showMessageDialog(d, "Đã xác nhận phiếu nhập và cập nhật tồn kho thành công.", "Thành công",
                    JOptionPane.INFORMATION_MESSAGE);
            d.dispose();
        });

        btnHuyP.addActionListener(e -> {
            int ok = JOptionPane.showConfirmDialog(d,
                    "Hủy phiếu nhập " + p.so + "? Thao tác này không thể hoàn tác.",
                    "Hủy phiếu nhập", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (ok != JOptionPane.YES_OPTION)
                return;
            if (!service.cancel(p)) {
                JOptionPane.showMessageDialog(d, "Không hủy được phiếu (phiếu đã đổi trạng thái hoặc lỗi CSDL).",
                        "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
            }
            reload(false);
            d.dispose();
        });

        btnIn.addActionListener(e -> xuatIn(p, d));
        btnDong.addActionListener(e -> d.dispose());

        btnBar.add(btnXN);
        btnBar.add(btnHuyP);
        btnBar.add(btnIn);
        btnBar.add(btnDong);

        content.add(info, BorderLayout.NORTH);
        content.add(tableArea, BorderLayout.CENTER);
        content.add(bottom, BorderLayout.SOUTH);

        d.setLayout(new BorderLayout());
        d.add(content, BorderLayout.CENTER);
        d.add(btnBar, BorderLayout.SOUTH);
        centerDialogOnScreen(d, 720, 500);
        d.setVisible(true);
    }

    private JPanel detailItem(String label, String value) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel l = new JLabel(label);
        l.setFont(new Font(FONT, Font.PLAIN, 11));
        l.setForeground(RangBuocGiaoDien.MAU_CHU_PHU);
        JLabel v = new JLabel(value);
        v.setFont(new Font(FONT, Font.BOLD, 12));
        v.setForeground(RangBuocGiaoDien.MAU_CHU_CHINH);
        p.add(l);
        p.add(Box.createVerticalStrut(2));
        p.add(v);
        return p;
    }

    private Phieu openEditor(Phieu src) {
        final java.util.List<CatalogItem> catalog = service.getCatalog();
        final Phieu[] result = { null };

        JDialog d = new JDialog(SwingUtilities.getWindowAncestor(this),
                src == null ? "Lập phiếu nhập" : "Sửa phiếu nhập", Dialog.ModalityType.APPLICATION_MODAL);

        JTextField txtSo = new JTextField(src == null ? service.taoMaPhieuMoi() : src.so);
        txtSo.setEditable(false);
        txtSo.setBackground(RangBuocGiaoDien.MAU_TIEU_DE_BANG);
        JTextField txtNgay = new JTextField((src == null ? LocalDate.now() : src.ngay).format(DF));
        String[] nhanVienDangNhap = src == null ? service.getNhanVienDangNhap() : null;
        if (src == null && nhanVienDangNhap == null) {
            JOptionPane.showMessageDialog(this,
                    "Tài khoản đang đăng nhập chưa được liên kết với hồ sơ nhân viên nên không thể lập phiếu nhập.",
                    "Không thể lập phiếu", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        String maNguoiLap = src == null ? nhanVienDangNhap[0] : src.maNV;
        String tenNguoiLap = src == null ? nhanVienDangNhap[1] : src.nhanVien;
        JTextField txtNV = new JTextField(maNguoiLap + " - " + tenNguoiLap);
        txtNV.setEditable(false);
        txtNV.setBackground(RangBuocGiaoDien.MAU_TIEU_DE_BANG);

        final java.util.List<String[]> dsNCC = service.getNhaCungCapOptions();
        TimKiemComboBox<String[]> cboNCC = new TimKiemComboBox<>(dsNCC,
                r -> r[0] + " - " + r[1], r -> r[0] + " " + r[1],
                "Tìm nhà cung cấp theo mã / tên", "nhà cung cấp");
        if (src != null) {
            for (String[] supplier : dsNCC) {
                if (supplier[0].equals(src.maNCC)) {
                    cboNCC.setSelectedValue(supplier);
                    break;
                }
            }
        } else {
            cboNCC.setSelectedValue(null);
        }
        JTextField txtGhiChu = new JTextField(src == null ? "" : src.ghiChu);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(0, 2, 0, 2));
        addFormPair(form, 0, "Mã phiếu nhập", txtSo, "Ngày nhập * (dd/MM/yyyy)", txtNgay);
        addFormPair(form, 1, "Người lập phiếu", txtNV, "Ghi chú", txtGhiChu);
        addFormFullRow(form, 2, "Nhà cung cấp *", cboNCC);
        JPanel formCard = createDialogCard("Thông tin phiếu nhập",
                "Các trường có dấu * là bắt buộc. Người lập lấy từ tài khoản hiện tại.", form);

        DefaultTableModel m = new DefaultTableModel(
                new String[] { "Mã VT", "Tên vật tư", "Đơn vị", "SL", "Đơn giá", "Thành tiền" }, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return c == 3 || c == 4;
            }

            @Override
            public Class<?> getColumnClass(int c) {
                return c == 3 ? Integer.class : (c >= 4 ? Long.class : String.class);
            }
        };
        JTable t = new JTable(m);
        styleDetailTable(t);

        m.addTableModelListener(e -> {
            if (e.getType() == TableModelEvent.UPDATE && (e.getColumn() == 3 || e.getColumn() == 4)) {
                int r = e.getFirstRow();
                if (r >= 0 && r < m.getRowCount()) {
                    int sl = ((Number) m.getValueAt(r, 3)).intValue();
                    long gia = ((Number) m.getValueAt(r, 4)).longValue();
                    m.setValueAt(PhieuNhapKhoService.thanhTien(new Dong("", "", "", sl, gia)), r, 5);
                }
            }
        });

        if (src != null) {
            for (Dong dg : src.dong) {
                m.addRow(new Object[] { dg.ma, dg.ten, dg.donVi, dg.sl, dg.donGia,
                        PhieuNhapKhoService.thanhTien(dg) });
            }
        }

        TimKiemComboBox<CatalogItem> cboVT = new TimKiemComboBox<>(catalog,
                item -> item.getMa() + " - " + item.getTen(),
                item -> item.getMa() + " " + item.getTen(),
                "Tìm vật tư theo mã / tên", "vật tư");
        JSpinner spSL = new JSpinner(new SpinnerNumberModel(1, 1, 999999, 1));
        JTextField txtGia = new JTextField(9);
        styleInput(txtGia);
        styleInput(spSL);
        Runnable fillGia = () -> {
            CatalogItem item = cboVT.getSelectedValue();
            txtGia.setText(item == null ? "" : String.valueOf(item.getGiaNhap()));
        };
        cboVT.addActionListener(e -> fillGia.run());
        fillGia.run();

        RoundButton btnThem = new RoundButton("Thêm vào phiếu", RangBuocGiaoDien.MAU_CHU_DAO,
                RangBuocGiaoDien.MAU_CHU_DAO, RangBuocGiaoDien.MAU_NEN_THE);
        RoundButton btnXoa = new RoundButton("Xóa dòng chọn", RangBuocGiaoDien.MAU_NEN_THE,
                RangBuocGiaoDien.MAU_DUONG_VIEN, RangBuocGiaoDien.MAU_CHU_CHINH);
        btnThem.setBorder(new EmptyBorder(5, 18, 5, 18));
        btnXoa.setBorder(new EmptyBorder(5, 18, 5, 18));
        btnThem.addActionListener(e -> {
            CatalogItem item = cboVT.getSelectedValue();
            if (item == null) {
                JOptionPane.showMessageDialog(d, "Hãy tìm kiếm và chọn vật tư trước khi thêm vào phiếu.",
                        "Chưa chọn vật tư", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Long parsedPrice = PhieuNhapKhoService.parsePrice(txtGia.getText());
            if (parsedPrice == null) {
                JOptionPane.showMessageDialog(d, "Đơn giá không hợp lệ.", "Lỗi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            long gia = parsedPrice;
            int sl = (Integer) spSL.getValue();
            java.util.List<Dong> lines = linesFromModel(m);
            service.mergeLine(lines, service.taoDong(item, sl, gia));
            replaceModelRows(m, lines);
        });
        btnXoa.addActionListener(e -> {
            if (t.isEditing())
                t.getCellEditor().stopCellEditing();
            int r = t.getSelectedRow();
            if (r >= 0)
                m.removeRow(r);
        });

        JLabel lblChonVatTu = new JLabel("Tìm và chọn vật tư");
        lblChonVatTu.setFont(RangBuocGiaoDien.fontDam(12));
        lblChonVatTu.setForeground(RangBuocGiaoDien.MAU_CHU_CHINH);
        JPanel addControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        addControls.setOpaque(false);
        addControls.add(createCompactField("Số lượng nhập *", spSL));
        addControls.add(createCompactField("Đơn giá nhập (₫) *", txtGia));
        addControls.add(createCompactAction(btnThem));
        addControls.add(createCompactAction(btnXoa));

        JPanel detailBody = new JPanel(new BorderLayout(0, 6));
        JPanel detailTop = new JPanel(new BorderLayout(0, 4));
        detailTop.setOpaque(false);
        detailTop.add(lblChonVatTu, BorderLayout.NORTH);
        detailTop.add(cboVT, BorderLayout.CENTER);
        detailTop.add(addControls, BorderLayout.SOUTH);
        detailBody.setOpaque(false);
        detailBody.add(detailTop, BorderLayout.NORTH);
        JScrollPane tableScroll = new JScrollPane(t);
        tableScroll.setPreferredSize(new Dimension(0, 145));
        tableScroll.setBorder(BorderFactory.createLineBorder(RangBuocGiaoDien.MAU_DUONG_VIEN));
        tableScroll.getViewport().setBackground(Color.WHITE);
        detailBody.add(tableScroll, BorderLayout.CENTER);
        JPanel detailCard = createDialogCard("Chi tiết vật tư nhập",
                "Chọn vật tư theo mã hoặc tên, sau đó nhập số lượng và đơn giá.", detailBody);

        JButton btnLuu = new RoundButton(src == null ? "Lập phiếu" : "Lưu thay đổi", RangBuocGiaoDien.MAU_CHU_DAO, RangBuocGiaoDien.MAU_CHU_DAO, RangBuocGiaoDien.MAU_NEN_THE);
        JButton btnHuy = new RoundButton("Hủy", RangBuocGiaoDien.MAU_NEN_THE, RangBuocGiaoDien.MAU_DUONG_VIEN, RangBuocGiaoDien.MAU_CHU_CHINH);
        btnLuu.setBorder(new EmptyBorder(6, 18, 6, 18));
        btnHuy.setBorder(new EmptyBorder(6, 18, 6, 18));
        btnHuy.addActionListener(e -> d.dispose());
        btnLuu.addActionListener(e -> {
            if (t.isEditing())
                t.getCellEditor().stopCellEditing();
            LocalDate ngay;
            try {
                ngay = PhieuNhapKhoService.parseDate(txtNgay.getText(), DF);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(d, "Ngày lập không hợp lệ (định dạng dd/MM/yyyy).", "Lỗi",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            String[] supplier = cboNCC.getSelectedValue();
            String maNCC = supplier == null ? "" : supplier[0];
            java.util.List<Dong> lines = linesFromModel(m);
            String validationError = service.validate(new PhieuNhapKhoService.Draft(ngay, maNCC, lines));
            if (validationError != null) {
                JOptionPane.showMessageDialog(d, validationError, "Lỗi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Phieu p = src == null ? new Phieu() : src;
            p.so = txtSo.getText().trim();
            p.ngay = ngay;
            p.maNV = maNguoiLap;
            p.nhanVien = tenNguoiLap;
            p.maNCC = maNCC;
            p.nhaCungCap = supplier[1];
            p.ghiChu = txtGhiChu.getText().trim();
            p.dong = lines;
            result[0] = p;
            d.dispose();
        });

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 7));
        btns.setBackground(Color.WHITE);
        btns.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, RangBuocGiaoDien.MAU_DUONG_VIEN));
        btns.add(btnHuy);
        btns.add(btnLuu);

        JPanel content = new JPanel(new BorderLayout(0, 8));
        content.setBackground(RangBuocGiaoDien.MAU_NEN_TRANG);
        content.setBorder(new EmptyBorder(10, 14, 10, 14));
        content.add(formCard, BorderLayout.NORTH);
        content.add(detailCard, BorderLayout.CENTER);
        JPanel header = createDialogHeader("Phiếu nhập kho",
                src == null ? "Tạo phiếu nhập mới" : "Cập nhật thông tin phiếu nhập");
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(RangBuocGiaoDien.MAU_NEN_TRANG);
        root.add(header, BorderLayout.NORTH);
        root.add(content, BorderLayout.CENTER);
        root.add(btns, BorderLayout.SOUTH);
        d.setContentPane(root);
        centerDialogOnScreen(d, 860, 610);
        d.setVisible(true);

        return result[0];
    }

    static void centerDialogOnScreen(JDialog d, int preferredWidth, int preferredHeight) {
        Rectangle bounds = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int width = Math.min(preferredWidth, Math.max(640, bounds.width - 32));
        int height = Math.min(preferredHeight, Math.max(460, bounds.height - 32));
        d.setSize(width, height);
        d.setMinimumSize(new Dimension(Math.min(720, width), Math.min(480, height)));
        int x = bounds.x + (bounds.width - width) / 2;
        int y = bounds.y + (bounds.height - height) / 2;
        d.setLocation(x, y);
    }

    private static void addFormPair(JPanel form, int row,
            String leftLabel, JComponent leftComp,
            String rightLabel, JComponent rightComp) {
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridy = row;
        gc.insets = new Insets(3, 0, 3, 8);
        gc.anchor = GridBagConstraints.WEST;

        gc.gridx = 0;
        gc.weightx = 0;
        JLabel lblLeft = new JLabel(leftLabel);
        lblLeft.setFont(RangBuocGiaoDien.fontDam(12));
        lblLeft.setForeground(RangBuocGiaoDien.MAU_CHU_CHINH);
        form.add(lblLeft, gc);

        gc.gridx = 1;
        gc.weightx = 0.5;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(3, 0, 3, 14);
        styleInput(leftComp);
        leftComp.setPreferredSize(new Dimension(210, 28));
        form.add(leftComp, gc);

        gc.gridx = 2;
        gc.weightx = 0;
        gc.fill = GridBagConstraints.NONE;
        gc.insets = new Insets(3, 0, 3, 8);
        JLabel lblRight = new JLabel(rightLabel);
        lblRight.setFont(RangBuocGiaoDien.fontDam(12));
        lblRight.setForeground(RangBuocGiaoDien.MAU_CHU_CHINH);
        form.add(lblRight, gc);

        gc.gridx = 3;
        gc.weightx = 0.5;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(3, 0, 3, 0);
        styleInput(rightComp);
        rightComp.setPreferredSize(new Dimension(210, 28));
        form.add(rightComp, gc);
    }

    private static void addFormFullRow(JPanel form, int row, String label, JComponent comp) {
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridy = row;
        gc.insets = new Insets(3, 0, 3, 8);
        gc.anchor = GridBagConstraints.WEST;
        gc.gridx = 0;
        gc.weightx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(RangBuocGiaoDien.fontDam(12));
        lbl.setForeground(RangBuocGiaoDien.MAU_CHU_CHINH);
        form.add(lbl, gc);

        gc.gridx = 1;
        gc.gridwidth = 3;
        gc.weightx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(3, 0, 3, 0);
        styleInput(comp);
        comp.setPreferredSize(new Dimension(520, comp instanceof TimKiemComboBox<?> ? 42 : 28));
        form.add(comp, gc);
    }

    private static JPanel createDialogHeader(String title, String subtitle) {
        JPanel header = new JPanel(new BorderLayout(0, 2));
        header.setBackground(RangBuocGiaoDien.MAU_CHU_DAO);
        header.setBorder(new EmptyBorder(10, 18, 10, 18));
        JLabel heading = new JLabel(title);
        heading.setFont(RangBuocGiaoDien.fontDam(17));
        heading.setForeground(Color.WHITE);
        JLabel hint = new JLabel(subtitle);
        hint.setFont(RangBuocGiaoDien.fontThuong(11));
        hint.setForeground(RangBuocGiaoDien.MAU_CHU_DAO_NHAT);
        header.add(heading, BorderLayout.NORTH);
        header.add(hint, BorderLayout.CENTER);
        return header;
    }

    private static JPanel createDialogCard(String title, String subtitle, JComponent body) {
        RoundedPanel card = new RoundedPanel(12, Color.WHITE, RangBuocGiaoDien.MAU_DUONG_VIEN);
        card.setLayout(new BorderLayout());
        JPanel inside = new JPanel(new BorderLayout(0, 6));
        inside.setOpaque(false);
        inside.setBorder(new EmptyBorder(9, 14, 10, 14));
        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(RangBuocGiaoDien.fontDam(13));
        titleLabel.setForeground(RangBuocGiaoDien.MAU_CHU_CHINH);
        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(RangBuocGiaoDien.fontThuong(11));
        subtitleLabel.setForeground(RangBuocGiaoDien.MAU_CHU_PHU);
        heading.add(titleLabel);
        heading.add(Box.createVerticalStrut(2));
        heading.add(subtitleLabel);
        inside.add(heading, BorderLayout.NORTH);
        inside.add(body, BorderLayout.CENTER);
        card.add(inside, BorderLayout.CENTER);
        return card;
    }

    private static JPanel createCompactField(String label, JComponent input) {
        JPanel field = new JPanel(new BorderLayout(0, 3));
        field.setOpaque(false);
        JLabel caption = new JLabel(label);
        caption.setFont(RangBuocGiaoDien.fontDam(11));
        caption.setForeground(RangBuocGiaoDien.MAU_CHU_PHU);
        styleInput(input);
        input.setPreferredSize(new Dimension(input instanceof JSpinner ? 95 : 140, 28));
        field.add(caption, BorderLayout.NORTH);
        field.add(input, BorderLayout.CENTER);
        return field;
    }

    private static JPanel createCompactAction(JButton button) {
        JPanel field = new JPanel(new BorderLayout(0, 3));
        field.setOpaque(false);
        JLabel spacer = new JLabel(" ");
        spacer.setFont(RangBuocGiaoDien.fontDam(11));
        Dimension buttonSize = button.getPreferredSize();
        button.setPreferredSize(new Dimension(Math.max(buttonSize.width + 12, 145), 28));
        field.add(spacer, BorderLayout.NORTH);
        field.add(button, BorderLayout.CENTER);
        return field;
    }

    private static void styleInput(JComponent input) {
        input.setFont(RangBuocGiaoDien.fontThuong(12));
        input.setForeground(RangBuocGiaoDien.MAU_CHU_CHINH);
        if (input instanceof JTextField) {
            ((JTextField) input).setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(RangBuocGiaoDien.MAU_DUONG_VIEN, 1, true),
                    new EmptyBorder(0, 9, 0, 9)));
        } else if (input instanceof JComboBox<?>) {
            input.setBackground(Color.WHITE);
            input.setBorder(BorderFactory.createLineBorder(RangBuocGiaoDien.MAU_DUONG_VIEN, 1, true));
        } else if (input instanceof JSpinner) {
            input.setBorder(BorderFactory.createLineBorder(RangBuocGiaoDien.MAU_DUONG_VIEN, 1, true));
        }
    }

    private static void styleDetailTable(JTable table) {
        table.setRowHeight(28);
        table.setFont(RangBuocGiaoDien.fontThuong(12));
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(RangBuocGiaoDien.MAU_DUONG_VIEN);
        table.setSelectionBackground(RangBuocGiaoDien.MAU_CHU_DAO_NHAT);
        table.setSelectionForeground(RangBuocGiaoDien.MAU_CHU_CHINH);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setPreferredSize(new Dimension(0, 30));
        table.getTableHeader().setBackground(RangBuocGiaoDien.MAU_TIEU_DE_BANG);
        table.getTableHeader().setForeground(RangBuocGiaoDien.MAU_CHU_PHU);
        table.getTableHeader().setFont(RangBuocGiaoDien.fontDam(11));
        table.getTableHeader().setReorderingAllowed(false);
    }

    static JPanel createTableZoomControls(JTable table) {
        final int[] zoom = { 100 };
        final int baseRowHeight = table.getRowHeight();
        final Font baseFont = table.getFont();
        final JTableHeader header = table.getTableHeader();
        final Font baseHeaderFont = header.getFont();
        final int baseHeaderWidth = header.getPreferredSize().width;
        final int baseHeaderHeight = header.getPreferredSize().height;

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        controls.setOpaque(false);
        JLabel zoomLabel = new JLabel("100%");
        zoomLabel.setFont(RangBuocGiaoDien.fontThuong(11));
        zoomLabel.setForeground(RangBuocGiaoDien.MAU_CHU_PHU);

        RoundButton smaller = new RoundButton("A-", RangBuocGiaoDien.MAU_NEN_THE,
                RangBuocGiaoDien.MAU_DUONG_VIEN, RangBuocGiaoDien.MAU_CHU_CHINH);
        RoundButton larger = new RoundButton("A+", RangBuocGiaoDien.MAU_NEN_THE,
                RangBuocGiaoDien.MAU_DUONG_VIEN, RangBuocGiaoDien.MAU_CHU_CHINH);
        for (RoundButton button : new RoundButton[] { smaller, larger }) {
            button.setFont(RangBuocGiaoDien.fontDam(10));
            button.setPreferredSize(new Dimension(38, 26));
        }
        smaller.setToolTipText("Thu nhỏ nội dung bảng");
        larger.setToolTipText("Phóng to nội dung bảng");

        Runnable applyZoom = () -> {
            float scale = zoom[0] / 100f;
            table.putClientProperty("salala.tableZoom", scale);
            table.setFont(baseFont.deriveFont(baseFont.getSize2D() * scale));
            table.setRowHeight(Math.max(20, Math.round(baseRowHeight * scale)));
            header.setFont(baseHeaderFont.deriveFont(baseHeaderFont.getSize2D() * scale));
            header.setPreferredSize(new Dimension(baseHeaderWidth,
                    Math.max(24, Math.round(baseHeaderHeight * scale))));
            zoomLabel.setText(zoom[0] + "%");
            table.revalidate();
            table.repaint();
        };
        smaller.addActionListener(e -> {
            if (zoom[0] > 70) {
                zoom[0] -= 10;
                applyZoom.run();
            }
        });
        larger.addActionListener(e -> {
            if (zoom[0] < 150) {
                zoom[0] += 10;
                applyZoom.run();
            }
        });

        controls.add(zoomLabel);
        controls.add(smaller);
        controls.add(larger);
        return controls;
    }

    static Font zoomFont(JTable table, int style, int baseSize) {
        Object value = table.getClientProperty("salala.tableZoom");
        float scale = value instanceof Number ? ((Number) value).floatValue() : 1f;
        return new Font(FONT, style, Math.max(8, Math.round(baseSize * scale)));
    }

    private void xuatDanhSach() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("danh-sach-phieu-nhap-kho.csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION)
            return;

        String csv = PhieuNhapKhoService.toCsv(filtered);
        try {
            Files.write(fc.getSelectedFile().toPath(), csv.getBytes(StandardCharsets.UTF_8));
            JOptionPane.showMessageDialog(this, "Đã xuất " + filtered.size() + " phiếu ra file.", "Thành công",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Không lưu được file: " + ex.getMessage(), "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xuatIn(Phieu p, Window owner) {
        final String text = buildText(p);
        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        area.setMargin(new Insets(10, 12, 10, 12));

        JDialog d = new JDialog(owner, "Phiếu " + p.so, Dialog.ModalityType.APPLICATION_MODAL);
        JButton btnPrint = new JButton("In");
        JButton btnSave = new JButton("Lưu file .txt");
        JButton btnClose = new JButton("Đóng");
        btnPrint.addActionListener(e -> {
            try {
                area.print();
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(d, "Không in được: " + ex.getMessage(), "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
        btnSave.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setSelectedFile(new File(p.so + ".txt"));
            if (fc.showSaveDialog(d) == JFileChooser.APPROVE_OPTION) {
                try {
                    Files.write(fc.getSelectedFile().toPath(), text.getBytes(StandardCharsets.UTF_8));
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(d, "Không lưu được file: " + ex.getMessage(), "Lỗi",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        btnClose.addActionListener(e -> d.dispose());

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        bar.add(btnPrint);
        bar.add(btnSave);
        bar.add(btnClose);

        d.setLayout(new BorderLayout());
        d.add(new JScrollPane(area), BorderLayout.CENTER);
        d.add(bar, BorderLayout.SOUTH);
        centerDialogOnScreen(d, 680, 460);
        d.setVisible(true);
    }

    private String buildText(Phieu p) {
        return PhieuNhapKhoService.buildText(p, MONEY);
    }

    private static java.util.List<Dong> linesFromModel(DefaultTableModel model) {
        java.util.List<Dong> lines = new ArrayList<>();
        for (int row = 0; row < model.getRowCount(); row++) {
            lines.add(new Dong((String) model.getValueAt(row, 0), (String) model.getValueAt(row, 1),
                    (String) model.getValueAt(row, 2), ((Number) model.getValueAt(row, 3)).intValue(),
                    ((Number) model.getValueAt(row, 4)).longValue()));
        }
        return lines;
    }

    private static void replaceModelRows(DefaultTableModel model, java.util.List<Dong> lines) {
        model.setRowCount(0);
        for (Dong line : lines) {
            model.addRow(new Object[] { line.ma, line.ten, line.donVi, line.sl,
                    line.donGia, PhieuNhapKhoService.thanhTien(line) });
        }
    }

    private static class HeaderRenderer extends DefaultTableCellRenderer {
        private final java.util.Set<Integer> phai = new java.util.HashSet<>();

        HeaderRenderer(int... cotPhai) {
            for (int c : cotPhai)
                phai.add(c);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            super.getTableCellRendererComponent(t, v, false, false, r, c);
            setHorizontalAlignment(phai.contains(c) ? SwingConstants.RIGHT : SwingConstants.LEFT);
            setFont(zoomFont(t, Font.BOLD, 10));
            setForeground(RangBuocGiaoDien.MAU_CHU_PHU);
            setBackground(RangBuocGiaoDien.MAU_TIEU_DE_BANG);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, RangBuocGiaoDien.MAU_DUONG_VIEN),
                    new EmptyBorder(0, 12, 0, 12)));
            return this;
        }
    }

    private static class Cell extends DefaultTableCellRenderer {
        private final Color color;
        private final int style, align;
        private final boolean money;

        Cell(Color color, int style, int align, boolean money) {
            this.color = color;
            this.style = style;
            this.align = align;
            this.money = money;
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            super.getTableCellRendererComponent(t, v, sel, false, r, c);
            setHorizontalAlignment(align);
            setFont(zoomFont(t, style, 12));
            setForeground(color);
            setBorder(new EmptyBorder(0, 12, 0, 12));
            if (money && v instanceof Number)
                setText(MONEY.format(((Number) v).longValue()) + " đ");
            return this;
        }
    }

    private static class StatusRenderer implements TableCellRenderer {
        private final JPanel panel = new JPanel(new GridBagLayout());
        private final Badge badge = new Badge();

        StatusRenderer() {
            GridBagConstraints gc = new GridBagConstraints();
            gc.anchor = GridBagConstraints.WEST;
            gc.weightx = 1;
            gc.insets = new Insets(0, 8, 0, 0);
            panel.add(badge, gc);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            String s = v == null ? "" : v.toString();
            badge.setText(s);
            badge.setFont(zoomFont(t, Font.BOLD, 11));
            if ("Đã xác nhận".equals(s))
                badge.setColors(RangBuocGiaoDien.MAU_THANH_CONG_NEN, RangBuocGiaoDien.MAU_THANH_CONG_CHU);
            else if ("Đã hủy".equals(s))
                badge.setColors(RangBuocGiaoDien.MAU_NGUY_HIEM_NEN, RangBuocGiaoDien.MAU_NGUY_HIEM_CHU);
            else
                badge.setColors(RangBuocGiaoDien.MAU_CANH_BAO_NEN, RangBuocGiaoDien.MAU_CANH_BAO_CHU);
            panel.setOpaque(true);
            panel.setBackground(sel ? t.getSelectionBackground() : t.getBackground());
            return panel;
        }
    }

    private static class Badge extends JLabel {
        private Color bg = RangBuocGiaoDien.MAU_CANH_BAO_NEN;

        Badge() {
            setOpaque(false);
            setFont(new Font(FONT, Font.BOLD, 11));
            setBorder(new EmptyBorder(3, 10, 3, 10));
        }

        void setColors(Color bg, Color fg) {
            this.bg = bg;
            setForeground(fg);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class RoundButton extends JButton {
        private final Color fill, line, fg;

        RoundButton(String text, Color fill, Color line, Color fg) {
            super(text);
            this.fill = fill;
            this.line = line;
            this.fg = fg;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setFont(new Font(FONT, Font.BOLD, 12));
            setForeground(fg);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(8, 18, 8, 18));
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(d.width + 16, d.height);
        }

        @Override
        public void setEnabled(boolean b) {
            super.setEnabled(b);
            setForeground(b ? fg : RangBuocGiaoDien.MAU_CHU_GOI_Y);
            setCursor(Cursor.getPredefinedCursor(b ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boolean en = isEnabled();
            g2.setColor(en ? fill : RangBuocGiaoDien.MAU_TRUNG_TINH_NEN);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
            g2.setColor(en ? line : RangBuocGiaoDien.MAU_DUONG_VIEN);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class RoundedPanel extends JPanel {
        private final int arc;
        private final Color fill, line;

        RoundedPanel(int arc, Color fill, Color line) {
            this.arc = arc;
            this.fill = RangBuocGiaoDien.theMo(fill);
            this.line = line;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            g2.setColor(line);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class SimpleDocListener implements javax.swing.event.DocumentListener {
        private final Runnable r;

        SimpleDocListener(Runnable r) {
            this.r = r;
        }

        public void insertUpdate(javax.swing.event.DocumentEvent e) {
            r.run();
        }

        public void removeUpdate(javax.swing.event.DocumentEvent e) {
            r.run();
        }

        public void changedUpdate(javax.swing.event.DocumentEvent e) {
            r.run();
        }
    }

    static final class TimKiemComboBox<T> extends JPanel {
        private final List<Entry<T>> entries = new ArrayList<>();
        private final JTextField searchField = new JTextField();
        private final JComboBox<Entry<T>> combo = new JComboBox<>();
        private final JLabel resultLabel = new JLabel(" ");
        private final String itemName;

        TimKiemComboBox(List<T> options, Function<T, String> display,
                Function<T, String> searchText, String placeholder, String itemName) {
            super(new BorderLayout(0, 2));
            this.itemName = itemName;
            for (T option : options) {
                entries.add(new Entry<>(option, display.apply(option), searchText.apply(option)));
            }

            searchField.putClientProperty("JTextField.placeholderText", placeholder);
            searchField.setFont(RangBuocGiaoDien.fontThuong(12));
            searchField.setForeground(RangBuocGiaoDien.MAU_CHU_CHINH);
            searchField.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(RangBuocGiaoDien.MAU_DUONG_VIEN, 1, true),
                    new EmptyBorder(0, 9, 0, 9)));
            searchField.setPreferredSize(new Dimension(175, 26));
            combo.setFont(RangBuocGiaoDien.fontThuong(12));
            combo.setForeground(RangBuocGiaoDien.MAU_CHU_CHINH);
            combo.setBackground(Color.WHITE);
            combo.setBorder(BorderFactory.createLineBorder(RangBuocGiaoDien.MAU_DUONG_VIEN, 1, true));
            combo.setPreferredSize(new Dimension(260, 26));
            JPanel fields = new JPanel(new BorderLayout(6, 0));
            fields.setOpaque(false);
            fields.add(searchField, BorderLayout.WEST);
            fields.add(combo, BorderLayout.CENTER);
            resultLabel.setFont(RangBuocGiaoDien.fontThuong(10));
            resultLabel.setForeground(RangBuocGiaoDien.MAU_CHU_PHU);
            add(fields, BorderLayout.CENTER);
            add(resultLabel, BorderLayout.SOUTH);
            filterOptions();

            searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                @Override
                public void insertUpdate(javax.swing.event.DocumentEvent event) {
                    filterOptions();
                }

                @Override
                public void removeUpdate(javax.swing.event.DocumentEvent event) {
                    filterOptions();
                }

                @Override
                public void changedUpdate(javax.swing.event.DocumentEvent event) {
                    filterOptions();
                }
            });
        }

        T getSelectedValue() {
            int selectedIndex = combo.getSelectedIndex();
            Entry<T> selected = selectedIndex < 0 ? null : combo.getItemAt(selectedIndex);
            return selected == null ? null : selected.value;
        }

        void setSelectedValue(T value) {
            if (value == null) {
                combo.setSelectedIndex(-1);
                return;
            }
            for (int i = 0; i < combo.getItemCount(); i++) {
                Entry<T> entry = combo.getItemAt(i);
                if (entry.value == value || entry.value.equals(value)) {
                    combo.setSelectedIndex(i);
                    return;
                }
            }
            combo.setSelectedIndex(-1);
        }

        void addActionListener(java.awt.event.ActionListener listener) {
            combo.addActionListener(listener);
        }

        private void filterOptions() {
            String keyword = normalize(searchField.getText());
            Entry<T> selected = combo.getSelectedIndex() < 0
                    ? null : combo.getItemAt(combo.getSelectedIndex());
            DefaultComboBoxModel<Entry<T>> model = new DefaultComboBoxModel<>();
            Entry<T> retainedSelection = null;
            for (Entry<T> entry : entries) {
                if (keyword.isEmpty() || normalize(entry.searchable).contains(keyword)
                        || normalize(entry.label).contains(keyword)) {
                    if (entry == selected) retainedSelection = entry;
                    model.addElement(entry);
                }
            }
            combo.setModel(model);
            combo.setSelectedItem(retainedSelection);
            int matched = model.getSize();
            if (keyword.isEmpty()) {
                resultLabel.setText("Có " + matched + " " + itemName
                        + ". Nhập mã hoặc tên để lọc nhanh.");
            } else if (matched == 0) {
                resultLabel.setText("Không tìm thấy " + itemName + " phù hợp.");
            } else {
                resultLabel.setText("Tìm thấy " + matched + " " + itemName + ". Chọn trong danh sách.");
            }
            if (!keyword.isEmpty() && matched > 0 && searchField.isFocusOwner() && combo.isShowing()) {
                combo.showPopup();
            } else if (combo.isPopupVisible()) {
                combo.hidePopup();
            }
        }

        private static String normalize(String value) {
            String normalized = Normalizer.normalize(
                    value == null ? "" : value.trim().toLowerCase(Locale.forLanguageTag("vi-VN")),
                    Normalizer.Form.NFD).replaceAll("\\p{M}", "");
            return normalized.replace('đ', 'd');
        }

        private static final class Entry<T> {
            private final T value;
            private final String label;
            private final String searchable;

            private Entry(T value, String label, String searchable) {
                this.value = value;
                this.label = label;
                this.searchable = searchable;
            }

            @Override
            public String toString() {
                return label;
            }
        }
    }
}