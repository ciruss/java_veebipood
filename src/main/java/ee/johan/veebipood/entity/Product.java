package ee.johan.veebipood.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String description;
    private double price;
    private int stock;
    private boolean active; // isActive panna ei saa kui kasutan Lombooki Gettereid, Settereid


    // @OneToOne
    // @ManyToOne
    // @OneToMany
    // @ManyToMany

    @ManyToOne
    private Category category;
}
