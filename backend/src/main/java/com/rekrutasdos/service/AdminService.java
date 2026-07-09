package com.rekrutasdos.service;

import com.rekrutasdos.entity.*;
import com.rekrutasdos.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final DosenRepository dosenRepository;
    private final MahasiswaRepository mahasiswaRepository;
    private final LamaranRepository lamaranRepository;
    private final LowonganRepository lowonganRepository;
    private final PenawaranMataKuliahRepository penawaranRepository;
    private final NotifikasiRepository notifikasiRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminService(UserRepository userRepository, DosenRepository dosenRepository,
                        MahasiswaRepository mahasiswaRepository, LamaranRepository lamaranRepository,
                        LowonganRepository lowonganRepository,
                        PenawaranMataKuliahRepository penawaranRepository,
                        NotifikasiRepository notifikasiRepository,
                        PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.dosenRepository = dosenRepository;
        this.mahasiswaRepository = mahasiswaRepository;
        this.lamaranRepository = lamaranRepository;
        this.lowonganRepository = lowonganRepository;
        this.penawaranRepository = penawaranRepository;
        this.notifikasiRepository = notifikasiRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Dosen> getAllDosen() {
        return dosenRepository.findAll();
    }

    public List<Mahasiswa> getAllMahasiswa() {
        return mahasiswaRepository.findAll();
    }

    @Transactional
    public User createDosen(User user, String nidn) {
        user.setRole(User.Role.dosen);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user = userRepository.save(user);
        Dosen dosen = new Dosen();
        dosen.setUser(user);
        dosen.setNidn(nidn);
        dosenRepository.save(dosen);
        return user;
    }

    @Transactional
    public User updateDosen(Integer id, User updated, String nidn) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Dosen tidak ditemukan"));
        user.setNama(updated.getNama());
        user.setEmail(updated.getEmail());
        if (updated.getPassword() != null && !updated.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(updated.getPassword()));
        }
        user = userRepository.save(user);
        dosenRepository.findById(id).ifPresent(d -> {
            d.setNidn(nidn);
            dosenRepository.save(d);
        });
        return user;
    }

    @Transactional
    public User createMahasiswa(User user, Short semester) {
        user.setRole(User.Role.mahasiswa);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user = userRepository.save(user);
        Mahasiswa mahasiswa = new Mahasiswa();
        mahasiswa.setUser(user);
        mahasiswa.setSemester(semester);
        mahasiswaRepository.save(mahasiswa);
        return user;
    }

    @Transactional
    public User updateMahasiswa(Integer id, User updated, Short semester) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Mahasiswa tidak ditemukan"));
        user.setNama(updated.getNama());
        user.setEmail(updated.getEmail());
        if (updated.getPassword() != null && !updated.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(updated.getPassword()));
        }
        user = userRepository.save(user);
        mahasiswaRepository.findById(id).ifPresent(m -> {
            m.setSemester(semester);
            mahasiswaRepository.save(m);
        });
        return user;
    }

    @Transactional
    public void deleteUser(Integer id) {
        // Delete notifikasi and lamaran for each lowongan of this dosen
        List<PenawaranMataKuliah> penawaranList = penawaranRepository.findByDosen_IdUser(id);
        for (PenawaranMataKuliah p : penawaranList) {
            List<Lowongan> lowonganList = lowonganRepository.findByPenawaran_IdPenawaran(p.getIdPenawaran());
            for (Lowongan l : lowonganList) {
                List<Lamaran> lamaranList = lamaranRepository.findByLowongan_IdLowongan(l.getIdLowongan());
                for (Lamaran lam : lamaranList) {
                    notifikasiRepository.findByLamaran_IdLamaran(lam.getIdLamaran())
                            .forEach(notif -> notifikasiRepository.delete(notif));
                    lamaranRepository.delete(lam);
                }
                lowonganRepository.delete(l);
            }
            penawaranRepository.delete(p);
        }

        // Delete notifikasi and lamaran for this mahasiswa
        List<Lamaran> lamaranMahasiswa = lamaranRepository.findByMahasiswa_IdUser(id);
        for (Lamaran lam : lamaranMahasiswa) {
            notifikasiRepository.findByLamaran_IdLamaran(lam.getIdLamaran())
                    .forEach(notif -> notifikasiRepository.delete(notif));
            lamaranRepository.delete(lam);
        }

        userRepository.deleteById(id);
    }

    public List<Lamaran> getAllLamaran() {
        return lamaranRepository.findAll();
    }

    @Transactional
    public Lamaran verifikasiLamaran(Long idLamaran, String status, String alasan) {
        Lamaran lamaran = lamaranRepository.findById(idLamaran)
                .orElseThrow(() -> new RuntimeException("Lamaran tidak ditemukan"));
        lamaran.setStatusLamaran(status);
        lamaran.setAlasanPenolakan(alasan);
        lamaran = lamaranRepository.save(lamaran);

        Notifikasi notif = new Notifikasi();
        notif.setLamaran(lamaran);
        notif.setJenisStatus(status);
        String isiEmail = "Dokumen lamaran Anda telah diverifikasi.";
        if ("ditolak".equals(status)) {
            isiEmail = "Mohon maaf, dokumen lamaran Anda ditolak.";
            if (alasan != null && !alasan.isBlank()) {
                isiEmail += " Alasan: " + alasan;
            }
        } else if ("diterima".equals(status)) {
            isiEmail = "Selamat! Dokumen lamaran Anda telah diverifikasi dan dinyatakan valid.";
        }
        notif.setIsiEmail(isiEmail);
        notif.setTanggalKirim(LocalDateTime.now());
        notif.setStatusKirim(true);
        notifikasiRepository.save(notif);

        return lamaran;
    }
}
