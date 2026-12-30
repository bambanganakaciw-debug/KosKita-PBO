package koskita.core;

import com.formdev.flatlaf.FlatLightLaf;
import java.time.LocalDate;
import java.time.YearMonth;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import koskita.fitur1_akun.AuthService;
import koskita.fitur1_akun.LoginFrame;
import koskita.fitur1_akun.Pemilik;
import koskita.fitur1_akun.Penyewa;
import koskita.fitur1_akun.User;
import koskita.fitur2_kamar.Fasilitas;
import koskita.fitur2_kamar.KamarEksklusif;
import koskita.fitur2_kamar.KamarManager;
import koskita.fitur2_kamar.KamarStandar;
import koskita.fitur2_kamar.StatusKamar;
import koskita.fitur3_pemesanan.Kontrak;
import koskita.fitur3_pemesanan.PemesananManager;
import koskita.fitur4_pembayaran.EWallet;
import koskita.fitur4_pembayaran.PembayaranManager;
import koskita.fitur4_pembayaran.Tagihan;
import koskita.fitur4_pembayaran.TransferBank;
import koskita.fitur4_pembayaran.Tunai;
import koskita.fitur5_keluhan.Keluhan;
import koskita.fitur5_keluhan.KeluhanManager;
import koskita.fitur5_keluhan.NotifikasiService;
import koskita.fitur5_keluhan.StatusKeluhan;

/**
 * Entry point utama aplikasi desktop KosKita.
 * Menginisialisasi FlatLaf (FlatLightLaf), memuat seluruh service/manager lokal,
 * melakukan seed data awal saat pertama dijalankan, dan menampilkan LoginFrame.
 *
 * @author Kelompok 7 - PBO 2026 (Integrasi Bersama)
 */
public class Main {

    private static AuthService authService;
    private static KamarManager kamarManager;
    private static PemesananManager pemesananManager;
    private static PembayaranManager pembayaranManager;
    private static KeluhanManager keluhanManager;
    private static NotifikasiService notifikasiService;

    public static void main(String[] args) {
        setupLookAndFeel();
        initServices();

        if (FileUtil.dataBelumAda() || authService.getDaftarUser().isEmpty()) {
            seedDataAwal();
        } else {
            Pemilik p = authService.getPemilik();
            if (p != null && "Budi Santoso".equals(p.getNama())) {
                p.setNama("D4HAO");
                authService.simpanData();
            }
        }

        // Jalankan pengingat otomatis H-3 jatuh tempo & H-30 kontrak habis
        notifikasiService.ingatkanJatuhTempo(pembayaranManager.getSemuaTagihan());
        notifikasiService.ingatkanKontrakHabis(pemesananManager.getSemuaKontrak());

        SwingUtilities.invokeLater(Main::tampilkanLogin);
    }

    private static void setupLookAndFeel() {
        try {
            FlatLightLaf.setup();
            UIManager.put("Button.arc", 10);
            UIManager.put("Component.arc", 10);
            UIManager.put("TextComponent.arc", 10);
            UIManager.put("TabbedPane.showTabSeparators", true);
            UIManager.put("ScrollBar.thumbArc", 999);
            UIManager.put("ScrollBar.width", 10);
            UIManager.put("defaultFont", Theme.FONT_BODY);
        } catch (Exception e) {
            System.err.println("[Main] Gagal inisialisasi FlatLightLaf: " + e.getMessage());
        }
    }

    public static void initServices() {
        authService = new AuthService();
        kamarManager = new KamarManager();
        notifikasiService = new NotifikasiService(authService);

        pemesananManager = new PemesananManager(authService, kamarManager);
        pembayaranManager = new PembayaranManager(authService, pemesananManager);
        keluhanManager = new KeluhanManager(authService);

        // Hubungkan dependensi lintas fitur
        pemesananManager.setNotifikasiService(notifikasiService);
        pembayaranManager.setNotifikasiService(notifikasiService);
        keluhanManager.setNotifikasiService(notifikasiService);

        // Saat pemilik mengonfirmasi pemesanan, otomatis terbitkan tagihan bulan pertama
        pemesananManager.setOnKontrakBaru(kontrak -> {
            String periodeAwal = YearMonth.from(kontrak.getTanggalMulai()).toString();
            LocalDate jatuhTempo = kontrak.getTanggalMulai().plusDays(7);
            pembayaranManager.buatTagihanBulanan(kontrak, periodeAwal, jatuhTempo);
        });
    }

    /**
     * Membuat akun, kamar, kontrak, tagihan, keluhan, dan notifikasi awal
     * apabila folder data/ masih kosong.
     */
    public static void seedDataAwal() {
        // 1. Akun default: Pemilik & Penyewa
        Pemilik pemilik = new Pemilik(
                "USR-001", "D4HAO", "pemilik", "123",
                "0812-3456-7890", "pemilik@koskita.id",
                "KosKita Residence", "Jl. Telekomunikasi No. 1, Bojongsoang, Bandung"
        );
        Penyewa rafif = new Penyewa(
                "USR-002", "Rafif Naufal Pratama", "rafif", "123",
                "0813-9876-5432", "rafif@student.telkomuniversity.ac.id",
                "3204120102050001", "Mahasiswa Telkom University"
        );
        Penyewa nadia = new Penyewa(
                "USR-003", "Nadia Putri Rahma", "nadia", "123",
                "0857-2233-4455", "nadia@student.telkomuniversity.ac.id",
                "3204120506050002", "Mahasiswa Telkom University"
        );
        authService.register(pemilik);
        authService.register(rafif);
        authService.register(nadia);

        // 2. Kamar awal dengan foto nyata dari src/assets/
        KamarStandar k101 = new KamarStandar("101", 1, 850_000, StatusKamar.TERISI, true, "assets/kamar_standar_1.jpg");
        k101.tambahFasilitas(new Fasilitas("WiFi", 0));
        k101.tambahFasilitas(new Fasilitas("Lemari & Meja", 0));
        k101.setDeskripsi("Kamar standar minimalis dengan pencahayaan alami dan kamar mandi dalam.");

        KamarStandar k102 = new KamarStandar("102", 1, 800_000, StatusKamar.TERSEDIA, false, "assets/kamar_standar_2.jpg");
        k102.tambahFasilitas(new Fasilitas("WiFi", 0));
        k102.tambahFasilitas(new Fasilitas("Lemari & Meja", 0));
        k102.setDeskripsi("Kamar standar bersih lantai 1 dengan ventilasi balkon cerah.");

        KamarStandar k105 = new KamarStandar("105", 1, 850_000, StatusKamar.TERSEDIA, true, "assets/kamar_standar_1.jpg");
        k105.tambahFasilitas(new Fasilitas("WiFi", 0));
        k105.tambahFasilitas(new Fasilitas("Lemari & Meja", 0));
        k105.tambahFasilitas(new Fasilitas("Parkir Motor", 50_000));
        k105.setDeskripsi("Kamar standar dekat area parkir dengan kasur platform dan rak penyimpanan luas.");

        KamarEksklusif k201 = new KamarEksklusif("201", 2, 1_300_000, StatusKamar.TERSEDIA, true, true, "assets/kamar_eksklusif_3.jpg");
        k201.tambahFasilitas(new Fasilitas("WiFi", 0));
        k201.tambahFasilitas(new Fasilitas("Lemari & Meja", 0));
        k201.setDeskripsi("Kamar eksklusif desain kontemporer lengkap dengan meja belajar built-in.");

        KamarEksklusif k203 = new KamarEksklusif("203", 2, 1_200_000, StatusKamar.TERSEDIA, true, false, "assets/kamar_eksklusif_1.jpg");
        k203.tambahFasilitas(new Fasilitas("WiFi", 0));
        k203.tambahFasilitas(new Fasilitas("Lemari & Meja", 0));
        k203.setDeskripsi("Kamar eksklusif bernuansa kayu hangat, AC dingin, dan lemari cermin.");

        KamarEksklusif k205 = new KamarEksklusif("205", 2, 1_350_000, StatusKamar.TERSEDIA, true, true, "assets/kamar_eksklusif_2.jpg");
        k205.tambahFasilitas(new Fasilitas("WiFi", 0));
        k205.tambahFasilitas(new Fasilitas("Kulkas Mini", 75_000));
        k205.setDeskripsi("Kamar eksklusif premium dengan balkon pribadi, AC, water heater, dan kulkas mini.");

        kamarManager.tambahKamar(k101);
        kamarManager.tambahKamar(k102);
        kamarManager.tambahKamar(k105);
        kamarManager.tambahKamar(k201);
        kamarManager.tambahKamar(k203);
        kamarManager.tambahKamar(k205);

        // 3. Kontrak aktif untuk Rafif di Kamar 101
        Kontrak kontrakRafif = new Kontrak(
                "KTR-001", rafif, k101,
                LocalDate.now().minusMonths(2), 6, k101.hitungHargaBulanan()
        );
        pemesananManager.tambahKontrakLangsung(kontrakRafif);

        // 4. Satu pengajuan pemesanan menunggu dari Nadia untuk Kamar 201 (agar fitur konfirmasi pemilik siap dicoba)
        pemesananManager.buatPemesanan(nadia, k201, LocalDate.now().plusDays(3), 6);

        // 5. Tagihan dummy untuk Rafif (3 riwayat lunas tepat waktu + 1 tagihan aktif bulan ini)
        String periode3Lalu = YearMonth.now().minusMonths(3).toString();
        Tagihan tLunas3 = pembayaranManager.buatTagihanBulanan(kontrakRafif, periode3Lalu, LocalDate.now().minusMonths(3).withDayOfMonth(10));
        if (tLunas3 != null) {
            tLunas3.tandaiLunasTepatWaktu(new Tunai("TRX-0001", tLunas3.getJumlah()),
                    LocalDate.now().minusMonths(3).withDayOfMonth(8).atTime(10, 15));
        }

        String periode2Lalu = YearMonth.now().minusMonths(2).toString();
        Tagihan tLunas2 = pembayaranManager.buatTagihanBulanan(kontrakRafif, periode2Lalu, LocalDate.now().minusMonths(2).withDayOfMonth(10));
        if (tLunas2 != null) {
            tLunas2.tandaiLunasTepatWaktu(new EWallet("TRX-0002", "GoPay", rafif.getNoHp()),
                    LocalDate.now().minusMonths(2).withDayOfMonth(9).atTime(14, 30));
        }

        String periodeLalu = YearMonth.now().minusMonths(1).toString();
        Tagihan tLunas = pembayaranManager.buatTagihanBulanan(kontrakRafif, periodeLalu, LocalDate.now().minusMonths(1).withDayOfMonth(10));
        if (tLunas != null) {
            TransferBank trf = new TransferBank("TRX-0003", "BCA", "7750891234", "TRF-KOSKITA-003");
            tLunas.tandaiLunasTepatWaktu(trf, LocalDate.now().minusMonths(1).withDayOfMonth(7).atTime(9, 45));
        }
        pembayaranManager.simpanData();

        String periodeIni = YearMonth.now().toString();
        pembayaranManager.buatTagihanBulanan(kontrakRafif, periodeIni, LocalDate.now().plusDays(2));

        // 6. Keluhan dummy untuk Rafif
        Keluhan klh1 = keluhanManager.ajukan(rafif, "WiFi & Internet",
                "Sinyal WiFi lantai 1 sempat melambat saat malam hari.", LocalDate.now().minusDays(5), false);
        if (klh1 != null) {
            keluhanManager.ubahStatus(klh1.getIdKeluhan(), StatusKeluhan.SELESAI,
                    "Router lantai 1 sudah diperbarui dan koneksi kembali stabil.");
        }
        keluhanManager.ajukan(rafif, "Listrik",
                "Stop kontak dekat meja belajar agak longgar, mohon dicek.", LocalDate.now().minusDays(1), false);

        // 7. Pengumuman awal
        notifikasiService.kirim(rafif,
                "[Pengumuman] Selamat Datang di KosKita!",
                "Terima kasih telah tinggal di KosKita Residence. Pembayaran sewa dapat dilakukan melalui Tunai, Transfer Bank, atau E-Wallet.");
    }

    public static void tampilkanLogin() {
        LoginFrame loginFrame = new LoginFrame(authService, Main::bukaDashboard);
        loginFrame.setVisible(true);
    }

    public static void bukaDashboard(User user) {
        // Jalankan pengingat otomatis H-3 jatuh tempo & H-30 kontrak habis setiap kali user login
        notifikasiService.ingatkanJatuhTempo(pembayaranManager.getSemuaTagihan());
        notifikasiService.ingatkanKontrakHabis(pemesananManager.getSemuaKontrak());

        if (user instanceof Pemilik pemilik) {
            DashboardPemilikFrame frame = new DashboardPemilikFrame(
                    pemilik, authService, kamarManager, pemesananManager,
                    pembayaranManager, keluhanManager, notifikasiService,
                    Main::tampilkanLogin
            );
            frame.setVisible(true);
        } else if (user instanceof Penyewa penyewa) {
            DashboardPenyewaFrame frame = new DashboardPenyewaFrame(
                    penyewa, authService, kamarManager, pemesananManager,
                    pembayaranManager, keluhanManager,
                    Main::tampilkanLogin
            );
            frame.setVisible(true);
        }
    }
}
