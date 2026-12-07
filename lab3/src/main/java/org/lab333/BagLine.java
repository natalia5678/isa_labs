package org.lab333;

import lombok.*;
import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;
import java.util.UUID;

@Getter
@Setter
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor(force = true)
@AllArgsConstructor
@Builder
@Entity
@Table(name = "bag_lines")
public class BagLine implements Comparable<BagLine>, Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @EqualsAndHashCode.Include
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "name", nullable = false)
    private final String name;

    @Column(name = "inspirator", nullable = false)
    private final String inspirator;

    @Column(name = "debut_year", nullable = false)
    private final int debutYear;

    // fetch = FetchType.LAZY ensures loading a BagLine does not automatically query
    // or load all its BagModel rows unless models is actually accessed.
    // cascade = CascadeType.ALL and orphanRemoval = true propagate lifecycle operations
    // and clean up detached child models if removed from the list.
    @ToString.Exclude
    @OneToMany(mappedBy = "bagLine", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private final List<BagModel> models = new ArrayList<>();

    public void addModel(BagModel model) {
        models.add(model);
        model.setBagLine(this);
    }

    public void removeModel(BagModel model) {
        models.remove(model);
        model.setBagLine(null);
    }

    @Override
    public int compareTo(BagLine o) {
        int c = name.compareTo(o.name);
        return c != 0 ? c : Integer.compare(debutYear, o.debutYear);
    }
}