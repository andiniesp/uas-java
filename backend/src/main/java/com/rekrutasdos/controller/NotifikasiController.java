package com.rekrutasdos.controller;

import com.rekrutasdos.entity.Notifikasi;
import com.rekrutasdos.service.NotifikasiService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifikasi")
public class NotifikasiController {

    private final NotifikasiService notifikasiService;

    public NotifikasiController(NotifikasiService notifikasiService) {
        this.notifikasiService = notifikasiService;
    }

    @GetMapping
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok(notifikasiService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        return ResponseEntity.ok(notifikasiService.findById(id));
    }

    @GetMapping("/lamaran/{idLamaran}")
    public ResponseEntity<?> getByLamaran(@PathVariable Long idLamaran) {
        return ResponseEntity.ok(notifikasiService.findByLamaran(idLamaran));
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Notifikasi notifikasi) {
        return ResponseEntity.ok(notifikasiService.create(notifikasi));
    }

    @PutMapping("/{id}/kirim")
    public ResponseEntity<?> kirim(@PathVariable Long id) {
        return ResponseEntity.ok(notifikasiService.kirim(id));
    }
}
