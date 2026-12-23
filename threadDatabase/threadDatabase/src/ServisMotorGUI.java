import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class ServisMotorGUI extends JFrame {

    private JTextField tfPlat = new JTextField(15);
    private JTextField tfServis = new JTextField(15);
    private JTextField tfKilometer = new JTextField(10);

    private JButton btnSimpan = new JButton("Simpan");
    private JButton btnUpdate = new JButton("Update");
    private JButton btnHapus = new JButton("Hapus");
    private JButton btnRefresh = new JButton("Refresh");

    private JLabel lblStatus = new JLabel("Status: Ready");
    private JTable table;
    private DefaultTableModel model;

    private ServisDAO dao = new ServisDAO();

    public ServisMotorGUI() {
        super("Log Servis Motor - Thread & MariaDB");

        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
        inputPanel.add(new JLabel("Plat Nomor (cth: DR 4321 XY):"));
        inputPanel.add(tfPlat);
        inputPanel.add(new JLabel("Jenis Servis:"));
        inputPanel.add(tfServis);
        inputPanel.add(new JLabel("Kilometer Saat Ini:"));
        inputPanel.add(tfKilometer);
        inputPanel.add(lblStatus);
        inputPanel.add(new JLabel(""));

        model = new DefaultTableModel(new String[]{"ID", "Plat Nomor", "Jenis Servis", "Kilometer"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                tfPlat.setText(model.getValueAt(row, 1).toString());
                tfServis.setText(model.getValueAt(row, 2).toString());
                tfKilometer.setText(model.getValueAt(row, 3).toString());
            }
        });

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.add(btnSimpan);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnHapus);
        buttonPanel.add(btnRefresh);

        setLayout(new BorderLayout(5, 5));
        add(inputPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        btnSimpan.addActionListener(e -> simpanData());
        btnUpdate.addActionListener(e -> updateData());
        btnHapus.addActionListener(e -> hapusData());
        btnRefresh.addActionListener(e -> muatData());

        setSize(580, 430);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        muatData();
    }

    private void setTombolAktif(boolean aktif) {
        btnSimpan.setEnabled(aktif);
        btnUpdate.setEnabled(aktif);
        btnHapus.setEnabled(aktif);
        btnRefresh.setEnabled(aktif);
    }

    private void perbaruiTabel(List<CatatanServis> daftar) {
        model.setRowCount(0);
        for (CatatanServis c : daftar) {
            model.addRow(new Object[]{
                c.getId(),
                c.getPlatNomor(),
                c.getJenisServis(),
                c.getKilometer()
            });
        }
    }

    private void bersihkanInput() {
        tfPlat.setText("");
        tfServis.setText("");
        tfKilometer.setText("");
    }

    private void muatData() {
        setTombolAktif(false);
        lblStatus.setText("Status: Loading...");

        new Thread(() -> {
            try {
                List<CatatanServis> data = dao.ambilSemua();
                SwingUtilities.invokeLater(() -> {
                    perbaruiTabel(data);
                    lblStatus.setText("Status: Ready");
                    setTombolAktif(true);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("Status: DB Error!");
                    setTombolAktif(true);
                    JOptionPane.showMessageDialog(this, "Gagal memuat data: " + ex.getMessage());
                });
            }
        }).start();
    }

    private void simpanData() {
        String plat = tfPlat.getText().trim();
        String servis = tfServis.getText().trim();
        String kmTeks = tfKilometer.getText().trim();

        if (plat.isEmpty() || servis.isEmpty() || kmTeks.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua kolom wajib diisi!");
            return;
        }

        int km;
        try {
            km = Integer.parseInt(kmTeks);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Kilometer harus berupa angka bulat!");
            return;
        }

        setTombolAktif(false);
        lblStatus.setText("Status: Saving...");

        new Thread(() -> {
            try {
                Thread.sleep(700);
                dao.tambah(plat, servis, km);
                List<CatatanServis> dataTerbaru = dao.ambilSemua();

                SwingUtilities.invokeLater(() -> {
                    perbaruiTabel(dataTerbaru);
                    bersihkanInput();
                    lblStatus.setText("Status: Saved!");
                    setTombolAktif(true);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("Status: Failed!");
                    setTombolAktif(true);
                    JOptionPane.showMessageDialog(this, "Gagal menyimpan: " + ex.getMessage());
                });
            }
        }).start();
    }

    private void updateData() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Klik baris di tabel yang ingin diubah!");
            return;
        }

        int id = (int) model.getValueAt(row, 0);
        String plat = tfPlat.getText().trim();
        String servis = tfServis.getText().trim();
        String kmTeks = tfKilometer.getText().trim();

        if (plat.isEmpty() || servis.isEmpty() || kmTeks.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua kolom wajib diisi!");
            return;
        }

        int km;
        try {
            km = Integer.parseInt(kmTeks);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Kilometer harus berupa angka bulat!");
            return;
        }

        setTombolAktif(false);
        lblStatus.setText("Status: Updating...");

        new Thread(() -> {
            try {
                Thread.sleep(700);
                dao.ubah(id, plat, servis, km);
                List<CatatanServis> dataTerbaru = dao.ambilSemua();

                SwingUtilities.invokeLater(() -> {
                    perbaruiTabel(dataTerbaru);
                    lblStatus.setText("Status: Updated!");
                    setTombolAktif(true);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("Status: Failed!");
                    setTombolAktif(true);
                    JOptionPane.showMessageDialog(this, "Gagal mengubah: " + ex.getMessage());
                });
            }
        }).start();
    }

    private void hapusData() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Klik baris di tabel yang ingin dihapus!");
            return;
        }

        int id = (int) model.getValueAt(row, 0);

        setTombolAktif(false);
        lblStatus.setText("Status: Deleting...");

        new Thread(() -> {
            try {
                Thread.sleep(700);
                dao.hapus(id);
                List<CatatanServis> dataTerbaru = dao.ambilSemua();

                SwingUtilities.invokeLater(() -> {
                    perbaruiTabel(dataTerbaru);
                    bersihkanInput();
                    lblStatus.setText("Status: Deleted!");
                    setTombolAktif(true);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("Status: Failed!");
                    setTombolAktif(true);
                    JOptionPane.showMessageDialog(this, "Gagal menghapus: " + ex.getMessage());
                });
            }
        }).start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new ServisMotorGUI().setVisible(true);
        });
    }
}