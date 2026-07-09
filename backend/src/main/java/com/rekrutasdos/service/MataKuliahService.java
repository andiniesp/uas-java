package com.rekrutasdos.service;

import com.rekrutasdos.entity.MataKuliah;
import com.rekrutasdos.repository.MataKuliahRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MataKuliahService {

    private final MataKuliahRepository mataKuliahRepository;

    public MataKuliahService(MataKuliahRepository mataKuliahRepository) {
        this.mataKuliahRepository = mataKuliahRepository;
    }

    public List<MataKuliah> findAll() {
        return mataKuliahRepository.findAll();
    }

    public MataKuliah findById(Integer id) {
        return mataKuliahRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Mata kuliah tidak ditemukan"));
    }

    @Transactional
    public MataKuliah create(MataKuliah mataKuliah) {
        if (mataKuliahRepository.existsByKodeMatkul(mataKuliah.getKodeMatkul())) {
            throw new RuntimeException("Kode mata kuliah sudah ada");
        }
        return mataKuliahRepository.save(mataKuliah);
    }

    @Transactional
    public MataKuliah update(Integer id, MataKuliah updated) {
        MataKuliah mk = findById(id);
        mk.setKodeMatkul(updated.getKodeMatkul());
        mk.setNamaMatkul(updated.getNamaMatkul());
        mk.setSks(updated.getSks());
        return mataKuliahRepository.save(mk);
    }

    @Transactional
    public void delete(Integer id) {
        mataKuliahRepository.deleteById(id);
    }
}
