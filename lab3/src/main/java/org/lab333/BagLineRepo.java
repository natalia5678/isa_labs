package org.lab333;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface BagLineRepo extends JpaRepository<BagLine, UUID> { // provides CRUD
    Optional<BagLine> findByName(String name);
}