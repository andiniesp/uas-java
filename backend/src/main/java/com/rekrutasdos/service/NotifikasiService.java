package com.rekrutasdos.service;

import com.rekrutasdos.entity.Notifikasi;
import com.rekrutasdos.repository.NotifikasiRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotifikasiService {

    private final NotifikasiRepository notifikasiRepository;

    public NotifikasiService(NotifikasiRepository notifikasiRepository) {
        this.notifikasiRepository = notifikasiRepository;
    }

    public List<Notifikasi> findAll() {
        return notifikasiRepository.findAll();
    }

    public Notifikasi findById(Long id) {
        return notifikasiRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notifikasi tidak ditemukan"));
    }

    public List<Notifikasi> findByLamaran(Long idLamaran) {
        return notifikasiRepository.findByLamaran_IdLamaran(idLamaran);
    }

    @Transactional
    public Notifikasi create(Notifikasi notifikasi) {
        return notifikasiRepository.save(notifikasi);
    }

    @Transactional
    public Notifikasi kirim(Long id) {
        Notifikasi notif = findById(id);
        notif.setStatusKirim(true);
        notif.setTanggalKirim(LocalDateTime.now());
        return notifikasiRepository.save(notif);
    }
}
