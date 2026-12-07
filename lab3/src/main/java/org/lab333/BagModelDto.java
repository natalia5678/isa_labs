package org.lab333;

import lombok.Builder;
import lombok.Value;
import java.util.UUID;

@Value
@Builder
public class BagModelDto implements Comparable<BagModelDto> {

    UUID id;
    String leather;
    String hardwareType;
    int sizeCm;
    double priceEur;
    String color;
    String bagLineName;

    public static BagModelDto from(BagModel m) {
        return BagModelDto.builder()
                .id(m.getId())
                .leather(m.getLeather())
                .hardwareType(m.getHardwareType())
                .sizeCm(m.getSizeCm())
                .priceEur(m.getPriceEur())
                .color(m.getColor())
                .bagLineName(m.getBagLine() == null ? null : m.getBagLine().getName())
                .build();
    }

    @Override
    public int compareTo(BagModelDto o) {
        int price_com = Double.compare(this.priceEur, o.priceEur);
        if (price_com != 0) return price_com;
        int color_com = this.color.compareTo(o.color);
        if (color_com != 0) return color_com;
        return Integer.compare(this.sizeCm, o.sizeCm);
    }
}