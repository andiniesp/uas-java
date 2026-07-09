package com.rekrutasdos.repository;

import com.rekrutasdos.entity.Mahasiswa;
import org.springframework.data.jpa.repository.JpaRepository;
public interface MahasiswaRepository extends JpaRepository<Mahasiswa, Integer> {
}
