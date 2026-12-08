package org.lab333;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class BagLineService {

    private final BagLineRepo bagLineRepository;

    @Autowired
    public BagLineService(BagLineRepo bagLineRepository) {
        this.bagLineRepository = bagLineRepository; // injection by constructor
    }

    @Transactional(readOnly = true)
    public List<BagLine> findAll() {
        return bagLineRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<BagLine> findByName(String name) {
        return bagLineRepository.findByName(name);
    }

    @Transactional
    public BagLine save(BagLine bagLine) {
        if (bagLine.getId() == null) {
            bagLine.setId(UUID.randomUUID());
        }
        return bagLineRepository.save(bagLine);
    }
}