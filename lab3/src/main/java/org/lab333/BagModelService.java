package org.lab333;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class BagModelService {

    private final BagModelRepo bagModelRepository;

    @Autowired
    public BagModelService(BagModelRepo bagModelRepository) {
        this.bagModelRepository = bagModelRepository; // injection by constructor
    }

    @Transactional(readOnly = true)
    public List<BagModel> findAll() {
        return bagModelRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<BagModel> findById(UUID id) {
        return bagModelRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<BagModel> findAllByBagLine(BagLine bagLine) {
        return bagModelRepository.findAllByBagLine(bagLine);
    }

    @Transactional(readOnly = true)
    public List<BagModel> findAllByBagLineId(UUID bagLineId) {
        return bagModelRepository.findAllByBagLineId(bagLineId);
    }

    @Transactional
    public BagModel save(BagModel bagModel) {
        if (bagModel.getId() == null) {
            bagModel.setId(UUID.randomUUID());
        }
        return bagModelRepository.save(bagModel);
    }

    @Transactional
    public void deleteById(UUID id) {
        bagModelRepository.deleteById(id);
    }
}
