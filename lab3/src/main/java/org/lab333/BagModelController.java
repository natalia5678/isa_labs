package org.lab333;
import org.lab333.dto.BagModelReadDto;
import org.lab333.dto.BagModelSaveDto;
import org.lab333.dto.BagModelSummaryDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController // Combines @Controller and @ResponseBody so return values serialize directly to JSON
@RequestMapping("/api") // this one is the root so it can expose both /api/bag-models and the hierarchical /api/bag-lines/{lineId}/models routes
public class BagModelController {

    private final BagModelService bagModelService;
    private final BagLineService bagLineService;

    public BagModelController(BagModelService bagModelService, BagLineService bagLineService) {
        this.bagModelService = bagModelService;
        this.bagLineService = bagLineService;
    }

    @GetMapping("/bag-models") // lists all models as to Summary dto
    public List<BagModelSummaryDto> getAll() {
        return bagModelService.findAll().stream()
                .map(this::toSummaryDto)
                .toList();
    }

    @GetMapping("/bag-lines/{lineId}/models") // first seraches for parent line id, then all models within the line
    public ResponseEntity<List<BagModelSummaryDto>> getByLine(@PathVariable UUID lineId) {
        return bagLineService.findById(lineId)
                .map(line -> ResponseEntity.ok(
                        line.getModels().stream().map(this::toSummaryDto).toList()
                ))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/bag-lines/{lineId}/models/{modelId}") // get a particular model inside a given line
    public ResponseEntity<BagModelReadDto> getOne(
            @PathVariable UUID lineId,
            @PathVariable UUID modelId) {
        return bagModelService.findById(modelId)
                .filter(m -> m.getBagLine() != null && lineId.equals(m.getBagLine().getId())) // preventing cross-category access
                .map(m -> ResponseEntity.ok(toReadDto(m)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/bag-lines/{lineId}/models") // valid lineId
    public ResponseEntity<BagModelReadDto> create(
            @PathVariable UUID lineId,
            @RequestBody BagModelSaveDto dto) {
        return bagLineService.findById(lineId)
                .map(line -> {
                    BagModel model = BagModel.builder()
                            .leather(dto.leather())
                            .hardwareType(dto.hardwareType())
                            .sizeCm(dto.sizeCm())
                            .priceEur(dto.priceEur())
                            .color(dto.color())
                            .bagLine(line)
                            .build();
                    BagModel saved = bagModelService.addToLine(lineId, model);
                    URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                            .path("/{id}")
                            .buildAndExpand(saved.getId())
                            .toUri(); // builds a location uri from the current request + /{id} using saved.getId(), and returns 201 Created with BagModelReadDto
                    return ResponseEntity.created(location).body(toReadDto(saved)); // created + location returned
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/bag-lines/{lineId}/models/{modelId}")
    public ResponseEntity<BagModelReadDto> update(
            @PathVariable UUID lineId,
            @PathVariable UUID modelId,
            @RequestBody BagModelSaveDto dto) {
        return bagModelService.findById(modelId)
                .filter(m -> m.getBagLine() != null && lineId.equals(m.getBagLine().getId()))
                .map(existing -> {
                    existing.setLeather(dto.leather());
                    existing.setHardwareType(dto.hardwareType());
                    existing.setSizeCm(dto.sizeCm());
                    existing.setPriceEur(dto.priceEur());
                    existing.setColor(dto.color());
                    return ResponseEntity.ok(toReadDto(bagModelService.save(existing)));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/bag-lines/{lineId}/models/{modelId}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID lineId,
            @PathVariable UUID modelId) {
        return bagModelService.findById(modelId)
                .filter(m -> m.getBagLine() != null && lineId.equals(m.getBagLine().getId()))
                .map(existing -> {
                    bagModelService.delete(existing);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    private BagModelSummaryDto toSummaryDto(BagModel m) {
        return new BagModelSummaryDto(m.getId(), m.getLeather(), m.getColor(), m.getPriceEur()); // bagmodel to collection and single-read dto
    }

    private BagModelReadDto toReadDto(BagModel m) {
        return new BagModelReadDto(
                m.getId(),
                m.getBagLine() != null ? m.getBagLine().getId() : null,
                m.getLeather(),
                m.getHardwareType(),
                m.getSizeCm(),
                m.getPriceEur(),
                m.getColor()
        );
    }
}