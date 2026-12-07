package org.lab333;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Scanner;
import java.util.UUID;

@Component
public class CliRunner implements CommandLineRunner {

    private final BagLineService bagLineService;
    private final BagModelService bagModelService;
    private final ApplicationContext context;

    @Autowired
    public CliRunner(BagLineService bagLineService, BagModelService bagModelService, ApplicationContext context) {
        this.bagLineService = bagLineService;
        this.bagModelService = bagModelService;
        this.context = context;
    }

    @Override
    public void run(String... args) {
        Scanner scanner = new Scanner(System.in);
        listCommands();

        while (true) {
            System.out.print("\n> ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String cmd = scanner.nextLine().trim().toLowerCase();

            switch (cmd) {
                case "commands", "help" -> listCommands();
                case "list_categories", "list_bag_lines" -> listBagLines();
                case "list_elements", "list_bag_models" -> listBagModels();
                case "add_element", "add_bag_model" -> addBagModel(scanner);
                case "delete_element", "delete_bag_model" -> deleteBagModel(scanner);
                case "stop", "exit" -> {
                    System.out.println("Stopping application...");
                    int exitCode = SpringApplication.exit(context, () -> 0);
                    System.exit(exitCode);
                    return;
                }
                default -> System.out.println("Unknown command. Type 'commands' to list available commands.");
            }
        }
    }

    private void listCommands() {
        System.out.println("=== Available Commands ===");
        System.out.println("  commands          - List available commands");
        System.out.println("  list_bag_lines    - List all bag lines (categories)");
        System.out.println("  list_bag_models   - List all bag models (elements)");
        System.out.println("  add_bag_model     - Add a new bag model (with bag line selection)");
        System.out.println("  delete_bag_model  - Delete an existing bag model by UUID");
        System.out.println("  stop              - Stop the application");
    }

    private void listBagLines() {
        List<BagLine> lines = bagLineService.findAll();
        if (lines.isEmpty()) {
            System.out.println("No bag lines found.");
            return;
        }
        System.out.println("=== Bag Lines ===");
        for (int i = 0; i < lines.size(); i++) {
            BagLine l = lines.get(i);
            System.out.printf("%d. [%s] %s (%d, inspirator: %s)%n",
                    i + 1, l.getId(), l.getName(), l.getDebutYear(), l.getInspirator());
        }
    }

    private void listBagModels() {
        List<BagModel> models = bagModelService.findAll();
        if (models.isEmpty()) {
            System.out.println("No bag models found.");
            return;
        }
        System.out.println("=== Bag Models ===");
        for (BagModel m : models) {
            List<BagModel> byLine = m.getBagLine() != null
                    ? bagModelService.findAllByBagLine(m.getBagLine())
                    : List.of();
            String lineName = m.getBagLine() != null ? m.getBagLine().getName() : "NONE";
            System.out.printf("[%s] %s | %s | %s | %dcm | %.2f EUR | Line: %s (total in line: %d)%n",
                    m.getId(), m.getColor(), m.getLeather(), m.getHardwareType(),
                    m.getSizeCm(), m.getPriceEur(), lineName, byLine.size());
        }
    }

    private void addBagModel(Scanner scanner) {
        List<BagLine> lines = bagLineService.findAll();
        if (lines.isEmpty()) {
            System.out.println("No bag lines available.");
            return;
        }

        System.out.print("Leather: ");
        String leather = scanner.nextLine().trim();

        System.out.print("Hardware type (e.g., Gold, Palladium, Rose Gold): ");
        String hardware = scanner.nextLine().trim();

        System.out.print("Color: ");
        String color = scanner.nextLine().trim();

        System.out.print("Size (cm): ");
        int sizeCm = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Price (EUR): ");
        double priceEur = Double.parseDouble(scanner.nextLine().trim());

        System.out.println("Select bag line:");
        for (int i = 0; i < lines.size(); i++) {
            System.out.printf("  %d. %s%n", i + 1, lines.get(i).getName());
        }
        System.out.print("Number: ");
        int idx = Integer.parseInt(scanner.nextLine().trim()) - 1;
        if (idx < 0 || idx >= lines.size()) {
            System.out.println("Invalid bag line selection.");
            return;
        }

        BagModel created = BagModel.builder()
                .id(UUID.randomUUID())
                .leather(leather)
                .hardwareType(hardware)
                .color(color)
                .sizeCm(sizeCm)
                .priceEur(priceEur)
                .bagLine(lines.get(idx))
                .build();

        bagModelService.save(created);
        System.out.println("Added bag model with ID: " + created.getId());
    }

    private void deleteBagModel(Scanner scanner) {
        listBagModels();
        System.out.print("Enter UUID of bag model to delete: ");
        String input = scanner.nextLine().trim();
        try {
            UUID id = UUID.fromString(input);
            if (bagModelService.findById(id).isEmpty()) {
                System.out.println("Bag model not found.");
                return;
            }
            bagModelService.deleteById(id);
            System.out.println("Deleted bag model: " + id);
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid UUID format.");
        }
    }
}