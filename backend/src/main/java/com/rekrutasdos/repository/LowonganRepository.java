package com.rekrutasdos.repository;

import com.rekrutasdos.entity.Lowongan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
public interface LowonganRepository extends JpaRepository<Lowongan, Integer> {
    List<Lowongan> findByPenawaran_Dosen_IdUser(Integer idDosen);
    List<Lowongan> findByStatus(String status);
    List<Lowongan> findByPenawaran_IdPenawaran(Integer idPenawaran);
}
