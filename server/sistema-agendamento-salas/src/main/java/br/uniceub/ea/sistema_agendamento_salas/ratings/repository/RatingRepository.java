package br.uniceub.ea.sistema_agendamento_salas.ratings.repository;

import br.uniceub.ea.sistema_agendamento_salas.ratings.model.Rating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RatingRepository extends JpaRepository<Rating, Long> {
    
    List<Rating> findByRoomId(Long roomId);
    
    @Query("SELECT AVG(r.score) FROM Rating r WHERE r.room.id = :roomId")
    Double findAverageScoreByRoomId(@Param("roomId") Long roomId);
    
    @Query("SELECT COUNT(r) FROM Rating r WHERE r.room.id = :roomId")
    Long countByRoomId(@Param("roomId") Long roomId);
    
    boolean existsByUserIdAndRoomId(Long userId, Long roomId);
}

