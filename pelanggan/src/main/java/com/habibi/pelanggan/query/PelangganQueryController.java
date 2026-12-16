package com.habibi.pelanggan.query;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.habibi.pelanggan.query.entity.PelangganRead;

@RestController
@RequestMapping("/api/pelanggan")
public class PelangganQueryController {

    @Autowired
    private PelangganQueryService pelangganQueryService;

    @GetMapping
    public List<PelangganRead> getAllPelanggan() {
        return pelangganQueryService.getAllPelanggan();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PelangganRead> getPelangganById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(pelangganQueryService.findPelangganById(id));
    }
}

