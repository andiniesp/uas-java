package com.rekrutasdos.controller;

import com.rekrutasdos.entity.Lowongan;
import com.rekrutasdos.entity.PenawaranMataKuliah;
import com.rekrutasdos.service.DosenService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/dosen")
public class DosenController {

    private final DosenService dosenService;

    public DosenController(DosenService dosenService) {
        this.dosenService = dosenService;
    }

    @GetMapping("/{id}/penawaran")
    public ResponseEntity<?> getPenawaran(@PathVariable Integer id) {
        return ResponseEntity.ok(dosenService.getPenawaranByDosen(id));
    }

    @PostMapping("/penawaran")
    public ResponseEntity<?> createPenawaran(@RequestBody PenawaranMataKuliah penawaran) {
        return ResponseEntity.ok(dosenService.createPenawaran(penawaran));
    }

    @GetMapping("/{id}/lowongan")
    public ResponseEntity<?> getLowongan(@PathVariable Integer id) {
        return ResponseEntity.ok(dosenService.getLowonganByDosen(id));
    }

    @PostMapping("/lowongan")
    public ResponseEntity<?> createLowongan(@RequestBody Lowongan lowongan) {
        return ResponseEntity.ok(dosenService.createLowongan(lowongan));
    }

    @GetMapping("/lowongan/{idLowongan}/lamaran")
    public ResponseEntity<?> getLamaranByLowongan(@PathVariable Integer idLowongan) {
        return ResponseEntity.ok(dosenService.getLamaranByLowongan(idLowongan));
    }

    @PutMapping("/lamaran/{idLamaran}/seleksi")
    public ResponseEntity<?> seleksiKandidat(@PathVariable Long idLamaran, @RequestBody Map<String, Object> body) {
        Double nilaiSeleksi = body.get("nilaiSeleksi") != null ? Double.valueOf(body.get("nilaiSeleksi").toString()) : null;
        String status = (String) body.get("status");
        String alasan = (String) body.get("alasan");
        return ResponseEntity.ok(dosenService.seleksiKandidat(idLamaran, nilaiSeleksi, status, alasan));
    }
}
