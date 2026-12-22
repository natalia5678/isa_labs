package org.lab333;
import org.lab333.dto.BagLineReadDto;
import org.lab333.dto.BagLineSaveDto;
import org.lab333.dto.BagLineSummaryDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController // registers the class in mvc rest controller (return values serialize to JSON) and instance created automatically
@RequestMapping("/api/bag-lines") // sets path for categories
public class BagLineController {

    private final BagLineService bagLineService;

    public BagLineController(BagLineService bagLineService) {
        this.bagLineService = bagLineService; // contructor injection
    }

    @GetMapping // GET /api/bag-lines
    public List<BagLineSummaryDto> getAll() {
        return bagLineService.findAll().stream()
                .map(line -> new BagLineSummaryDto(line.getId(), line.getName(), line.getDebutYear())) // transforms bagline entities to bagline summary dto collection
                .toList();
    }

    @GetMapping("/{id}") // GET /api/bag-lines/1
    public ResponseEntity<BagLineReadDto> getOne(@PathVariable UUID id) { // binds path segment to id
        return bagLineService.findById(id)
                .map(line -> ResponseEntity.ok(toReadDto(line))) // 200 if ok
                .orElseGet(() -> ResponseEntity.notFound().build()); // 404 if not found
    }

    @PostMapping // creates new bagline entity as bagLinesaveDto; POST api/bag-lines
    public ResponseEntity<BagLineReadDto> create(@RequestBody BagLineSaveDto dto) { // deserializes json into save dto
        BagLine created = bagLineService.save(BagLine.builder() // translates dto to entity
                .name(dto.name())
                .inspirator(dto.inspirator())
                .debutYear(dto.debutYear())
                .build());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(toReadDto(created)); // returns 201 (created) + location header
    }

    @PutMapping("/{id}") // replaces existing bag line while preserving its id and bag models
    public ResponseEntity<BagLineReadDto> update(
            @PathVariable UUID id, // mapping path parameter to method arg
            @RequestBody BagLineSaveDto dto) { // mapping request body json to object
        return bagLineService.findById(id)
                .map(existing -> {
                    BagLine updated = bagLineService.save(BagLine.builder()
                            .id(existing.getId()) // used id
                            .name(dto.name())
                            .inspirator(dto.inspirator())
                            .debutYear(dto.debutYear())
                            .models(existing.getModels()) // used bag models
                            .build());
                    return ResponseEntity.ok(toReadDto(updated));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}") //
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        if (bagLineService.findById(id).isEmpty()) {
            return ResponseEntity.notFound().build(); // existence check
        }
        bagLineService.deleteById(id);
        return ResponseEntity.noContent().build(); // 204 - no content
    }

    private BagLineReadDto toReadDto(BagLine line) { // mapper keeping entity to dto convercion in the controller
        return new BagLineReadDto(
                line.getId(),
                line.getName(),
                line.getInspirator(),
                line.getDebutYear()
        );
    }
}