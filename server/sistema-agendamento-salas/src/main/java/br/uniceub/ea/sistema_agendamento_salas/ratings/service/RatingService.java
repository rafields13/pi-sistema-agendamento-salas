package br.uniceub.ea.sistema_agendamento_salas.ratings.service;

import br.uniceub.ea.sistema_agendamento_salas.auth.dto.UserDto;
import br.uniceub.ea.sistema_agendamento_salas.auth.model.User;
import br.uniceub.ea.sistema_agendamento_salas.auth.repository.UserRepository;
import br.uniceub.ea.sistema_agendamento_salas.exceptions.ResourceNotFoundException;
import br.uniceub.ea.sistema_agendamento_salas.ratings.dto.RatingRequestDto;
import br.uniceub.ea.sistema_agendamento_salas.ratings.dto.RatingResponseDto;
import br.uniceub.ea.sistema_agendamento_salas.ratings.model.Rating;
import br.uniceub.ea.sistema_agendamento_salas.ratings.repository.RatingRepository;
import br.uniceub.ea.sistema_agendamento_salas.rooms.model.Room;
import br.uniceub.ea.sistema_agendamento_salas.rooms.repository.RoomRepository;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RatingService {

    private final RatingRepository ratingRepository;
    private final UserRepository userRepository;
    private final RoomRepository roomRepository;

    public RatingService(RatingRepository ratingRepository,
                        UserRepository userRepository,
                        RoomRepository roomRepository) {
        this.ratingRepository = ratingRepository;
        this.userRepository = userRepository;
        this.roomRepository = roomRepository;
    }

    @Transactional
    public RatingResponseDto createRating(RatingRequestDto ratingRequestDto, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado com o email: " + userEmail));

        Room room = roomRepository.findById(ratingRequestDto.getRoomId())
                .orElseThrow(() -> new ResourceNotFoundException("Sala não encontrada com o id: " + ratingRequestDto.getRoomId()));

        if (ratingRepository.existsByUserIdAndRoomId(user.getId(), room.getId())) {
            throw new IllegalStateException("Você já avaliou esta sala.");
        }

        Rating newRating = new Rating();
        newRating.setUser(user);
        newRating.setRoom(room);
        newRating.setScore(ratingRequestDto.getScore());
        newRating.setComment(ratingRequestDto.getComment());

        Rating savedRating = ratingRepository.save(newRating);
        return convertToDto(savedRating);
    }

    @Transactional(readOnly = true)
    public List<RatingResponseDto> getRatingsByRoom(Long roomId) {
        List<Rating> ratings = ratingRepository.findByRoomId(roomId);
        return ratings.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Double getAverageRatingByRoom(Long roomId) {
        return ratingRepository.findAverageScoreByRoomId(roomId);
    }

    private RatingResponseDto convertToDto(Rating rating) {
        RatingResponseDto dto = new RatingResponseDto();
        dto.setId(rating.getId());
        dto.setScore(rating.getScore());
        dto.setComment(rating.getComment());
        dto.setCreatedAt(rating.getCreatedAt());
        dto.setRoomId(rating.getRoom().getId());

        User user = rating.getUser();
        UserDto userDto = new UserDto(user.getId(), user.getName(), user.getEmail(), user.getRole());
        dto.setUser(userDto);

        return dto;
    }
}

