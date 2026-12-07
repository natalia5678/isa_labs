package org.lab333;

import lombok.*;
import java.io.Serial;
import java.io.Serializable;
import jakarta.persistence.*;
import java.util.UUID;

@Getter
@Setter
@Builder
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor(force = true)
@AllArgsConstructor
@Entity
@Table(name = "bag_models")
public class BagModel implements Comparable<BagModel>, Serializable {

    @Serial
    private static final long serialVersionUID = 1;

    @Id
    @EqualsAndHashCode.Include
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "leather", nullable = false)
    private String leather;

    @Column(name = "hardware_type", nullable = false)
    private String hardwareType;

    @Column(name = "size_cm", nullable = false)
    private int sizeCm;

    @Column(name = "price_eur", nullable = false)
    private double priceEur;

    @Column(name = "color", nullable = false)
    private String color;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bag_line_id", nullable = false)
    @ToString.Exclude // prevents calling BagLine.toString()
    private BagLine bagLine;

    @ToString.Include(name = "bagLine")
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