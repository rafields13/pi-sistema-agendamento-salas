package br.uniceub.ea.sistema_agendamento_salas.rooms.repository;

import br.uniceub.ea.sistema_agendamento_salas.rooms.model.Room;
import org.springframework.data.jpa.domain.Specification;

public class RoomSpecifications {

    public static Specification<Room> withCapacity(Integer capacity) {
        return (root, query, criteriaBuilder) -> {
            if (capacity == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.greaterThanOrEqualTo(root.get("capacity"), capacity);
        };
    }

    public static Specification<Room> withBuilding(String building) {
        return (root, query, criteriaBuilder) -> {
            if (building == null || building.isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("building"), building);
        };
    }

    public static Specification<Room> withFloor(Integer floor) {
        return (root, query, criteriaBuilder) -> {
            if (floor == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("floor"), floor);
        };
    }
}
