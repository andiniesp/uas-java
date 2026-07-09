package com.rekrutasdos.config;

import com.rekrutasdos.entity.*;
import com.rekrutasdos.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final AdminRepository adminRepository;
    private final DosenRepository dosenRepository;
    private final MahasiswaRepository mahasiswaRepository;
    private final MataKuliahRepository mataKuliahRepository;
    private final PenawaranMataKuliahRepository penawaranRepository;
    private final LowonganRepository lowonganRepository;
    private final LamaranRepository lamaranRepository;
    private final NotifikasiRepository notifikasiRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, AdminRepository adminRepository,
                           DosenRepository dosenRepository, MahasiswaRepository mahasiswaRepository,
                           MataKuliahRepository mataKuliahRepository,
                           PenawaranMataKuliahRepository penawaranRepository,
                           LowonganRepository lowonganRepository, LamaranRepository lamaranRepository,
                           NotifikasiRepository notifikasiRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.adminRepository = adminRepository;
        this.dosenRepository = dosenRepository;
        this.mahasiswaRepository = mahasiswaRepository;
        this.mataKuliahRepository = mataKuliahRepository;
        this.penawaranRepository = penawaranRepository;
        this.lowonganRepository = lowonganRepository;
        this.lamaranRepository = lamaranRepository;
        this.notifikasiRepository = notifikasiRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) return;

        String password = passwordEncoder.encode("password123");

        // ── USERS ──────────────────────────────────────────────────
        User adminUser = createUser("admin@asdos.com", password, "Admin Sistem", User.Role.admin);
        User dosen1 = createUser("budi@lecturer.com", password, "Dr. Budi Santoso", User.Role.dosen);
        User dosen2 = createUser("sari@lecturer.com", password, "Dr. Sari Wijaya", User.Role.dosen);
        User dosen3 = createUser("adi@lecturer.com", password, "Dr. Adi Pratama", User.Role.dosen);
        User mhs1 = createUser("rina@student.com", password, "Rina Amelia", User.Role.mahasiswa);
        User mhs2 = createUser("dimas@student.com", password, "Dimas Firmansyah", User.Role.mahasiswa);
        User mhs3 = createUser("putri@student.com", password, "Putri Ayu Lestari", User.Role.mahasiswa);
        User mhs4 = createUser("reza@student.com", password, "Reza Maulana", User.Role.mahasiswa);
        User mhs5 = createUser("dewi@student.com", password, "Dewi Sartika", User.Role.mahasiswa);

        // ── ROLES ──────────────────────────────────────────────────
        createAdmin(adminUser);
        Dosen d1 = createDosen(dosen1);
        Dosen d2 = createDosen(dosen2);
        Dosen d3 = createDosen(dosen3);
        Mahasiswa m1 = createMahasiswa(mhs1, (short) 4);
        Mahasiswa m2 = createMahasiswa(mhs2, (short) 4);
        Mahasiswa m3 = createMahasiswa(mhs3, (short) 6);
        Mahasiswa m4 = createMahasiswa(mhs4, (short) 4);
        Mahasiswa m5 = createMahasiswa(mhs5, (short) 6);

        // ── MATA KULIAH ────────────────────────────────────────────
        MataKuliah mk1 = createMatkul("IF101", "Algoritma dan Pemrograman", (short) 3);
        MataKuliah mk2 = createMatkul("IF201", "Struktur Data", (short) 3);
        MataKuliah mk3 = createMatkul("IF301", "Basis Data", (short) 3);
        MataKuliah mk4 = createMatkul("IF302", "Pemrograman Web", (short) 3);
        MataKuliah mk5 = createMatkul("IF401", "Rekayasa Perangkat Lunak", (short) 3);
        MataKuliah mk6 = createMatkul("IF402", "Jaringan Komputer", (short) 3);

        // ── PENAWARAN MATA KULIAH ──────────────────────────────────
        PenawaranMataKuliah p1 = createPenawaran(mk1, d1, "Ganjil 2025/2026", "Senin");
        PenawaranMataKuliah p2 = createPenawaran(mk2, d1, "Ganjil 2025/2026", "Rabu");
        PenawaranMataKuliah p3 = createPenawaran(mk3, d2, "Ganjil 2025/2026", "Selasa");
        PenawaranMataKuliah p4 = createPenawaran(mk4, d2, "Ganjil 2025/2026", "Kamis");
        PenawaranMataKuliah p5 = createPenawaran(mk5, d3, "Ganjil 2025/2026", "Jumat");
        PenawaranMataKuliah p6 = createPenawaran(mk6, d3, "Ganjil 2025/2026", "Sabtu");

        // ── LOWONGAN ───────────────────────────────────────────────
        LocalDate today = LocalDate.now();
        Lowongan l1 = createLowongan(p1, (short) 3, 3.0, today.minusDays(5), today.plusDays(25), "dibuka");
        Lowongan l2 = createLowongan(p2, (short) 2, 3.0, today.minusDays(5), today.plusDays(25), "dibuka");
        Lowongan l3 = createLowongan(p3, (short) 3, 3.5, today.minusDays(3), today.plusDays(20), "dibuka");
        Lowongan l4 = createLowongan(p4, (short) 2, 3.0, today.minusDays(7), today.plusDays(15), "dibuka");
        Lowongan l5 = createLowongan(p5, (short) 3, 3.2, today.minusDays(10), today.plusDays(30), "dibuka");
        Lowongan l6 = createLowongan(p6, (short) 2, 3.0, today.minusDays(1), today.plusDays(10), "dibuka");

        // ── LAMARAN ────────────────────────────────────────────────
        createLamaran(l1, m1, "khs_rina.pdf", "krs_rina.pdf", 3.5,
                "Senin", LocalTime.of(8, 0), LocalTime.of(10, 0),
                "menunggu", null, LocalDateTime.now());
        createLamaran(l1, m2, "khs_dimas.pdf", "krs_dimas.pdf", 3.7,
                "Senin", LocalTime.of(8, 0), LocalTime.of(10, 0),
                "menunggu", null, LocalDateTime.now());
        Lamaran lm3 = createLamaran(l3, m3, "khs_putri.pdf", "krs_putri.pdf", 3.8,
                "Selasa", LocalTime.of(10, 0), LocalTime.of(12, 0),
                "diterima", null, LocalDateTime.now().minusDays(2));
        Lamaran lm4 = createLamaran(l4, m1, "khs_rina.pdf", "krs_rina.pdf", 3.5,
                "Kamis", LocalTime.of(13, 0), LocalTime.of(15, 0),
                "ditolak", "IPK belum memenuhi syarat minimum",
                LocalDateTime.now().minusDays(3));
        createLamaran(l5, m4, "khs_reza.pdf", "krs_reza.pdf", 3.4,
                "Jumat", LocalTime.of(9, 0), LocalTime.of(11, 0),
                "menunggu", null, LocalDateTime.now());
        createLamaran(l6, m5, "khs_dewi.pdf", "krs_dewi.pdf", 3.6,
                "Sabtu", LocalTime.of(8, 0), LocalTime.of(10, 0),
                "menunggu", null, LocalDateTime.now());
        Lamaran lm7 = createLamaran(l2, m2, "khs_dimas.pdf", "krs_dimas.pdf", 3.7,
                "Rabu", LocalTime.of(10, 0), LocalTime.of(12, 0),
                "diterima", null, LocalDateTime.now().minusDays(1));

        // ── NOTIFIKASI ─────────────────────────────────────────────
        createNotifikasi(lm3, "diterima", "Selamat! Lamaran Anda untuk lowongan Asisten Dosen Basis Data telah DITERIMA. Silakan menghubungi dosen pengampu untuk informasi lebih lanjut.", LocalDateTime.now().minusDays(1), true);
        createNotifikasi(lm4, "ditolak", "Mohon maaf, lamaran Anda untuk lowongan Pemrograman Web ditolak. Alasan: IPK belum memenuhi syarat minimum.", LocalDateTime.now().minusDays(1), true);
        createNotifikasi(lm7, "diterima", "Selamat! Lamaran Anda untuk lowongan Asisten Dosen Struktur Data telah DITERIMA.", LocalDateTime.now().minusHours(12), true);

        System.out.println("✅ Data dummy berhasil diinisialisasi!");
    }

    private User createUser(String email, String password, String nama, User.Role role) {
        User user = new User();
        user.setEmail(email);
        user.setPassword(password);
        user.setNama(nama);
        user.setRole(role);
        return userRepository.save(user);
    }

    private void createAdmin(User user) {
        Admin admin = new Admin();
        admin.setUser(user);
        adminRepository.save(admin);
    }

    private Dosen createDosen(User user) {
        Dosen dosen = new Dosen();
        dosen.setUser(user);
        return dosenRepository.save(dosen);
    }

    private Mahasiswa createMahasiswa(User user, Short semester) {
        Mahasiswa mhs = new Mahasiswa();
        mhs.setUser(user);
        mhs.setSemester(semester);
        return mahasiswaRepository.save(mhs);
    }

    private MataKuliah createMatkul(String kode, String nama, Short sks) {
        MataKuliah mk = new MataKuliah();
        mk.setKodeMatkul(kode);
        mk.setNamaMatkul(nama);
        mk.setSks(sks);
        return mataKuliahRepository.save(mk);
    }

    private PenawaranMataKuliah createPenawaran(MataKuliah mk, Dosen dosen, String semester, String hari) {
        PenawaranMataKuliah p = new PenawaranMataKuliah();
        p.setMataKuliah(mk);
        p.setDosen(dosen);
        p.setSemester(semester);
        p.setHari(hari);
        return penawaranRepository.save(p);
    }

    private Lowongan createLowongan(PenawaranMataKuliah penawaran, Short kuota,
                                     Double syaratNilai, LocalDate buka, LocalDate tutup, String status) {
        Lowongan l = new Lowongan();
        l.setPenawaran(penawaran);
        l.setKuota(kuota);
        l.setSyaratNilaiMinimum(syaratNilai);
        l.setTanggalBuka(buka);
        l.setTanggalTutup(tutup);
        l.setStatus(status);
        return lowonganRepository.save(l);
    }

    private Lamaran createLamaran(Lowongan lowongan, Mahasiswa mahasiswa,
                                   String dokKhs, String dokKrs, Double nilaiMatkul,
                                   String hari, LocalTime mulai, LocalTime selesai,
                                   String status, String alasan, LocalDateTime tglDaftar) {
        Lamaran l = new Lamaran();
        l.setLowongan(lowongan);
        l.setMahasiswa(mahasiswa);
        l.setDokumenKhs(dokKhs);
        l.setDokumenKrs(dokKrs);
        l.setNilaiMatkul(nilaiMatkul);
        l.setJadwalHari(hari);
        l.setJadwalJamMulai(mulai);
        l.setJadwalJamSelesai(selesai);
        l.setStatusLamaran(status);
        l.setAlasanPenolakan(alasan);
        l.setTanggalDaftar(tglDaftar);
        return lamaranRepository.save(l);
    }

    private void createNotifikasi(Lamaran lamaran, String jenisStatus, String isiEmail,
                                   LocalDateTime tglKirim, boolean statusKirim) {
        Notifikasi n = new Notifikasi();
        n.setLamaran(lamaran);
        n.setJenisStatus(jenisStatus);
        n.setIsiEmail(isiEmail);
        n.setTanggalKirim(tglKirim);
        n.setStatusKirim(statusKirim);
        notifikasiRepository.save(n);
    }
}
