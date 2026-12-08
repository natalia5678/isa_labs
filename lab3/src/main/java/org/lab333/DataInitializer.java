package org.lab333;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.UUID;

@Component
public class DataInitializer {

    private final BagLineService bagLineService;
    private final BagModelService bagModelService;

    @Autowired
    // receives BagLineService and BagModelService from the Spring container
    public DataInitializer(BagLineService bagLineService, BagModelService bagModelService) {
        this.bagLineService = bagLineService;
        this.bagModelService = bagModelService;
    }

    @PostConstruct
    // runs once automatically after the constructor finishes and after all dependencies are injected
    public void init() {
        BagLine birkin = bagLineService.save(BagLine.builder().id(UUID.randomUUID()).name("Birkin").inspirator("Jane Birkin").debutYear(1984).build());
        BagLine kelly = bagLineService.save(BagLine.builder().id(UUID.randomUUID()).name("Kelly").inspirator("Grace Kelly").debutYear(1935).build());
        BagLine constance = bagLineService.save(BagLine.builder().id(UUID.randomUUID()).name("Constance").inspirator("Constance Dumas").debutYear(1967).build());
        BagLine lindy = bagLineService.save(BagLine.builder().id(UUID.randomUUID()).name("Lindy").inspirator("Hermes Studio").debutYear(2007).build());
        BagLine picotin = bagLineService.save(BagLine.builder().id(UUID.randomUUID()).name("Picotin").inspirator("Equestrian Feed Bag").debutYear(2002).build());

        bagModelService.save(model("Togo & Alligator", "Gold", 30, 24500.0, "Noir", birkin));
        bagModelService.save(model("Epsom", "Palladium", 25, 10600.0, "Gold", birkin));
        bagModelService.save(model("Clemence", "Gold", 35, 12400.0, "Etoupe", birkin));

        bagModelService.save(model("Box Calf", "Gold", 28, 11200.0, "Rouge H", kelly));
        bagModelService.save(model("Swift", "Palladium", 25, 9800.0, "Noir", kelly));
        bagModelService.save(model("Epsom", "Gold", 32, 11800.0, "Craie", kelly));

        bagModelService.save(model("Evercolor", "Rose Gold", 18, 8300.0, "Craie", constance));
        bagModelService.save(model("Epsom", "Gold", 24, 9900.0, "Bleu Nuit", constance));

        bagModelService.save(model("Clemence", "Palladium", 26, 7650.0, "Gold", lindy));
        bagModelService.save(model("Swift", "Gold", 30, 8400.0, "Vert Cypress", lindy));
        bagModelService.save(model("Clemence", "Palladium", 20, 6900.0, "Rose Sakura", lindy));

        bagModelService.save(model("Taurillon Clemence", "Palladium", 18, 2850.0, "Gold", picotin));
        bagModelService.save(model("Taurillon Clemence", "Gold", 22, 3150.0, "Noir", picotin));
        bagModelService.save(model("Swift", "Palladium", 26, 3450.0, "Etain", picotin));
    }

    private BagModel model(String leather, String hardwareType, int sizeCm, double priceEur, String color, BagLine line) {
        return BagModel.builder()
                .id(UUID.randomUUID())
                .leather(leather)
                .hardwareType(hardwareType)
                .sizeCm(sizeCm)
                .priceEur(priceEur)
                .color(color)
                .bagLine(line)
                .build();
    }
}
