package com.habibi.pelanggan.command;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.habibi.pelanggan.entity.Pelanggan;

@RestController
@RequestMapping("/api/pelanggan")
public class PelangganCommandController {

    @Autowired
    private PelangganCommandService pelangganCommandService;

    @PostMapping
    public ResponseEntity<Pelanggan> createPelanggan(@RequestBody Pelanggan pelanggan) {
        return ResponseEntity.ok(pelangganCommandService.savePelanggan(pelanggan));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Pelanggan> updatePelanggan(
            @PathVariable("id") Long id,
            @RequestBody Pelanggan pelanggan) {
        return ResponseEntity.ok(pelangganCommandService.updatePelanggan(id, pelanggan));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deletePelanggan(@PathVariable("id") Long id) {
        pelangganCommandService.deletePelanggan(id);
        return ResponseEntity.ok("Succes To Delete Data With ID : " + id);
    }
}

