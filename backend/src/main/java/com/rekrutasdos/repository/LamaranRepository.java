package com.rekrutasdos.repository;

import com.rekrutasdos.entity.Lamaran;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
public interface LamaranRepository extends JpaRepository<Lamaran, Long> {
    List<Lamaran> findByMahasiswa_IdUser(Integer idMahasiswa);
    List<Lamaran> findByLowongan_IdLowongan(Integer idLowongan);
    List<Lamaran> findByLowongan_Penawaran_Dosen_IdUser(Integer idDosen);
    boolean existsByMahasiswa_IdUserAndLowongan_IdLowongan(Integer idMahasiswa, Integer idLowongan);
    long countByLowongan_IdLowonganAndStatusLamaran(Integer idLowongan, String statusLamaran);
}
