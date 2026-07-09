package com.rekrutasdos.service;

import com.rekrutasdos.entity.PenawaranMataKuliah;
import com.rekrutasdos.repository.PenawaranMataKuliahRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PenawaranService {

    private final PenawaranMataKuliahRepository penawaranRepository;

    public PenawaranService(PenawaranMataKuliahRepository penawaranRepository) {
        this.penawaranRepository = penawaranRepository;
    }

    public List<PenawaranMataKuliah> findAll() {
        return penawaranRepository.findAll();
    }

    public PenawaranMataKuliah findById(Integer id) {
        return penawaranRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Penawaran tidak ditemukan"));
    }

    @Transactional
    public PenawaranMataKuliah create(PenawaranMataKuliah penawaran) {
        return penawaranRepository.save(penawaran);
    }

    @Transactional
    public void delete(Integer id) {
        penawaranRepository.deleteById(id);
    }
}
