package org.lab333;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ForkJoinPool;
import java.util.stream.Collectors;

public class Main {

    private static final Path FILE = Paths.get("hermes.bin");

    public static void main(String[] args) throws Exception {

        System.out.println("Print all bag lines along with corresponding models: ");
        List<BagLine> bagLines = createData();
        bagLines.forEach(line -> {
            System.out.println(line);
            line.getModels().forEach(model -> System.out.println("- " + model));
        });
        System.out.println();

        System.out.println("Print all bag models: ");
        Set<BagModel> allBagModels = bagLines.stream()
                .flatMap(s -> s.getModels().stream())
                .collect(Collectors.toSet());
        allBagModels.stream().forEach(val -> System.out.println(val));
        System.out.println();

        System.out.println("Filter by gold hardware type, then by size and price: ");
        allBagModels.stream()
                .filter(a -> "Gold".equals(a.getHardwareType()))
                .sorted(Comparator.comparingInt(BagModel::getSizeCm).thenComparingDouble(BagModel::getPriceEur))
                .forEach(val -> System.out.println(val));
        System.out.println();

        System.out.println("Natural sorting: ");
        List<BagModelDto> dtos = allBagModels.stream()
                .map(BagModelDto::from) // conversion of each BagModel into a BagModelDto
                .sorted(BagModelDto::compareTo)
                .collect(Collectors.toList());
        dtos.forEach(val -> System.out.println(val));
        System.out.println();

        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(FILE))) {
            out.writeObject(new ArrayList<>(bagLines));
        }
        List<BagLine> loaded;
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(FILE))) {
            List<BagLine> tmp = (List<BagLine>) in.readObject();
            loaded = tmp;
        }
        System.out.println("Retrieved from binary file: ");
        loaded.forEach(line -> {
            System.out.println(line);
            line.getModels().forEach( model -> System.out.println("- " + model));
        });
        Files.deleteIfExists(FILE);
        System.out.println();

        for (int poolSize : new int[]{1, 2, 4, 8, 16}) {
            runInPool(bagLines, poolSize);
        }

    }

    private static void runInPool(List<BagLine> bagLines, int poolSize) throws InterruptedException, ExecutionException {
        System.out.println("pool size = " + poolSize);
        ForkJoinPool pool = new ForkJoinPool(poolSize);
        long start = System.currentTimeMillis();
        try {
            pool.submit(() -> bagLines.stream().parallel().forEach(Main::printBagLine)).get();
        } finally {
            pool.shutdown();
        }
        System.out.println("pool size " + poolSize + " finished in: " + (System.currentTimeMillis() - start) + " ms\n");
    }

    private static void printBagLine(BagLine bagLine) {
        bagLine.getModels().forEach(model -> {
            System.out.println("[" + Thread.currentThread().getName() + "] " + bagLine.getName() + " -> " + model.getSizeCm() + "cm " + model.getLeather() + " (" + model.getColor() + ")");
            try {
                Thread.sleep(300);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }

    private static BagModel bagModel(String leather, String hardwareType, int sizeCm, double priceEur, String color) {
        return BagModel.builder()
                .leather(leather)
                .hardwareType(hardwareType)
                .sizeCm(sizeCm)
                .priceEur(priceEur)
                .color(color)
                .build();
    }

    private static List<BagLine> createData() {
        BagLine birkin = BagLine.builder().name("Birkin").inspirator("Jane Birkin").debutYear(1984).build();
        BagLine kelly = BagLine.builder().name("Kelly").inspirator("Grace Kelly").debutYear(1935).build();
        BagLine constance = BagLine.builder().name("Constance").inspirator("Constance Dumas").debutYear(1967).build();
        BagLine lindy = BagLine.builder().name("Lindy").inspirator("Hermes Studio").debutYear(2007).build();
        BagLine picotin = BagLine.builder().name("Picotin").inspirator("Equestrian Feed Bag").debutYear(2002).build();

        birkin.addModel(bagModel("Togo & Alligator", "Gold", 30, 24500.0, "Noir"));
        birkin.addModel(bagModel("Epsom", "Palladium", 25, 10600.0, "Gold"));
        birkin.addModel(bagModel("Clemence", "Gold", 35, 12400.0, "Etoupe"));

        kelly.addModel(bagModel("Box Calf", "Gold", 28, 11200.0, "Rouge H"));
        kelly.addModel(bagModel("Swift", "Palladium", 25, 9800.0, "Noir"));
        kelly.addModel(bagModel("Epsom", "Gold", 32, 11800.0, "Craie"));

        constance.addModel(bagModel("Evercolor", "Rose Gold", 18, 8300.0, "Craie"));
        constance.addModel(bagModel("Epsom", "Gold", 24, 9900.0, "Bleu Nuit"));

        lindy.addModel(bagModel("Clemence", "Palladium", 26, 7650.0, "Gold"));
        lindy.addModel(bagModel("Swift", "Gold", 30, 8400.0, "Vert Cypress"));
        lindy.addModel(bagModel("Clemence", "Palladium", 20, 6900.0, "Rose Sakura"));

        picotin.addModel(bagModel("Taurillon Clemence", "Palladium", 18, 2850.0, "Gold"));
        picotin.addModel(bagModel("Taurillon Clemence", "Gold", 22, 3150.0, "Noir"));
        picotin.addModel(bagModel("Swift", "Palladium", 26, 3450.0, "Etain"));

        return new ArrayList<>(List.of(birkin, kelly, constance, lindy, picotin));
    }

}