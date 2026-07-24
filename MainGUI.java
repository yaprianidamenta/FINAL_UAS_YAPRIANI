import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MainGUI extends JFrame {

    private JTextField txtNama;
    private JTextField txtBounty;
    private JButton btnTambahkan;
    private JTable tabelTarget;
    private DefaultTableModel tableModel;

    private final TargetDAO targetDAO = new TargetDAO();

    public MainGUI() {
        setTitle("Nusantara Cyber Intelligence - Database Buronan (Bounty Target)");
        setSize(650, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        muatDataDariDatabase();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));

        JPanel panelInput = new JPanel(new GridBagLayout());
        panelInput.setBorder(BorderFactory.createTitledBorder("Input Data Target"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        panelInput.add(new JLabel("Nama Target:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        txtNama = new JTextField(20);
        panelInput.add(txtNama, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        panelInput.add(new JLabel("Harga Bounty:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        txtBounty = new JTextField(20);
        panelInput.add(txtBounty, gbc);

        gbc.gridx = 1; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.EAST;
        btnTambahkan = new JButton("Tambahkan");
        panelInput.add(btnTambahkan, gbc);

        add(panelInput, BorderLayout.NORTH);

        String[] kolom = {"ID", "Nama Target", "Harga Bounty"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelTarget = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(tabelTarget);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Daftar Buronan (Live dari MySQL)"));
        add(scrollPane, BorderLayout.CENTER);

        // ---------- Lambda Listener pada tombol "Tambahkan" ----------
        btnTambahkan.addActionListener(e -> aksiTambahTarget());
    }

    private void aksiTambahTarget() {
        String nama = txtNama.getText().trim();
        String bountyText = txtBounty.getText().trim();

        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Nama target tidak boleh kosong!",
                    "Input Tidak Valid",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // ---- Exception Defense: parsing Integer ----
        int hargaBounty;
        try {
            hargaBounty = Integer.parseInt(bountyText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Harga Bounty harus berupa angka! Anda menginput: \"" + bountyText + "\"",
                    "Error Format Angka",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        Target targetBaru = new Target(nama, hargaBounty);
        btnTambahkan.setEnabled(false);

        SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                return targetDAO.simpanTarget(targetBaru);
            }

            @Override
            protected void done() {
                try {
                    boolean berhasil = get();

                    if (berhasil) {
                        txtNama.setText("");
                        txtBounty.setText("");

                        // [UAS] - Bukti Pemahaman
                        // setRowCount(0) menghapus seluruh isi DefaultTableModel
                        // agar tidak terjadi duplikasi data. Setelah itu data
                        // diambil ulang dari MySQL menggunakan DAO sehingga
                        // JTable selalu menampilkan kondisi database terbaru.
                        tableModel.setRowCount(0);
                        muatDataDariDatabase();

                        JOptionPane.showMessageDialog(MainGUI.this,
                                "Target berhasil ditambahkan ke database!",
                                "Sukses",
                                JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(MainGUI.this,
                                "Gagal menyimpan data ke database. Periksa koneksi MySQL.",
                                "Error Database",
                                JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(MainGUI.this,
                            "Terjadi kesalahan tak terduga: " + ex.getMessage(),
                            "Error Tak Terduga",
                            JOptionPane.ERROR_MESSAGE);
                } finally {
                    btnTambahkan.setEnabled(true);
                }
            }
        };

        worker.execute();
    }

    private void muatDataDariDatabase() {
        List<Target> daftarTarget = targetDAO.getAllTarget();
        for (Target t : daftarTarget) {
            tableModel.addRow(new Object[]{
                    t.getId(),
                    t.getNamaTarget(),
                    t.getHargaBounty()
            });
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainGUI frame = new MainGUI();
            frame.setVisible(true);
        });
    }
}