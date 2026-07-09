package com.rekrutasdos.repository;

import com.rekrutasdos.entity.MataKuliah;
import org.springframework.data.jpa.repository.JpaRepository;
public interface MataKuliahRepository extends JpaRepository<MataKuliah, Integer> {
    boolean existsByKodeMatkul(String kodeMatkul);
}
