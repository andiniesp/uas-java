package com.rekrutasdos.service;

import com.rekrutasdos.entity.*;
import com.rekrutasdos.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DosenService {

    private final DosenRepository dosenRepository;
    private final PenawaranMataKuliahRepository penawaranRepository;
    private final LowonganRepository lowonganRepository;
    private final LamaranRepository lamaranRepository;
    private final NotifikasiRepository notifikasiRepository;

    public DosenService(DosenRepository dosenRepository,
                        PenawaranMataKuliahRepository penawaranRepository,
                        LowonganRepository lowonganRepository,
                        LamaranRepository lamaranRepository,
                        NotifikasiRepository notifikasiRepository) {
        this.dosenRepository = dosenRepository;
        this.penawaranRepository = penawaranRepository;
        this.lowonganRepository = lowonganRepository;
        this.lamaranRepository = lamaranRepository;
        this.notifikasiRepository = notifikasiRepository;
    }

    public Dosen findById(Integer id) {
        return dosenRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Dosen tidak ditemukan"));
    }

    public List<PenawaranMataKuliah> getPenawaranByDosen(Integer idDosen) {
        return penawaranRepository.findByDosen_IdUser(idDosen);
    }

    @Transactional
    public PenawaranMataKuliah createPenawaran(PenawaranMataKuliah penawaran) {
        return penawaranRepository.save(penawaran);
    }

    public List<Lowongan> getLowonganByDosen(Integer idDosen) {
        List<Lowongan> list = lowonganRepository.findByPenawaran_Dosen_IdUser(idDosen);
        list.forEach(l -> {
            long count = lamaranRepository.countByLowongan_IdLowonganAndStatusLamaran(
                    l.getIdLowongan(), "diterima");
            l.setTerisi((int) count);
        });
        return list;
    }

    @Transactional
    public Lowongan createLowongan(Lowongan lowongan) {
        return lowonganRepository.save(lowongan);
    }

    public List<Lamaran> getLamaranByLowongan(Integer idLowongan) {
        return lamaranRepository.findByLowongan_IdLowongan(idLowongan);
    }

    @Transactional
    public Lamaran seleksiKandidat(Long idLamaran, Double nilaiSeleksi, String status, String alasan) {
        Lamaran lamaran = lamaranRepository.findById(idLamaran)
                .orElseThrow(() -> new RuntimeException("Lamaran tidak ditemukan"));
        lamaran.setNilaiSeleksi(nilaiSeleksi);
        lamaran.setStatusLamaran(status);
        lamaran.setAlasanPenolakan(alasan);
        if (nilaiSeleksi != null && lamaran.getNilaiMatkul() != null) {
            lamaran.setNilaiAkhir((nilaiSeleksi * 0.6) + (lamaran.getNilaiMatkul() * 0.4));
        }
        lamaran = lamaranRepository.save(lamaran);

        Notifikasi notif = new Notifikasi();
        notif.setLamaran(lamaran);
        notif.setJenisStatus(status);
        String isiEmail = switch (status) {
            case "diterima" -> "Selamat! Lamaran Anda telah diterima sebagai asisten dosen.";
            case "tidak_lolos" -> "Mohon maaf, Anda tidak lolos seleksi asisten dosen.";
            default -> "Status lamaran Anda telah diperbarui menjadi " + status + ".";
        };
        if (alasan != null && !alasan.isBlank()) {
            isiEmail += " Alasan: " + alasan;
        }
        notif.setIsiEmail(isiEmail);
        notif.setTanggalKirim(LocalDateTime.now());
        notif.setStatusKirim(true);
        notifikasiRepository.save(notif);

        return lamaran;
    }
}
