package Tampilan;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

 
public class FormPelatih extends JFrame {

    // ── Komponen Form ──────────────────────────────────────────
    private JTextField txtNip, txtNamaPelatih, txtNoTelp, txtSpesialisasi;
    private JComboBox<String> cmbJenisKelamin, cmbStatus;
    private JSpinner spnTanggalBergabung;
    private JTable tblPelatih;
    private DefaultTableModel tableModel;
    private JButton btnSimpan, btnUpdate, btnHapus, btnBersihkan, btnRefresh;
    private JTextField txtCari;

    
    private int selectedIdPelatih = -1;

     
    private static final String DB_URL  = "jdbc:mysql://localhost:3306/db_absensi_ssb?useSSL=false&serverTimezone=Asia/Jakarta";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    // ===========================================================
    public FormPelatih() {
        setTitle("Master Pelatih – SSB Attendance System");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        initComponents();
        loadData();
    }

     
    private void initComponents() {
        setLayout(new BorderLayout(8, 8));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ── Panel Header ──
        JPanel pnlHeader = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlHeader.setBackground(new Color(33, 90, 160));
        JLabel lblTitle = new JLabel("  Data Pelatih");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(Color.WHITE);
        pnlHeader.add(lblTitle);
        add(pnlHeader, BorderLayout.NORTH);

        // ── Panel Kiri (Form Input) ──
        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 180)),
                "Input Data Pelatih", 0, 0,
                new Font("Segoe UI", Font.BOLD, 12)));
        pnlForm.setPreferredSize(new Dimension(300, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets  = new Insets(4, 6, 4, 6);
        gbc.fill    = GridBagConstraints.HORIZONTAL;
        gbc.anchor  = GridBagConstraints.WEST;

        // NIP
        addLabel(pnlForm, gbc, "NIP *", 0);
        txtNip = new JTextField();
        addField(pnlForm, gbc, txtNip, 0);

        // Nama Pelatih
        addLabel(pnlForm, gbc, "Nama Pelatih *", 1);
        txtNamaPelatih = new JTextField();
        addField(pnlForm, gbc, txtNamaPelatih, 1);

        // Jenis Kelamin
        addLabel(pnlForm, gbc, "Jenis Kelamin *", 2);
        cmbJenisKelamin = new JComboBox<>(new String[]{"Laki-laki", "Perempuan"});
        addField(pnlForm, gbc, cmbJenisKelamin, 2);

        // No Telepon
        addLabel(pnlForm, gbc, "No. Telepon", 3);
        txtNoTelp = new JTextField();
        addField(pnlForm, gbc, txtNoTelp, 3);

        // Spesialisasi
        addLabel(pnlForm, gbc, "Spesialisasi", 4);
        txtSpesialisasi = new JTextField();
        addField(pnlForm, gbc, txtSpesialisasi, 4);

        // Tanggal Bergabung
        addLabel(pnlForm, gbc, "Tgl. Bergabung", 5);
        SpinnerDateModel dateModel = new SpinnerDateModel();
        spnTanggalBergabung = new JSpinner(dateModel);
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(spnTanggalBergabung, "yyyy-MM-dd");
        spnTanggalBergabung.setEditor(dateEditor);
        addField(pnlForm, gbc, spnTanggalBergabung, 5);

        // Status
        addLabel(pnlForm, gbc, "Status", 6);
        cmbStatus = new JComboBox<>(new String[]{"Aktif", "Non-aktif"});
        addField(pnlForm, gbc, cmbStatus, 6);

        // ── Tombol ──
        JPanel pnlBtn = new JPanel(new GridLayout(2, 2, 6, 6));
        pnlBtn.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        btnSimpan    = makeButton("Simpan",    new Color(40, 130, 60),  Color.WHITE);
        btnUpdate    = makeButton("Update",    new Color(210, 150, 0),  Color.WHITE);
        btnHapus     = makeButton("Hapus",     new Color(190, 40, 40),  Color.WHITE);
        btnBersihkan = makeButton("Bersihkan", new Color(100, 100, 100), Color.WHITE);

        btnUpdate.setEnabled(false);
        btnHapus.setEnabled(false);

        pnlBtn.add(btnSimpan);
        pnlBtn.add(btnUpdate);
        pnlBtn.add(btnHapus);
        pnlBtn.add(btnBersihkan);

        gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 6, 4, 6);
        pnlForm.add(pnlBtn, gbc);

        // ── Panel Kanan (Tabel) ──
        JPanel pnlTable = new JPanel(new BorderLayout(4, 4));
        pnlTable.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 180)),
                "Daftar Pelatih", 0, 0,
                new Font("Segoe UI", Font.BOLD, 12)));

        // Search bar
        JPanel pnlSearch = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        pnlSearch.add(new JLabel("Cari:"));
        txtCari = new JTextField(20);
        pnlSearch.add(txtCari);
        btnRefresh = makeButton("Refresh", new Color(33, 90, 160), Color.WHITE);
        pnlSearch.add(btnRefresh);
        pnlTable.add(pnlSearch, BorderLayout.NORTH);

        // Table
        String[] kolom = {"ID", "NIP", "Nama Pelatih", "Jenis Kelamin", "No. Telp", "Spesialisasi", "Status"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblPelatih = new JTable(tableModel);
        tblPelatih.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPelatih.setRowHeight(24);
        tblPelatih.getColumnModel().getColumn(0).setMaxWidth(40);
        tblPelatih.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblPelatih.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        JScrollPane scroll = new JScrollPane(tblPelatih);
        pnlTable.add(scroll, BorderLayout.CENTER);

        // ── Gabung ke konten utama ──
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, pnlForm, pnlTable);
        split.setDividerLocation(300);
        split.setDividerSize(4);
        add(split, BorderLayout.CENTER);

        // ── Event Listeners ──
        btnSimpan.addActionListener(e -> simpanData());
        btnUpdate.addActionListener(e -> updateData());
        btnHapus.addActionListener(e -> hapusData());
        btnBersihkan.addActionListener(e -> bersihkanForm());
        btnRefresh.addActionListener(e -> loadData());

        tblPelatih.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) isiFormDariTabel();
        });

        txtCari.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { cariData(txtCari.getText()); }
        });
    }

    
    // HELPER 
     
    private void addLabel(JPanel p, GridBagConstraints g, String text, int row) {
        g.gridx = 0; g.gridy = row; g.gridwidth = 1; g.weightx = 0;
        p.add(new JLabel(text + ":"), g);
    }

    private void addField(JPanel p, GridBagConstraints g, JComponent field, int row) {
        g.gridx = 1; g.gridy = row; g.gridwidth = 1; g.weightx = 1;
        p.add(field, g);
    }

    private JButton makeButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

     
    // KONEKSI DATABASE
    
    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    //CRUD
    private void loadData() {
        loadData(null);
    }

    private void loadData(String keyword) {
        tableModel.setRowCount(0);
        String sql = "SELECT id_pelatih, nip, nama_pelatih, jenis_kelamin, no_telp, spesialisasi, status FROM pelatih";
        if (keyword != null && !keyword.isBlank())
            sql += " WHERE nama_pelatih LIKE ? OR nip LIKE ? OR spesialisasi LIKE ?";
        sql += " ORDER BY id_pelatih";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (keyword != null && !keyword.isBlank()) {
                String k = "%" + keyword + "%";
                ps.setString(1, k); ps.setString(2, k); ps.setString(3, k);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("id_pelatih"),
                    rs.getString("nip"),
                    rs.getString("nama_pelatih"),
                    rs.getString("jenis_kelamin"),
                    rs.getString("no_telp"),
                    rs.getString("spesialisasi"),
                    rs.getString("status")
                });
            }
        } catch (SQLException ex) {
            showError("Gagal memuat data: " + ex.getMessage());
        }
    }

    private void simpanData() {
        if (!validasi()) return;
        String sql = "INSERT INTO pelatih (nip, nama_pelatih, jenis_kelamin, no_telp, spesialisasi, tanggal_bergabung, status) VALUES (?,?,?,?,?,?,?)";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            setParams(ps);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data pelatih berhasil disimpan.", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            bersihkanForm();
            loadData();
        } catch (SQLException ex) {
            showError("Gagal menyimpan: " + ex.getMessage());
        }
    }

    private void updateData() {
        if (selectedIdPelatih == -1 || !validasi()) return;
        String sql = "UPDATE pelatih SET nip=?, nama_pelatih=?, jenis_kelamin=?, no_telp=?, spesialisasi=?, tanggal_bergabung=?, status=? WHERE id_pelatih=?";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            setParams(ps);
            ps.setInt(8, selectedIdPelatih);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data pelatih berhasil diperbarui.", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            bersihkanForm();
            loadData();
        } catch (SQLException ex) {
            showError("Gagal mengupdate: " + ex.getMessage());
        }
    }

    private void hapusData() {
        if (selectedIdPelatih == -1) return;
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus pelatih ini?", "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (konfirmasi != JOptionPane.YES_OPTION) return;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM pelatih WHERE id_pelatih=?")) {
            ps.setInt(1, selectedIdPelatih);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data pelatih berhasil dihapus.", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            bersihkanForm();
            loadData();
        } catch (SQLException ex) {
            showError("Gagal menghapus: " + ex.getMessage());
        }
    }

    private void setParams(PreparedStatement ps) throws SQLException {
        ps.setString(1, txtNip.getText().trim());
        ps.setString(2, txtNamaPelatih.getText().trim());
        ps.setString(3, (String) cmbJenisKelamin.getSelectedItem());
        ps.setString(4, txtNoTelp.getText().trim());
        ps.setString(5, txtSpesialisasi.getText().trim());
        java.util.Date d = (java.util.Date) spnTanggalBergabung.getValue();
        ps.setDate(6, new java.sql.Date(d.getTime()));
        ps.setString(7, (String) cmbStatus.getSelectedItem());
    }

    private void isiFormDariTabel() {
        int row = tblPelatih.getSelectedRow();
        if (row < 0) return;
        selectedIdPelatih = (int) tableModel.getValueAt(row, 0);
        txtNip.setText((String) tableModel.getValueAt(row, 1));
        txtNamaPelatih.setText((String) tableModel.getValueAt(row, 2));
        cmbJenisKelamin.setSelectedItem(tableModel.getValueAt(row, 3));
        txtNoTelp.setText((String) tableModel.getValueAt(row, 4));
        txtSpesialisasi.setText(tableModel.getValueAt(row, 5) != null ? (String) tableModel.getValueAt(row, 5) : "");
        cmbStatus.setSelectedItem(tableModel.getValueAt(row, 6));

        btnSimpan.setEnabled(false);
        btnUpdate.setEnabled(true);
        btnHapus.setEnabled(true);
    }

    private void bersihkanForm() {
        txtNip.setText(""); txtNamaPelatih.setText("");
        txtNoTelp.setText(""); txtSpesialisasi.setText("");
        cmbJenisKelamin.setSelectedIndex(0);
        cmbStatus.setSelectedIndex(0);
        spnTanggalBergabung.setValue(new java.util.Date());
        selectedIdPelatih = -1;
        tblPelatih.clearSelection();
        btnSimpan.setEnabled(true);
        btnUpdate.setEnabled(false);
        btnHapus.setEnabled(false);
    }

    private void cariData(String keyword) { loadData(keyword); }

    private boolean validasi() {
        if (txtNip.getText().isBlank()) { showError("NIP tidak boleh kosong!"); txtNip.requestFocus(); return false; }
        if (txtNamaPelatih.getText().isBlank()) { showError("Nama Pelatih tidak boleh kosong!"); txtNamaPelatih.requestFocus(); return false; }
        return true;
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    
    // MAIN buat test
     
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new FormPelatih().setVisible(true));
    }
}
