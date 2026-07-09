package com.rekrutasdos.controller;

import com.rekrutasdos.entity.PenawaranMataKuliah;
import com.rekrutasdos.service.PenawaranService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/penawaran")
public class PenawaranController {

    private final PenawaranService penawaranService;

    public PenawaranController(PenawaranService penawaranService) {
        this.penawaranService = penawaranService;
    }

    @GetMapping
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok(penawaranService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(penawaranService.findById(id));
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody PenawaranMataKuliah penawaran) {
        return ResponseEntity.ok(penawaranService.create(penawaran));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Integer id) {
        penawaranService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Berhasil menghapus penawaran"));
    }
}
