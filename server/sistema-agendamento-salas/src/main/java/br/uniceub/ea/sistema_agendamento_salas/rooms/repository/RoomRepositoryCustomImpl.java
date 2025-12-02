package br.uniceub.ea.sistema_agendamento_salas.rooms.repository;

import br.uniceub.ea.sistema_agendamento_salas.resources.model.Resource;
import br.uniceub.ea.sistema_agendamento_salas.rooms.model.Room;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.CollectionUtils;

import java.util.List;

public class RoomRepositoryCustomImpl implements RoomRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<Room> findRoomsWithFilters(Specification<Room> spec, List<Long> resourceIds) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Room> query = cb.createQuery(Room.class);
        Root<Room> room = query.from(Room.class);
        query.distinct(true);

        Predicate specPredicate = null;
        if (spec != null) {
            specPredicate = spec.toPredicate(room, query, cb);
        }

        if (CollectionUtils.isEmpty(resourceIds)) {
            if (specPredicate != null) {
                query.where(specPredicate);
            }
        } else {
            Join<Room, Resource> resourceJoin = room.join("resources");
            Predicate resourcePredicate = resourceJoin.get("id").in(resourceIds);

            Predicate finalPredicate;
            if (specPredicate != null) {
                finalPredicate = cb.and(specPredicate, resourcePredicate);
            } else {
                finalPredicate = resourcePredicate;
            }
            query.where(finalPredicate);

            query.groupBy(room.get("id"));
            query.having(cb.equal(cb.count(resourceJoin), (long) resourceIds.size()));
        }

        return entityManager.createQuery(query).getResultList();
    }
}
