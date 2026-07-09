package com.rekrutasdos.controller;

import com.rekrutasdos.entity.Lamaran;
import com.rekrutasdos.service.MahasiswaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalTime;
import java.util.Map;

@RestController
@RequestMapping("/api/mahasiswa")
public class MahasiswaController {

    private final MahasiswaService mahasiswaService;

    public MahasiswaController(MahasiswaService mahasiswaService) {
        this.mahasiswaService = mahasiswaService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getProfile(@PathVariable Integer id) {
        return ResponseEntity.ok(mahasiswaService.findById(id));
    }

    @GetMapping("/lowongan")
    public ResponseEntity<?> getLowonganAktif() {
        return ResponseEntity.ok(mahasiswaService.getAllLowonganAktif());
    }

    @GetMapping("/{id}/lamaran")
    public ResponseEntity<?> getLamaran(@PathVariable Integer id) {
        return ResponseEntity.ok(mahasiswaService.getLamaranByMahasiswa(id));
    }

    @PostMapping("/{idMahasiswa}/lamaran/{idLowongan}")
    public ResponseEntity<?> daftarLowongan(@PathVariable Integer idMahasiswa,
                                            @PathVariable Integer idLowongan,
                                            @RequestBody Lamaran lamaran) {
        try {
            return ResponseEntity.ok(mahasiswaService.daftarLowongan(idMahasiswa, idLowongan, lamaran));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/{idMahasiswa}/lamaran/{idLowongan}/upload")
    public ResponseEntity<?> daftarLowonganWithUpload(
            @PathVariable Integer idMahasiswa,
            @PathVariable Integer idLowongan,
            @RequestParam("nilaiMatkul") Double nilaiMatkul,
            @RequestParam("jadwalHari") String jadwalHari,
            @RequestParam("jadwalJamMulai") String jadwalJamMulai,
            @RequestParam("jadwalJamSelesai") String jadwalJamSelesai,
            @RequestParam("dokumenKhs") MultipartFile dokumenKhs,
            @RequestParam("dokumenKrs") MultipartFile dokumenKrs) {
        try {
            return ResponseEntity.ok(mahasiswaService.daftarLowonganWithUpload(
                    idMahasiswa, idLowongan, nilaiMatkul, jadwalHari,
                    LocalTime.parse(jadwalJamMulai), LocalTime.parse(jadwalJamSelesai),
                    dokumenKhs, dokumenKrs));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}
