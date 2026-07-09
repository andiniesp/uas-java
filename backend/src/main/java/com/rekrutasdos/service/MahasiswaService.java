package com.rekrutasdos.service;

import com.rekrutasdos.entity.*;
import com.rekrutasdos.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class MahasiswaService {

    private final MahasiswaRepository mahasiswaRepository;
    private final LowonganRepository lowonganRepository;
    private final LamaranRepository lamaranRepository;

    @Value("${file.upload-dir}")
    private String uploadDir;

    public MahasiswaService(MahasiswaRepository mahasiswaRepository,
                            LowonganRepository lowonganRepository,
                            LamaranRepository lamaranRepository) {
        this.mahasiswaRepository = mahasiswaRepository;
        this.lowonganRepository = lowonganRepository;
        this.lamaranRepository = lamaranRepository;
    }

    public Mahasiswa findById(Integer id) {
        return mahasiswaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Mahasiswa tidak ditemukan"));
    }

    public List<Lowongan> getAllLowonganAktif() {
        List<Lowongan> list = lowonganRepository.findByStatus("dibuka");
        list.forEach(l -> {
            long count = lamaranRepository.countByLowongan_IdLowonganAndStatusLamaran(
                    l.getIdLowongan(), "diterima");
            l.setTerisi((int) count);
        });
        return list;
    }

    public List<Lamaran> getLamaranByMahasiswa(Integer idMahasiswa) {
        return lamaranRepository.findByMahasiswa_IdUser(idMahasiswa);
    }

    @Transactional
    public Lamaran daftarLowongan(Integer idMahasiswa, Integer idLowongan, Lamaran lamaran) {
        if (lamaranRepository.existsByMahasiswa_IdUserAndLowongan_IdLowongan(idMahasiswa, idLowongan)) {
            throw new RuntimeException("Anda sudah mendaftar di lowongan ini");
        }

        Lowongan lowongan = lowonganRepository.findById(idLowongan)
                .orElseThrow(() -> new RuntimeException("Lowongan tidak ditemukan"));

        Mahasiswa mahasiswa = mahasiswaRepository.findById(idMahasiswa)
                .orElseThrow(() -> new RuntimeException("Mahasiswa tidak ditemukan"));

        lamaran.setMahasiswa(mahasiswa);
        lamaran.setLowongan(lowongan);
        lamaran.setTanggalDaftar(LocalDateTime.now());
        lamaran.setStatusLamaran("menunggu");
        return lamaranRepository.save(lamaran);
    }

    @Transactional
    public Lamaran daftarLowonganWithUpload(Integer idMahasiswa, Integer idLowongan,
                                             Double nilaiMatkul, String jadwalHari,
                                             LocalTime jadwalJamMulai, LocalTime jadwalJamSelesai,
                                             MultipartFile dokumenKhs, MultipartFile dokumenKrs) {
        if (lamaranRepository.existsByMahasiswa_IdUserAndLowongan_IdLowongan(idMahasiswa, idLowongan)) {
            throw new RuntimeException("Anda sudah mendaftar di lowongan ini");
        }

        Lowongan lowongan = lowonganRepository.findById(idLowongan)
                .orElseThrow(() -> new RuntimeException("Lowongan tidak ditemukan"));

        Mahasiswa mahasiswa = mahasiswaRepository.findById(idMahasiswa)
                .orElseThrow(() -> new RuntimeException("Mahasiswa tidak ditemukan"));

        String khsPath = saveFile(dokumenKhs);
        String krsPath = saveFile(dokumenKrs);

        Lamaran lamaran = new Lamaran();
        lamaran.setMahasiswa(mahasiswa);
        lamaran.setLowongan(lowongan);
        lamaran.setNilaiMatkul(nilaiMatkul);
        lamaran.setJadwalHari(jadwalHari);
        lamaran.setJadwalJamMulai(jadwalJamMulai);
        lamaran.setJadwalJamSelesai(jadwalJamSelesai);
        lamaran.setDokumenKhs(khsPath);
        lamaran.setDokumenKrs(krsPath);
        lamaran.setTanggalDaftar(LocalDateTime.now());
        lamaran.setStatusLamaran("menunggu");
        return lamaranRepository.save(lamaran);
    }

    private String saveFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("File tidak boleh kosong");
        }
        try {
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path filePath = uploadPath.resolve(fileName);
            Files.copy(file.getInputStream(), filePath);
            return fileName;
        } catch (IOException e) {
            throw new RuntimeException("Gagal menyimpan file: " + e.getMessage());
        }
    }
}
