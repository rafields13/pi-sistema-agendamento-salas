package br.uniceub.ea.sistema_agendamento_salas.rooms.repository;


import br.uniceub.ea.sistema_agendamento_salas.rooms.model.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long>, JpaSpecificationExecutor<Room>, RoomRepositoryCustom {
}
