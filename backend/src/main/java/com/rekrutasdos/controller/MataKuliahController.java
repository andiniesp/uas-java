package com.rekrutasdos.controller;

import com.rekrutasdos.entity.MataKuliah;
import com.rekrutasdos.service.MataKuliahService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/matakuliah")
public class MataKuliahController {

    private final MataKuliahService mataKuliahService;

    public MataKuliahController(MataKuliahService mataKuliahService) {
        this.mataKuliahService = mataKuliahService;
    }

    @GetMapping
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok(mataKuliahService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(mataKuliahService.findById(id));
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody MataKuliah mataKuliah) {
        try {
            return ResponseEntity.ok(mataKuliahService.create(mataKuliah));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Integer id, @RequestBody MataKuliah mataKuliah) {
        return ResponseEntity.ok(mataKuliahService.update(id, mataKuliah));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Integer id) {
        mataKuliahService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Berhasil menghapus mata kuliah"));
    }
}
