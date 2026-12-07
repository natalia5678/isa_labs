package org.lab333;

import lombok.*;
import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Getter
@ToString
@EqualsAndHashCode
public class BagLine implements Comparable<BagLine>, Serializable {

    @Serial
    @EqualsAndHashCode.Exclude
    private static final long serialVersionUID = 1L;

    private final String name;
    private final String inspirator;
    private final int debutYear;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private final List<BagModel> models = new ArrayList<>();

    @Builder
    private BagLine(String name, String inspirator, int debutYear) {
        this.name = name;
        this.inspirator = inspirator;
        this.debutYear = debutYear;
    }

    public void addModel(BagModel model) {
        models.add(model);
        model.setBagLine(this);
    }

    @Override
    public int compareTo(BagLine o) {
        int c = name.compareTo(o.name);
        return c != 0 ? c : Integer.compare(debutYear, o.debutYear);
    }
}