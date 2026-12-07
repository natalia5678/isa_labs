package org.lab333;

import lombok.*;
import java.io.Serial;
import java.io.Serializable;

@Getter
@Setter
@Builder
@ToString
@EqualsAndHashCode
public class BagModel implements Comparable<BagModel>, Serializable {

    @Serial
    private static final long serialVersionUID = 1;

    private final String leather;
    private final String hardwareType;
    private final int sizeCm;
    private final double priceEur;
    private final String color;

    @EqualsAndHashCode.Exclude
    @ToString.Exclude // prevents calling BagLine.toString()
    private BagLine bagLine;

    @ToString.Include(name = "bagLine") // acts like a foreign key; ensures two-way relationship
    private String bagLineName() {
        return bagLine == null ? "none" : bagLine.getName();
    }

    @Override
    public int compareTo(BagModel o) {
        int price_com = Double.compare(this.priceEur, o.priceEur);
        if (price_com != 0) return price_com;
        int color_com = this.color.compareTo(o.color);
        if (color_com != 0) return color_com;
        return Integer.compare(this.sizeCm, o.sizeCm);
    }

}