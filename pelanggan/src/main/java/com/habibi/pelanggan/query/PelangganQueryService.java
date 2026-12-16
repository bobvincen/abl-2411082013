package com.habibi.pelanggan.query;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.habibi.pelanggan.query.entity.PelangganRead;
import com.habibi.pelanggan.query.repository.PelangganQueryRepository;

@Service
@Transactional(value = "readTransactionManager", readOnly = true)
public class PelangganQueryService {

    @Autowired
    private PelangganQueryRepository pelangganQueryRepository;

    public List<PelangganRead> getAllPelanggan() {
        return pelangganQueryRepository.findAll();
    }

    public PelangganRead findPelangganById(Long id) {
        return pelangganQueryRepository.findById(id).orElse(null);
    }
}

