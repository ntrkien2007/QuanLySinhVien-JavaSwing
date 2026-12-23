package view;

import connect.DBConnection;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class MonHocForm extends JFrame {

    private JTextField txtMaMH, txtTenMH, txtSoTinChi, txtTimKiem;
    private JTable table;
    private DefaultTableModel model;

    // Khởi tạo giao diện và tải danh sách môn học ban đầu
    public MonHocForm() {
        initUI();
        loadData();
    }

    // Dựng form nhập liệu, nút thao tác, tìm kiếm và bảng MonHoc
    private void initUI() {
        setTitle("Quan Ly Mon Hoc");
        setSize(720, 440);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        JPanel pnlTop = new JPanel(new GridLayout(2, 3, 8, 8));
        pnlTop.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));

        txtMaMH = new JTextField();
        txtTenMH = new JTextField();
        txtSoTinChi = new JTextField();

        pnlTop.add(new JLabel("Ma MH:"));
        pnlTop.add(new JLabel("Ten MH:"));
        pnlTop.add(new JLabel("So Tin Chi:"));
        pnlTop.add(txtMaMH);
        pnlTop.add(txtTenMH);
        pnlTop.add(txtSoTinChi);

        JPanel pnlBtn = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        JButton btnThem = new JButton("Them");
        JButton btnSua = new JButton("Sua");
        JButton btnXoa = new JButton("Xoa");
        JButton btnLamMoi = new JButton("Lam moi");

        pnlBtn.add(btnThem);
        pnlBtn.add(btnSua);
        pnlBtn.add(btnXoa);
        pnlBtn.add(btnLamMoi);

        JPanel pnlSearch = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        txtTimKiem = new JTextField(24);
        JButton btnTimKiem = new JButton("Tim kiem");
        pnlSearch.add(new JLabel("Tim kiem (Ma MH / Ten MH):"));
        pnlSearch.add(txtTimKiem);
        pnlSearch.add(btnTimKiem);

        JPanel pnlNorth = new JPanel(new BorderLayout());
        pnlNorth.add(pnlTop, BorderLayout.NORTH);
        pnlNorth.add(pnlBtn, BorderLayout.CENTER);
        pnlNorth.add(pnlSearch, BorderLayout.SOUTH);
        add(pnlNorth, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"Ma MH", "Ten MH", "So Tin Chi"}, 0);
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                txtMaMH.setText(model.getValueAt(row, 0).toString());
                txtTenMH.setText(model.getValueAt(row, 1).toString());
                txtSoTinChi.setText(model.getValueAt(row, 2).toString());
            }
        });

        btnThem.addActionListener(e -> themMH());
        btnSua.addActionListener(e -> suaMH());
        btnXoa.addActionListener(e -> xoaMH());
        btnTimKiem.addActionListener(e -> timKiemMH());
        txtTimKiem.addActionListener(e -> timKiemMH());
        btnLamMoi.addActionListener(e -> {
            txtMaMH.setText("");
            txtTenMH.setText("");
            txtSoTinChi.setText("");
            txtTimKiem.setText("");
            loadData();
        });
    }

    // Đổ kết quả truy vấn SELECT lên JTable
    private void hienThiKetQua(PreparedStatement ps) throws SQLException {
        model.setRowCount(0);
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("MaMH"),
                    rs.getString("TenMH"),
                    rs.getInt("SoTinChi")
                });
            }
        }
    }

    // Tải toàn bộ danh sách môn học
    private void loadData() {
        String sql = "SELECT MaMH, TenMH, SoTinChi FROM MonHoc";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            hienThiKetQua(ps);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Loi tai du lieu MH: " + ex.getMessage());
        }
    }

    // Tìm kiếm gần đúng theo MaMH hoặc TenMH
    private void timKiemMH() {
        String key = txtTimKiem.getText().trim();
        if (key.isEmpty()) {
            loadData();
            return;
        }
        String sql = "SELECT MaMH, TenMH, SoTinChi FROM MonHoc WHERE MaMH LIKE ? OR TenMH LIKE ?";
        String like = "%" + key + "%";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, like);
            ps.setString(2, like);
            hienThiKetQua(ps);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Loi tim kiem MH: " + ex.getMessage());
        }
    }

    // Thêm môn học mới vào bảng MonHoc
    private void themMH() {
        String sql = "INSERT INTO MonHoc(MaMH, TenMH, SoTinChi) VALUES(?, ?, ?)";
        try {
            int stc = Integer.parseInt(txtSoTinChi.getText().trim());
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, txtMaMH.getText().trim());
                ps.setString(2, txtTenMH.getText().trim());
                ps.setInt(3, stc);
                ps.executeUpdate();
                loadData();
                JOptionPane.showMessageDialog(this, "Them mon hoc thanh cong!");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "So tin chi phai la so nguyen!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Loi them MH: " + ex.getMessage());
        }
    }

    // Cập nhật tên môn và số tín chỉ theo MaMH
    private void suaMH() {
        String sql = "UPDATE MonHoc SET TenMH = ?, SoTinChi = ? WHERE MaMH = ?";
        try {
            int stc = Integer.parseInt(txtSoTinChi.getText().trim());
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, txtTenMH.getText().trim());
                ps.setInt(2, stc);
                ps.setString(3, txtMaMH.getText().trim());
                ps.executeUpdate();
                loadData();
                JOptionPane.showMessageDialog(this, "Cap nhat mon hoc thanh cong!");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "So tin chi phai la so nguyen!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Loi sua MH: " + ex.getMessage());
        }
    }

    // Xóa môn học theo MaMH
    private void xoaMH() {
        String sql = "DELETE FROM MonHoc WHERE MaMH = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txtMaMH.getText().trim());
            ps.executeUpdate();
            loadData();
            JOptionPane.showMessageDialog(this, "Xoa mon hoc thanh cong!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Loi xoa MH: " + ex.getMessage());
        }
    }
}
