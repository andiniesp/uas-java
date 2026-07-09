package com.rekrutasdos.repository;

import com.rekrutasdos.entity.PenawaranMataKuliah;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
public interface PenawaranMataKuliahRepository extends JpaRepository<PenawaranMataKuliah, Integer> {
    List<PenawaranMataKuliah> findByDosen_IdUser(Integer idDosen);
    List<PenawaranMataKuliah> findByMataKuliah_IdMatkul(Integer idMatkul);
}
