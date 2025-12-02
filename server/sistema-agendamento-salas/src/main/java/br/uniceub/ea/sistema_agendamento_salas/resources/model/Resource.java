package br.uniceub.ea.sistema_agendamento_salas.resources.model;

import br.uniceub.ea.sistema_agendamento_salas.rooms.model.Room;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "resources")
@Getter
@Setter
@ToString(exclude = "rooms")
@EqualsAndHashCode(exclude = "rooms")
public class Resource {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    private String description;

    @ManyToMany(mappedBy = "resources")
    private Set<Room> rooms = new HashSet<>();

    @Column(name = "icon_class")
    private String iconClass;
}
