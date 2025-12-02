package br.uniceub.ea.sistema_agendamento_salas.resources.repository;

import br.uniceub.ea.sistema_agendamento_salas.resources.model.Resource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ResourceRepository extends JpaRepository<Resource, Long> {
}
