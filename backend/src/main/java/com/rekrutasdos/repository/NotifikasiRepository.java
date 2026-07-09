package com.rekrutasdos.repository;

import com.rekrutasdos.entity.Notifikasi;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
public interface NotifikasiRepository extends JpaRepository<Notifikasi, Long> {
    List<Notifikasi> findByLamaran_IdLamaran(Long idLamaran);
    List<Notifikasi> findByStatusKirim(Boolean statusKirim);
}
