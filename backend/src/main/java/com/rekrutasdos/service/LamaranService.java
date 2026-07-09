package com.rekrutasdos.service;

import com.rekrutasdos.entity.Lamaran;
import com.rekrutasdos.repository.LamaranRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LamaranService {

    private final LamaranRepository lamaranRepository;

    public LamaranService(LamaranRepository lamaranRepository) {
        this.lamaranRepository = lamaranRepository;
    }

    public List<Lamaran> findAll() {
        return lamaranRepository.findAll();
    }

    public Lamaran findById(Long id) {
        return lamaranRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lamaran tidak ditemukan"));
    }

    @Transactional
    public Lamaran create(Lamaran lamaran) {
        return lamaranRepository.save(lamaran);
    }

    public List<Lamaran> findByLowongan(Integer idLowongan) {
        return lamaranRepository.findByLowongan_IdLowongan(idLowongan);
    }

    public List<Lamaran> findByMahasiswa(Integer idMahasiswa) {
        return lamaranRepository.findByMahasiswa_IdUser(idMahasiswa);
    }
}
