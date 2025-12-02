package br.uniceub.ea.sistema_agendamento_salas.rooms.repository;

import br.uniceub.ea.sistema_agendamento_salas.rooms.model.Room;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

public interface RoomRepositoryCustom {
    List<Room> findRoomsWithFilters(Specification<Room> spec, List<Long> resourceIds);
}
