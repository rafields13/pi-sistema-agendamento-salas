package br.uniceub.ea.sistema_agendamento_salas.rooms.model;

import br.uniceub.ea.sistema_agendamento_salas.resources.model.Resource;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Check;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "rooms")
@Getter
@Setter
@ToString(exclude = "resources")
@EqualsAndHashCode(exclude = "resources")
public class Room {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    @Check(constraints = "capacity >= 0")
    private int capacity;

    @Column(name = "building")
    private String building;

    @Column(name = "floor")
    private Integer floor;

    @Column(name = "grid_row")
    private Integer gridRow;

    @Column(name = "grid_col")
    private Integer gridCol;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "room_resources",
            joinColumns = @JoinColumn(name = "room_id"),
            inverseJoinColumns = @JoinColumn(name = "resource_id")
    )
    private Set<Resource> resources = new HashSet<>();
}