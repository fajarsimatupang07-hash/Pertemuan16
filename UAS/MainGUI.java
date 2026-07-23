import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class MainGUI extends JFrame {
    private JTextField txtNama, txtBounty;
    private JTable tableBounty;
    private DefaultTableModel tableModel;
    private TargetDAO targetDAO;

    public MainGUI() {
        setTitle("The Cyber-Security Hub - Database Buronan");
        setSize(550, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        targetDAO = new TargetDAO();

        // Panel Input
        JPanel panelInput = new JPanel(new GridLayout(3, 2, 5, 5));
        panelInput.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        panelInput.add(new JLabel("Nama Target:"));
        txtNama = new JTextField();
        panelInput.add(txtNama);

        panelInput.add(new JLabel("Harga Bounty:"));
        txtBounty = new JTextField();
        panelInput.add(txtBounty);

        JButton btnTambah = new JButton("Tambahkan");
        panelInput.add(new JLabel()); // Placeholder
        panelInput.add(btnTambah);

        // Tabel & JScrollPane
        tableModel = new DefaultTableModel(new String[]{"ID", "Nama Target", "Harga Bounty"}, 0);
        tableBounty = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(tableBounty);

        // Layout utama
        add(panelInput, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // Load data awal ke JTable
        refreshTableData();

        // Event Handling menggunakan Lambda Listener pada tombol "Tambahkan"
        btnTambah.addActionListener(e -> {
            String nama = txtNama.getText().trim();
            String bountyStr = txtBounty.getText().trim();

            if (nama.isEmpty() || bountyStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Semua kolom harus diisi!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Exception Defense (M10, M13): Parsing data Bounty dari teks ke Integer menggunakan try-catch
            try {
                int bounty = Integer.parseInt(bountyStr);
                
                // Simpan ke database via DAO
                Target target = new Target(nama, bounty);
                targetDAO.simpanTarget(target);

                // Refresh JTable
                refreshTableData();

                // Bersihkan input field
                txtNama.setText("");
                txtBounty.setText("");
                
                JOptionPane.showMessageDialog(this, "Target berhasil ditambahkan!");

            } catch (NumberFormatException ex) {
                // Jika user menginput huruf/format salah pada field bounty
                JOptionPane.showMessageDialog(this, "Harga Bounty harus berupa angka (Integer)!", "Error Format Angka", JOptionPane.ERROR_MESSAGE);
                SecurityLogger.getInstance().catatLog("Exception terdeteksi: Input bounty bukan angka valid.");
            }
        });
    }

    // Method untuk me-refresh data JTable dari MySQL
    private void refreshTableData() {
        // // [UAS] - Bukti Pemahaman: Refresh Logic JTable dengan membersihkan model via setRowCount(0) dan mengambil data terbaru
        tableModel.setRowCount(0); // Membersihkan DefaultTableModel
        
        String query = "SELECT * FROM bounty_list";
        try (Connection conn = targetDAO.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                int id = rs.getInt("id");
                String nama = rs.getString("nama_target");
                int bounty = rs.getInt("harga_bounty");
                
                tableModel.addRow(new Object[]{id, nama, bounty});
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MainGUI().setVisible(true);
        });
    }
}
