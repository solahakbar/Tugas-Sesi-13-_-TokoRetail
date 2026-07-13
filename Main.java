import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class Main {

    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        int pilihan;
        do {
            tampilkanMenu();
            pilihan = bacaPilihan();

            switch (pilihan) {
                case 1:
                    tampilSemuaData();
                    break;
                case 2:
                    tambahData();
                    break;
                case 3:
                    cariData();
                    break;
                case 4:
                    ubahData();
                    break;
                case 5:
                    hapusData();
                    break;
                case 0:
                    System.out.println("Terima kasih, program selesai.");
                    break;
                default:
                    System.out.println("Pilihan tidak valid!");
            }
            System.out.println();
        } while (pilihan != 0);

        scanner.close();
    }

    static void tampilkanMenu() {
        System.out.println("+----------------------------+");
        System.out.println("|      MENU TOKO RETAIL      |");
        System.out.println("+----------------------------+");
        System.out.println("| 1. Tampil Semua Data       |");
        System.out.println("| 2. Tambah Data             |");
        System.out.println("| 3. Cari Data               |");
        System.out.println("| 4. Ubah Data               |");
        System.out.println("| 5. Hapus Data              |");
        System.out.println("| 0. Keluar                  |");
        System.out.println("+----------------------------+");
        System.out.print("Pilihan : ");
    }

    static int bacaPilihan() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    static void tampilSemuaData() {
        String sql = "SELECT * FROM barang ORDER BY id";
        System.out.println("\n           DAFTAR BARANG TOKO RETAIL");
        System.out.println("---------------------------------------------------");
        System.out.printf("%-3s %-6s %-20s %-10s %-6s%n", "#", "Kode", "Nama Barang", "Harga", "Stok");
        System.out.println("---------------------------------------------------");

        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            int no = 1;
            while (rs.next()) {
                System.out.printf("%-3d %-6s %-20s %-10d %-6d%n",
                        no++,
                        rs.getString("kode"),
                        rs.getString("nama_barang"),
                        rs.getInt("harga"),
                        rs.getInt("stok"));
            }
            System.out.println("---------------------------------------------------");
            System.out.println("Total: " + (no - 1) + " barang");

        } catch (SQLException e) {
            System.out.println("Gagal mengambil data: " + e.getMessage());
        }
    }

    static void tambahData() {
        System.out.println("\n=== TAMBAH DATA BARANG ===");
        System.out.print("Kode Barang   : ");
        String kode = scanner.nextLine().trim();
        System.out.print("Nama Barang   : ");
        String nama = scanner.nextLine().trim();
        System.out.print("Harga         : ");
        int harga = bacaAngka();
        System.out.print("Stok          : ");
        int stok = bacaAngka();

        String sql = "INSERT INTO barang (kode, nama_barang, harga, stok) VALUES (?, ?, ?, ?)";

        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, kode);
            ps.setString(2, nama);
            ps.setInt(3, harga);
            ps.setInt(4, stok);

            int result = ps.executeUpdate();
            if (result > 0) {
                System.out.println("Data berhasil ditambahkan!");
            }

        } catch (SQLException e) {
            System.out.println("Gagal menambah data: " + e.getMessage());
        }
    }

    static void cariData() {
        System.out.println("\n=== CARI DATA BARANG ===");
        System.out.print("Masukkan kode atau nama barang: ");
        String keyword = scanner.nextLine().trim();

        String sql = "SELECT * FROM barang WHERE kode LIKE ? OR nama_barang LIKE ? ORDER BY id";

        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");

            try (ResultSet rs = ps.executeQuery()) {
                System.out.println("---------------------------------------------------");
                System.out.printf("%-3s %-6s %-20s %-10s %-6s%n", "#", "Kode", "Nama Barang", "Harga", "Stok");
                System.out.println("---------------------------------------------------");

                int no = 1;
                while (rs.next()) {
                    System.out.printf("%-3d %-6s %-20s %-10d %-6d%n",
                            no++,
                            rs.getString("kode"),
                            rs.getString("nama_barang"),
                            rs.getInt("harga"),
                            rs.getInt("stok"));
                }
                System.out.println("---------------------------------------------------");
                if (no == 1) {
                    System.out.println("Data tidak ditemukan.");
                }
            }

        } catch (SQLException e) {
            System.out.println("Gagal mencari data: " + e.getMessage());
        }
    }

    static void ubahData() {
        System.out.println("\n=== UBAH DATA BARANG ===");
        System.out.print("Masukkan kode barang yang ingin diubah: ");
        String kode = scanner.nextLine().trim();

        String cekSql = "SELECT * FROM barang WHERE kode = ?";
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement cekPs = conn.prepareStatement(cekSql)) {

            cekPs.setString(1, kode);
            ResultSet rs = cekPs.executeQuery();

            if (!rs.next()) {
                System.out.println("Data dengan kode " + kode + " tidak ditemukan.");
                return;
            }

            System.out.println("Data ditemukan: " + rs.getString("nama_barang")
                    + " | Harga: " + rs.getInt("harga") + " | Stok: " + rs.getInt("stok"));

            System.out.print("Nama Barang baru : ");
            String nama = scanner.nextLine().trim();
            System.out.print("Harga baru       : ");
            int harga = bacaAngka();
            System.out.print("Stok baru        : ");
            int stok = bacaAngka();

            String updateSql = "UPDATE barang SET nama_barang = ?, harga = ?, stok = ? WHERE kode = ?";
            try (PreparedStatement updatePs = conn.prepareStatement(updateSql)) {
                updatePs.setString(1, nama);
                updatePs.setInt(2, harga);
                updatePs.setInt(3, stok);
                updatePs.setString(4, kode);

                int result = updatePs.executeUpdate();
                if (result > 0) {
                    System.out.println("Data berhasil diubah!");
                }
            }

        } catch (SQLException e) {
            System.out.println("Gagal mengubah data: " + e.getMessage());
        }
    }

    static void hapusData() {
        System.out.println("\n=== HAPUS DATA BARANG ===");
        System.out.print("Masukkan kode barang yang ingin dihapus: ");
        String kode = scanner.nextLine().trim();

        String cekSql = "SELECT * FROM barang WHERE kode = ?";
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement cekPs = conn.prepareStatement(cekSql)) {

            cekPs.setString(1, kode);
            ResultSet rs = cekPs.executeQuery();

            if (!rs.next()) {
                System.out.println("Data dengan kode " + kode + " tidak ditemukan.");
                return;
            }

            System.out.print("Yakin ingin menghapus '" + rs.getString("nama_barang") + "'? (y/n): ");
            String konfirmasi = scanner.nextLine().trim().toLowerCase();

            if (konfirmasi.equals("y")) {
                String deleteSql = "DELETE FROM barang WHERE kode = ?";
                try (PreparedStatement deletePs = conn.prepareStatement(deleteSql)) {
                    deletePs.setString(1, kode);
                    int result = deletePs.executeUpdate();
                    if (result > 0) {
                        System.out.println("Data berhasil dihapus!");
                    }
                }
            } else {
                System.out.println("Penghapusan dibatalkan.");
            }

        } catch (SQLException e) {
            System.out.println("Gagal menghapus data: " + e.getMessage());
        }
    }

    static int bacaAngka() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Input tidak valid, dianggap 0.");
            return 0;
        }
    }
}