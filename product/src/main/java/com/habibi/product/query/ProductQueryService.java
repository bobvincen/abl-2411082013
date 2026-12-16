package com.habibi.product.query;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.habibi.product.query.entity.JenisProdukRead;
import com.habibi.product.query.entity.ProdukRead;
import com.habibi.product.query.repository.JenisProdukQueryRepository;
import com.habibi.product.query.repository.ProductQueryRepository;

@Service
@Transactional(value = "readTransactionManager", readOnly = true)
public class ProductQueryService {

    @Autowired
    private ProductQueryRepository productQueryRepository;

    @Autowired
    private JenisProdukQueryRepository jenisProdukQueryRepository;

    public List<ProdukRead> getAllProduk() {
        return productQueryRepository.findAll();
    }

    public ProdukRead getProdukById(Long id) {
        return productQueryRepository.findById(id).orElse(null);
    }

    public List<ProdukRead> getAllBarangByIdJenis(Long idjenis) {
        return productQueryRepository.getAllBarangByIdJenis(idjenis);
    }

    public List<JenisProdukRead> getAllJenisProduk() {
        return jenisProdukQueryRepository.findAll();
    }

    public JenisProdukRead getJenisProdukById(Long id) {
        return jenisProdukQueryRepository.findById(id).orElse(null);
    }
}

