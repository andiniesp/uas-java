package com.rekrutasdos.controller;

import com.rekrutasdos.service.LamaranService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/lamaran")
public class LamaranController {

    private final LamaranService lamaranService;

    public LamaranController(LamaranService lamaranService) {
        this.lamaranService = lamaranService;
    }

    @GetMapping
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok(lamaranService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        return ResponseEntity.ok(lamaranService.findById(id));
    }

    @GetMapping("/lowongan/{idLowongan}")
    public ResponseEntity<?> getByLowongan(@PathVariable Integer idLowongan) {
        return ResponseEntity.ok(lamaranService.findByLowongan(idLowongan));
    }

    @GetMapping("/mahasiswa/{idMahasiswa}")
    public ResponseEntity<?> getByMahasiswa(@PathVariable Integer idMahasiswa) {
        return ResponseEntity.ok(lamaranService.findByMahasiswa(idMahasiswa));
    }
}
