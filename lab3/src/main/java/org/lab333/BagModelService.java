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
    private final BagLineRepo bagLineRepository;

    @Autowired
    public BagModelService(BagModelRepo bagModelRepository, BagLineRepo bagLineRepository) {
        this.bagModelRepository = bagModelRepository;
        this.bagLineRepository = bagLineRepository;
    }

    @Transactional(readOnly = true)
    public List<BagModel> findAll() {
        return bagModelRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<BagModel> findById(UUID id) {
        return bagModelRepository.findById(id);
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

    //ADDED
    @Transactional
    public void delete(BagModel bagModel) {
        if (bagModel.getBagLine() != null) {
            bagModel.getBagLine().removeModel(bagModel); // removes also from bagline list of models
        }
        bagModelRepository.delete(bagModel);
    }

    @Transactional
    public BagModel addToLine(UUID lineId, BagModel model) { // opens one read/write jpa transaction
        BagLine managedLine = bagLineRepository.findById(lineId).orElseThrow(); // loads parent bag line; 500 if not exists
        if (model.getId() == null) {
            model.setId(UUID.randomUUID());
        }
        model.setBagLine(managedLine); // sets the owning @ManyToOne side so the bag_line_id foreign key points to the managed BagLine
        BagModel managedModel = bagModelRepository.save(model); // solves NonUniqueObjectException on flush/cascade if another instance with the same id is already in the persistence context or if save + collection mutation collides
        if (!managedLine.getModels().contains(managedModel)) {
            managedLine.getModels().add(managedModel);
        }
        return managedModel;
    }
}
