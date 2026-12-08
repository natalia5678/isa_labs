package org.lab333;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.EntityGraph;
import java.util.List;
import java.util.UUID;

@Repository
public interface BagModelRepo extends JpaRepository<BagModel, UUID> {

    @Override
    @EntityGraph(attributePaths = "bagLine") // to prevent listing Bag Lines
    List<BagModel> findAll();

    List<BagModel> findAllByBagLine(BagLine bagLine); // generates query from method name

    @Query("SELECT m FROM BagModel m WHERE m.bagLine.id = :bagLineId")
    List<BagModel> findAllByBagLineId(@Param("bagLineId") UUID bagLineId);

    //List<BagModel> findAllByBagLineName(String bagLineName);
}
