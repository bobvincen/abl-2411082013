package com.habibi.product.command;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.habibi.product.entity.JenisProduk;
import com.habibi.product.entity.Produk;

@RestController
@RequestMapping("/api/produk")
public class ProductCommandController {

    @Autowired
    private ProductCommandService productCommandService;

    @PostMapping
    public ResponseEntity<Produk> createProduk(@RequestBody Produk produk) {
        return ResponseEntity.ok(productCommandService.saveProduk(produk));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Produk> updateProduk(@PathVariable("id") Long id, @RequestBody Produk produk) {
        return ResponseEntity.ok(productCommandService.updateProduk(id, produk));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProduk(@PathVariable("id") Long id) {
        productCommandService.deleteProduk(id);
        return ResponseEntity.ok("Succes To Delete Data With ID : " + id);
    }

    @PostMapping("/jenis")
    public ResponseEntity<JenisProduk> createJenisProduk(@RequestBody JenisProduk jenisProduk) {
        return ResponseEntity.ok(productCommandService.saveJenisProduk(jenisProduk));
    }

    @PutMapping("/jenis/{id}")
    public ResponseEntity<JenisProduk> updateJenisProduk(@PathVariable("id") Long id, @RequestBody JenisProduk jenisProduk) {
        return ResponseEntity.ok(productCommandService.updateJenisProduk(id, jenisProduk));
    }

    @DeleteMapping("/jenis/{id}")
    public ResponseEntity<String> deleteJenisProduk(@PathVariable("id") Long id) {
        productCommandService.deleteJenisProduk(id);
        return ResponseEntity.ok("Succes To Delete Data With ID : " + id);
    }
}

