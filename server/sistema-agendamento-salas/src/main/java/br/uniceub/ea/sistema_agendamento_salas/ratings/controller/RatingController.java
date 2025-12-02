package br.uniceub.ea.sistema_agendamento_salas.ratings.controller;

import br.uniceub.ea.sistema_agendamento_salas.ratings.dto.RatingRequestDto;
import br.uniceub.ea.sistema_agendamento_salas.ratings.dto.RatingResponseDto;
import br.uniceub.ea.sistema_agendamento_salas.ratings.service.RatingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ratings")
@CrossOrigin(origins = "*")
public class RatingController {

    private final RatingService ratingService;

    public RatingController(RatingService ratingService) {
        this.ratingService = ratingService;
    }

    @PostMapping
    public ResponseEntity<RatingResponseDto> createRating(@Valid @RequestBody RatingRequestDto ratingRequestDto,
                                                         Authentication authentication) {
        String userEmail = authentication.getName();
        RatingResponseDto ratingResponseDto = ratingService.createRating(ratingRequestDto, userEmail);
        return new ResponseEntity<>(ratingResponseDto, HttpStatus.CREATED);
    }

    @GetMapping("/room/{roomId}")
    public ResponseEntity<List<RatingResponseDto>> getRatingsByRoom(@PathVariable Long roomId) {
        List<RatingResponseDto> ratings = ratingService.getRatingsByRoom(roomId);
        return ResponseEntity.ok(ratings);
    }

    @GetMapping("/room/{roomId}/average")
    public ResponseEntity<Double> getAverageRating(@PathVariable Long roomId) {
        Double average = ratingService.getAverageRatingByRoom(roomId);
        return ResponseEntity.ok(average);
    }
}

