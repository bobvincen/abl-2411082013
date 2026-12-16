package com.habibi.product.query;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.habibi.product.query.entity.JenisProdukRead;
import com.habibi.product.query.entity.ProdukRead;

@RestController
@RequestMapping("/api/produk")
public class ProductQueryController {

    @Autowired
    private ProductQueryService productQueryService;

    @GetMapping
    public List<ProdukRead> getAllProduk(@RequestParam(value = "idjenis", required = false) Long idjenis) {
        if (idjenis != null) {
            return productQueryService.getAllBarangByIdJenis(idjenis);
        }
        return productQueryService.getAllProduk();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProdukRead> getProdukById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(productQueryService.getProdukById(id));
    }

    @GetMapping("/jenis")
    public List<JenisProdukRead> getAllJenisProduk() {
        return productQueryService.getAllJenisProduk();
    }

    @GetMapping("/jenis/{id}")
    public ResponseEntity<JenisProdukRead> getJenisProdukById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(productQueryService.getJenisProdukById(id));
    }
}

