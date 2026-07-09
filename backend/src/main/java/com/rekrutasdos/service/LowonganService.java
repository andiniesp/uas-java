package com.rekrutasdos.service;

import com.rekrutasdos.entity.Lowongan;
import com.rekrutasdos.repository.LamaranRepository;
import com.rekrutasdos.repository.LowonganRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LowonganService {

    private final LowonganRepository lowonganRepository;
    private final LamaranRepository lamaranRepository;

    public LowonganService(LowonganRepository lowonganRepository,
                           LamaranRepository lamaranRepository) {
        this.lowonganRepository = lowonganRepository;
        this.lamaranRepository = lamaranRepository;
    }

    public List<Lowongan> findAll() {
        List<Lowongan> list = lowonganRepository.findAll();
        list.forEach(this::populateTerisi);
        return list;
    }

    public Lowongan findById(Integer id) {
        Lowongan lowongan = lowonganRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lowongan tidak ditemukan"));
        populateTerisi(lowongan);
        return lowongan;
    }

    private void populateTerisi(Lowongan lowongan) {
        long count = lamaranRepository.countByLowongan_IdLowonganAndStatusLamaran(
                lowongan.getIdLowongan(), "diterima");
        lowongan.setTerisi((int) count);
    }

    @Transactional
    public Lowongan create(Lowongan lowongan) {
        return lowonganRepository.save(lowongan);
    }

    @Transactional
    public Lowongan update(Integer id, Lowongan updated) {
        Lowongan lowongan = findById(id);
        lowongan.setKuota(updated.getKuota());
        lowongan.setSyaratNilaiMinimum(updated.getSyaratNilaiMinimum());
        lowongan.setTanggalBuka(updated.getTanggalBuka());
        lowongan.setTanggalTutup(updated.getTanggalTutup());
        lowongan.setStatus(updated.getStatus());
        return lowonganRepository.save(lowongan);
    }

    @Transactional
    public void delete(Integer id) {
        lowonganRepository.deleteById(id);
    }
}
