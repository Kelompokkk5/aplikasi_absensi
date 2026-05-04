package Tampilan;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

 
public class FormSiswa extends JFrame {

    // ── Komponen Form ──────────────────────────────────────────
    private JTextField txtNis, txtNamaSiswa, txtAlamat, txtNoTelp;
    private JComboBox<String> cmbJenisKelamin, cmbPosisi, cmbStatus;
    private JSpinner spnTanggalLahir, spnTanggalDaftar;
    private JTable tblSiswa;
    private DefaultTableModel tableModel;
    private JButton btnSimpan, btnUpdate, btnHapus, btnBersihkan, btnRefresh;
    private JTextField txtCari;

    // ── State ──────────────────────────────────────────────────
    private int selectedIdSiswa = -1;

    // ── Koneksi DB  
    private static final String DB_URL  = "jdbc:mysql://localhost:3306/db_absensi_ssb?useSSL=false&serverTimezone=Asia/Jakarta";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    // ===========================================================
    public FormSiswa() {
        setTitle("Master Siswa – SSB Attendance System");
        setSize(980, 620);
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
        pnlHeader.setBackground(new Color(20, 130, 80));
        JLabel lblTitle = new JLabel("  Data Siswa");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(Color.WHITE);
        pnlHeader.add(lblTitle);
        add(pnlHeader, BorderLayout.NORTH);

        // ── Panel Kiri (Form Input) ──
        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 180)),
                "Input Data Siswa", 0, 0,
                new Font("Segoe UI", Font.BOLD, 12)));
        pnlForm.setPreferredSize(new Dimension(310, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets  = new Insets(4, 6, 4, 6);
        gbc.fill    = GridBagConstraints.HORIZONTAL;
        gbc.anchor  = GridBagConstraints.WEST;

        // NIS
        addLabel(pnlForm, gbc, "NIS *", 0);
        txtNis = new JTextField();
        addField(pnlForm, gbc, txtNis, 0);

        // Nama Siswa
        addLabel(pnlForm, gbc, "Nama Siswa *", 1);
        txtNamaSiswa = new JTextField();
        addField(pnlForm, gbc, txtNamaSiswa, 1);

        // Jenis Kelamin
        addLabel(pnlForm, gbc, "Jenis Kelamin *", 2);
        cmbJenisKelamin = new JComboBox<>(new String[]{"Laki-laki", "Perempuan"});
        addField(pnlForm, gbc, cmbJenisKelamin, 2);

        // Tanggal Lahir
        addLabel(pnlForm, gbc, "Tgl. Lahir", 3);
        SpinnerDateModel lahirModel = new SpinnerDateModel();
        spnTanggalLahir = new JSpinner(lahirModel);
        spnTanggalLahir.setEditor(new JSpinner.DateEditor(spnTanggalLahir, "yyyy-MM-dd"));
        addField(pnlForm, gbc, spnTanggalLahir, 3);

        // Alamat
        addLabel(pnlForm, gbc, "Alamat", 4);
        txtAlamat = new JTextField();
        addField(pnlForm, gbc, txtAlamat, 4);

        // No Telepon
        addLabel(pnlForm, gbc, "No. Telepon", 5);
        txtNoTelp = new JTextField();
        addField(pnlForm, gbc, txtNoTelp, 5);

        // Posisi
        addLabel(pnlForm, gbc, "Posisi", 6);
        cmbPosisi = new JComboBox<>(new String[]{"Penjaga Gawang", "Bek", "Gelandang", "Penyerang"});
        addField(pnlForm, gbc, cmbPosisi, 6);

        // Tanggal Daftar
        addLabel(pnlForm, gbc, "Tgl. Daftar *", 7);
        SpinnerDateModel daftarModel = new SpinnerDateModel();
        spnTanggalDaftar = new JSpinner(daftarModel);
        spnTanggalDaftar.setEditor(new JSpinner.DateEditor(spnTanggalDaftar, "yyyy-MM-dd"));
        addField(pnlForm, gbc, spnTanggalDaftar, 7);

        // Status
        addLabel(pnlForm, gbc, "Status", 8);
        cmbStatus = new JComboBox<>(new String[]{"Aktif", "Non-aktif"});
        addField(pnlForm, gbc, cmbStatus, 8);

        // ── Tombol ──
        JPanel pnlBtn = new JPanel(new GridLayout(2, 2, 6, 6));
        pnlBtn.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        btnSimpan    = makeButton("Simpan",    new Color(40, 130, 60),   Color.WHITE);
        btnUpdate    = makeButton("Update",    new Color(210, 150, 0),   Color.WHITE);
        btnHapus     = makeButton("Hapus",     new Color(190, 40, 40),   Color.WHITE);
        btnBersihkan = makeButton("Bersihkan", new Color(100, 100, 100), Color.WHITE);

        btnUpdate.setEnabled(false);
        btnHapus.setEnabled(false);

        pnlBtn.add(btnSimpan);
        pnlBtn.add(btnUpdate);
        pnlBtn.add(btnHapus);
        pnlBtn.add(btnBersihkan);

        gbc.gridx = 0; gbc.gridy = 9; gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 6, 4, 6);
        pnlForm.add(pnlBtn, gbc);

        // ── Panel Kanan (Tabel) ──
        JPanel pnlTable = new JPanel(new BorderLayout(4, 4));
        pnlTable.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 180)),
                "Daftar Siswa", 0, 0,
                new Font("Segoe UI", Font.BOLD, 12)));

        // Search bar
        JPanel pnlSearch = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        pnlSearch.add(new JLabel("Cari:"));
        txtCari = new JTextField(20);
        pnlSearch.add(txtCari);
        btnRefresh = makeButton("Refresh", new Color(20, 130, 80), Color.WHITE);
        pnlSearch.add(btnRefresh);
        pnlTable.add(pnlSearch, BorderLayout.NORTH);

        // Table
        String[] kolom = {"ID", "NIS", "Nama Siswa", "Jenis Kelamin", "Tgl. Lahir", "No. Telp", "Posisi", "Tgl. Daftar", "Status"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblSiswa = new JTable(tableModel);
        tblSiswa.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblSiswa.setRowHeight(24);
        tblSiswa.getColumnModel().getColumn(0).setMaxWidth(40);
        tblSiswa.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblSiswa.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tblSiswa.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        JScrollPane scroll = new JScrollPane(tblSiswa);
        pnlTable.add(scroll, BorderLayout.CENTER);

        // ── Gabung ke konten utama ──
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, pnlForm, pnlTable);
        split.setDividerLocation(310);
        split.setDividerSize(4);
        add(split, BorderLayout.CENTER);

        // ── Event Listeners ──
        btnSimpan.addActionListener(e -> simpanData());
        btnUpdate.addActionListener(e -> updateData());
        btnHapus.addActionListener(e -> hapusData());
        btnBersihkan.addActionListener(e -> bersihkanForm());
        btnRefresh.addActionListener(e -> loadData());

        tblSiswa.getSelectionModel().addListSelectionListener(e -> {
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

     
    // CRUD 
    
    private void loadData() { loadData(null); }

    private void loadData(String keyword) {
        tableModel.setRowCount(0);
        String sql = "SELECT id_siswa, nis, nama_siswa, jenis_kelamin, tanggal_lahir, no_telp, posisi, tanggal_daftar, status FROM siswa";
        if (keyword != null && !keyword.isBlank())
            sql += " WHERE nama_siswa LIKE ? OR nis LIKE ? OR posisi LIKE ?";
        sql += " ORDER BY id_siswa";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (keyword != null && !keyword.isBlank()) {
                String k = "%" + keyword + "%";
                ps.setString(1, k); ps.setString(2, k); ps.setString(3, k);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("id_siswa"),
                    rs.getString("nis"),
                    rs.getString("nama_siswa"),
                    rs.getString("jenis_kelamin"),
                    rs.getString("tanggal_lahir"),
                    rs.getString("no_telp"),
                    rs.getString("posisi"),
                    rs.getString("tanggal_daftar"),
                    rs.getString("status")
                });
            }
        } catch (SQLException ex) {
            showError("Gagal memuat data: " + ex.getMessage());
        }
    }

    private void simpanData() {
        if (!validasi()) return;
        String sql = "INSERT INTO siswa (nis, nama_siswa, jenis_kelamin, tanggal_lahir, alamat, no_telp, posisi, tanggal_daftar, status) VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            setParams(ps);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data siswa berhasil disimpan.", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            bersihkanForm();
            loadData();
        } catch (SQLException ex) {
            showError("Gagal menyimpan: " + ex.getMessage());
        }
    }

    private void updateData() {
        if (selectedIdSiswa == -1 || !validasi()) return;
        String sql = "UPDATE siswa SET nis=?, nama_siswa=?, jenis_kelamin=?, tanggal_lahir=?, alamat=?, no_telp=?, posisi=?, tanggal_daftar=?, status=? WHERE id_siswa=?";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            setParams(ps);
            ps.setInt(10, selectedIdSiswa);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data siswa berhasil diperbarui.", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            bersihkanForm();
            loadData();
        } catch (SQLException ex) {
            showError("Gagal mengupdate: " + ex.getMessage());
        }
    }

    private void hapusData() {
        if (selectedIdSiswa == -1) return;
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus siswa ini?", "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (konfirmasi != JOptionPane.YES_OPTION) return;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM siswa WHERE id_siswa=?")) {
            ps.setInt(1, selectedIdSiswa);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data siswa berhasil dihapus.", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            bersihkanForm();
            loadData();
        } catch (SQLException ex) {
            showError("Gagal menghapus: " + ex.getMessage());
        }
    }

    private void setParams(PreparedStatement ps) throws SQLException {
        ps.setString(1, txtNis.getText().trim());
        ps.setString(2, txtNamaSiswa.getText().trim());
        ps.setString(3, (String) cmbJenisKelamin.getSelectedItem());
        java.util.Date lahir = (java.util.Date) spnTanggalLahir.getValue();
        ps.setDate(4, new java.sql.Date(lahir.getTime()));
        ps.setString(5, txtAlamat.getText().trim());
        ps.setString(6, txtNoTelp.getText().trim());
        ps.setString(7, (String) cmbPosisi.getSelectedItem());
        java.util.Date daftar = (java.util.Date) spnTanggalDaftar.getValue();
        ps.setDate(8, new java.sql.Date(daftar.getTime()));
        ps.setString(9, (String) cmbStatus.getSelectedItem());
    }

    private void isiFormDariTabel() {
        int row = tblSiswa.getSelectedRow();
        if (row < 0) return;
        selectedIdSiswa = (int) tableModel.getValueAt(row, 0);
        txtNis.setText((String) tableModel.getValueAt(row, 1));
        txtNamaSiswa.setText((String) tableModel.getValueAt(row, 2));
        cmbJenisKelamin.setSelectedItem(tableModel.getValueAt(row, 3));

        // Parse tanggal lahir
        try {
            String tglLahir = (String) tableModel.getValueAt(row, 4);
            if (tglLahir != null) {
                java.util.Date d = new java.text.SimpleDateFormat("yyyy-MM-dd").parse(tglLahir);
                spnTanggalLahir.setValue(d);
            }
        } catch (Exception ignored) {}

        txtNoTelp.setText(tableModel.getValueAt(row, 5) != null ? (String) tableModel.getValueAt(row, 5) : "");
        cmbPosisi.setSelectedItem(tableModel.getValueAt(row, 6));

        // Parse tanggal daftar
        try {
            String tglDaftar = (String) tableModel.getValueAt(row, 7);
            if (tglDaftar != null) {
                java.util.Date d = new java.text.SimpleDateFormat("yyyy-MM-dd").parse(tglDaftar);
                spnTanggalDaftar.setValue(d);
            }
        } catch (Exception ignored) {}

        cmbStatus.setSelectedItem(tableModel.getValueAt(row, 8));

        // Ambil alamat dari DB (tidak disimpan di table model)
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT alamat FROM siswa WHERE id_siswa=?")) {
            ps.setInt(1, selectedIdSiswa);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) txtAlamat.setText(rs.getString("alamat") != null ? rs.getString("alamat") : "");
        } catch (SQLException ignored) {}

        btnSimpan.setEnabled(false);
        btnUpdate.setEnabled(true);
        btnHapus.setEnabled(true);
    }

    private void bersihkanForm() {
        txtNis.setText(""); txtNamaSiswa.setText("");
        txtAlamat.setText(""); txtNoTelp.setText("");
        cmbJenisKelamin.setSelectedIndex(0);
        cmbPosisi.setSelectedIndex(2); // Default: Gelandang
        cmbStatus.setSelectedIndex(0);
        spnTanggalLahir.setValue(new java.util.Date());
        spnTanggalDaftar.setValue(new java.util.Date());
        selectedIdSiswa = -1;
        tblSiswa.clearSelection();
        btnSimpan.setEnabled(true);
        btnUpdate.setEnabled(false);
        btnHapus.setEnabled(false);
    }

    private void cariData(String keyword) { loadData(keyword); }

    private boolean validasi() {
        if (txtNis.getText().isBlank())       { showError("NIS tidak boleh kosong!");         txtNis.requestFocus();       return false; }
        if (txtNamaSiswa.getText().isBlank()) { showError("Nama Siswa tidak boleh kosong!"); txtNamaSiswa.requestFocus(); return false; }
        return true;
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    
    // MAIN buat test
     
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new FormSiswa().setVisible(true));
    }
}
