package akademik;

import java.awt.*;
import java.sql.*;
import java.util.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class SistemInformasiAkademik extends JFrame {
    private final JTabbedPane tabs = new JTabbedPane();

    private static final LinkedHashMap<String, String> TABEL = new LinkedHashMap<>();
    static {
        TABEL.put("Admin", "tb_admin");
        TABEL.put("Guru", "tb_guru");
        TABEL.put("Siswa", "tb_siswa");
        TABEL.put("Kelas", "tb_kelas");
        TABEL.put("Pelajaran", "tb_pelajaran");
        TABEL.put("Nilai", "tb_nilai");
    }

    public SistemInformasiAkademik() {
        setTitle("Sistem Informasi Akademik SMP");
        setSize(1050, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JLabel judul = new JLabel("SISTEM INFORMASI AKADEMIK SMP", SwingConstants.CENTER);
        judul.setFont(new Font("Arial", Font.BOLD, 22));
        judul.setBorder(BorderFactory.createEmptyBorder(18, 10, 12, 10));
        add(judul, BorderLayout.NORTH);

        for (Map.Entry<String, String> item : TABEL.entrySet()) {
            tabs.addTab(item.getKey(), new CrudPanel(item.getValue()));
        }
        add(tabs, BorderLayout.CENTER);

        JLabel footer = new JLabel("Aplikasi Java Swing + MySQL", SwingConstants.CENTER);
        footer.setBorder(BorderFactory.createEmptyBorder(8, 8, 12, 8));
        add(footer, BorderLayout.SOUTH);
    }

    private class CrudPanel extends JPanel {
        private final String namaTabel;
        private final JTable table = new JTable();
        private final DefaultTableModel model = new DefaultTableModel();
        private final java.util.List<String> kolom = new ArrayList<>();
        private String primaryKey;

        CrudPanel(String namaTabel) {
            this.namaTabel = namaTabel;
            setLayout(new BorderLayout(8, 8));
            table.setModel(model);
            table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
            add(new JScrollPane(table), BorderLayout.CENTER);

            JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JButton tambah = new JButton("Tambah");
            JButton ubah = new JButton("Ubah");
            JButton hapus = new JButton("Hapus");
            JButton segarkan = new JButton("Refresh");
            tombol.add(tambah);
            tombol.add(ubah);
            tombol.add(hapus);
            tombol.add(segarkan);
            add(tombol, BorderLayout.NORTH);

            tambah.addActionListener(e -> formData(null));
            ubah.addActionListener(e -> {
                int baris = table.getSelectedRow();
                if (baris < 0) {
                    pesan("Pilih data yang akan diubah.");
                    return;
                }
                Map<String, Object> data = new LinkedHashMap<>();
                for (int i = 0; i < kolom.size(); i++) {
                    data.put(kolom.get(i), model.getValueAt(baris, i));
                }
                formData(data);
            });
            hapus.addActionListener(e -> hapusData());
            segarkan.addActionListener(e -> muatData());
            muatData();
        }

        private void muatData() {
            try (Connection c = Koneksi.getKoneksi();
                 Statement s = c.createStatement();
                 ResultSet rs = s.executeQuery("SELECT * FROM " + namaTabel)) {
                ResultSetMetaData md = rs.getMetaData();
                kolom.clear();
                model.setRowCount(0);
                model.setColumnCount(0);
                primaryKey = null;

                DatabaseMetaData dbmd = c.getMetaData();
                try (ResultSet pk = dbmd.getPrimaryKeys(c.getCatalog(), null, namaTabel)) {
                    if (pk.next()) primaryKey = pk.getString("COLUMN_NAME");
                }

                for (int i = 1; i <= md.getColumnCount(); i++) {
                    kolom.add(md.getColumnName(i));
                    model.addColumn(md.getColumnName(i));
                }
                while (rs.next()) {
                    Object[] row = new Object[kolom.size()];
                    for (int i = 0; i < kolom.size(); i++) row[i] = rs.getObject(i + 1);
                    model.addRow(row);
                }
            } catch (SQLException ex) {
                pesan("Gagal mengambil data " + namaTabel + ":\n" + ex.getMessage());
            }
        }

        private void formData(Map<String, Object> dataLama) {
            boolean edit = dataLama != null;
            JPanel form = new JPanel(new GridLayout(0, 2, 8, 6));
            Map<String, JTextField> input = new LinkedHashMap<>();

            try (Connection c = Koneksi.getKoneksi()) {
                DatabaseMetaData md = c.getMetaData();
                for (String namaKolom : kolom) {
                    if (edit && namaKolom.equalsIgnoreCase(primaryKey)) continue;

                    String tipe = "VARCHAR";
                    try (ResultSet rs = md.getColumns(c.getCatalog(), null, namaTabel, namaKolom)) {
                        if (rs.next()) tipe = rs.getString("TYPE_NAME");
                    }

                    JTextField field = new JTextField(20);
                    Object nilai = edit ? dataLama.get(namaKolom) : null;
                    if (nilai != null) field.setText(nilai.toString());

                    form.add(new JLabel(namaKolom));
                    form.add(field);
                    input.put(namaKolom, field);
                }
            } catch (SQLException ex) {
                pesan("Tidak dapat membuat form: " + ex.getMessage());
                return;
            }

            int hasil = JOptionPane.showConfirmDialog(this, new JScrollPane(form),
                edit ? "Ubah Data" : "Tambah Data", JOptionPane.OK_CANCEL_OPTION);
            if (hasil != JOptionPane.OK_OPTION) return;

            try (Connection c = Koneksi.getKoneksi()) {
                if (edit) {
                    StringJoiner set = new StringJoiner(", ");
                    for (String k : input.keySet()) set.add(k + "=?");
                    String sql = "UPDATE " + namaTabel + " SET " + set +
                        " WHERE " + primaryKey + "=?";
                    try (PreparedStatement ps = c.prepareStatement(sql)) {
                        int i = 1;
                        for (JTextField f : input.values()) ps.setString(i++, kosongKeNull(f.getText()));
                        ps.setObject(i, dataLama.get(primaryKey));
                        ps.executeUpdate();
                    }
                } else {
                    StringJoiner daftarKolom = new StringJoiner(", ");
                    StringJoiner tanda = new StringJoiner(", ");
                    for (String k : input.keySet()) {
                        daftarKolom.add(k);
                        tanda.add("?");
                    }
                    String sql = "INSERT INTO " + namaTabel + " (" + daftarKolom +
                        ") VALUES (" + tanda + ")";
                    try (PreparedStatement ps = c.prepareStatement(sql)) {
                        int i = 1;
                        for (JTextField f : input.values()) ps.setString(i++, kosongKeNull(f.getText()));
                        ps.executeUpdate();
                    }
                }
                pesan("Data berhasil " + (edit ? "diubah." : "ditambahkan."));
                muatData();
            } catch (SQLException ex) {
                pesan("Data gagal disimpan:\n" + ex.getMessage());
            }
        }

        private void hapusData() {
            int baris = table.getSelectedRow();
            if (baris < 0) {
                pesan("Pilih data yang akan dihapus.");
                return;
            }
            if (primaryKey == null) {
                pesan("Primary key tabel tidak ditemukan.");
                return;
            }
            int yakin = JOptionPane.showConfirmDialog(this, "Hapus data terpilih?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (yakin != JOptionPane.YES_OPTION) return;

            int indeksPK = kolom.indexOf(primaryKey);
            Object nilaiPK = model.getValueAt(baris, indeksPK);
            String sql = "DELETE FROM " + namaTabel + " WHERE " + primaryKey + "=?";
            try (Connection c = Koneksi.getKoneksi();
                 PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setObject(1, nilaiPK);
                ps.executeUpdate();
                pesan("Data berhasil dihapus.");
                muatData();
            } catch (SQLException ex) {
                pesan("Data tidak dapat dihapus. Pastikan data tersebut tidak sedang digunakan tabel lain.\n"
                    + ex.getMessage());
            }
        }
    }

    private static String kosongKeNull(String s) {
        return s == null || s.trim().isEmpty() ? null : s.trim();
    }

    private void pesan(String isi) {
        JOptionPane.showMessageDialog(this, isi);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SistemInformasiAkademik().setVisible(true));
    }
}
