package br.uniceub.ea.sistema_agendamento_salas.rooms.service;

import br.uniceub.ea.sistema_agendamento_salas.bookings.repository.BookingRepository;
import br.uniceub.ea.sistema_agendamento_salas.exceptions.ResourceNotFoundException;
import br.uniceub.ea.sistema_agendamento_salas.resources.dto.ResourceSummaryDto;
import br.uniceub.ea.sistema_agendamento_salas.resources.model.Resource;
import br.uniceub.ea.sistema_agendamento_salas.resources.repository.ResourceRepository;
import br.uniceub.ea.sistema_agendamento_salas.rooms.dto.RoomDto;
import br.uniceub.ea.sistema_agendamento_salas.rooms.model.Room;
import br.uniceub.ea.sistema_agendamento_salas.rooms.repository.RoomRepository;
import br.uniceub.ea.sistema_agendamento_salas.rooms.repository.RoomSpecifications;
import br.uniceub.ea.sistema_agendamento_salas.ratings.repository.RatingRepository;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class RoomService {

    private final RoomRepository roomRepository;
    private final ResourceRepository resourceRepository;
    private final BookingRepository bookingRepository;
    private final RatingRepository ratingRepository;
    // A injeção do FloorLayoutRepository foi REMOVIDA

    public RoomService(RoomRepository roomRepository,
                       ResourceRepository resourceRepository,
                       BookingRepository bookingRepository,
                       RatingRepository ratingRepository) {
        this.roomRepository = roomRepository;
        this.resourceRepository = resourceRepository;
        this.bookingRepository = bookingRepository;
        this.ratingRepository = ratingRepository;
    }

    // ALTERAÇÃO: Método renomeado para 'findAll' e retorna List<RoomDto>
    @Transactional(readOnly = true)
    public List<RoomDto> findAll(LocalDateTime startTime, LocalDateTime endTime) {
        List<Room> rooms = roomRepository.findAll();
        
        Set<Long> occupiedRoomIds;
        if (startTime == null || endTime == null) {
            occupiedRoomIds = bookingRepository.findOccupiedRoomIds(LocalDateTime.now());
        } else {
            occupiedRoomIds = bookingRepository.findRoomIdsWithConflicts(startTime, endTime);
        }

        return rooms.stream()
                .map(room -> convertToDto(room, occupiedRoomIds))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<RoomDto> searchRooms(Integer capacity, String building, Integer floor, List<Long> resourceIds) {
        Specification<Room> spec = Specification.where(RoomSpecifications.withCapacity(capacity))
                .and(RoomSpecifications.withBuilding(building))
                .and(RoomSpecifications.withFloor(floor));

        List<Room> rooms;
        if (CollectionUtils.isEmpty(resourceIds)) {
            rooms = roomRepository.findAll(spec);
        } else {
            rooms = roomRepository.findRoomsWithFilters(spec, resourceIds);
        }

        Set<Long> occupiedRoomIds = bookingRepository.findOccupiedRoomIds(LocalDateTime.now());

        return rooms.stream()
                .map(room -> convertToDto(room, occupiedRoomIds))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public RoomDto findById(Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sala não encontrada com o id: " + id));

        return convertToDto(room);
    }

    @Transactional
    public RoomDto create(RoomDto roomDto) {
        Room room = new Room();
        room.setName(roomDto.getName());
        room.setCapacity(roomDto.getCapacity());
        room.setBuilding(roomDto.getBuilding());
        room.setFloor(roomDto.getFloor());
        room.setGridRow(roomDto.getGridRow());
        room.setGridCol(roomDto.getGridCol());

        if (roomDto.getResourceIds() != null && !roomDto.getResourceIds().isEmpty()) {
            Set<Resource> resources =
                    new HashSet<>(resourceRepository.findAllById(roomDto.getResourceIds()));
            room.setResources(resources);
        }

        Room savedRoom = roomRepository.save(room);
        return convertToDto(savedRoom);
    }

    @Transactional
    public RoomDto update(Long id, RoomDto roomDto) {
        Room existingRoom = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sala não encontrada com o id: " + id));

        existingRoom.setName(roomDto.getName());
        existingRoom.setCapacity(roomDto.getCapacity());
        existingRoom.setBuilding(roomDto.getBuilding());
        existingRoom.setFloor(roomDto.getFloor());
        existingRoom.setGridRow(roomDto.getGridRow());
        existingRoom.setGridCol(roomDto.getGridCol());

        Set<Resource> newResources = new HashSet<>();
        if (roomDto.getResourceIds() != null && !roomDto.getResourceIds().isEmpty()) {
            newResources =
                    new HashSet<>(resourceRepository.findAllById(roomDto.getResourceIds()));
        }
        existingRoom.setResources(newResources);

        Room updatedRoom = roomRepository.save(existingRoom);
        return convertToDto(updatedRoom);
    }

    @Transactional
    public void delete(Long id) {
        if (!roomRepository.existsById(id)) {
            throw new ResourceNotFoundException("Sala não encontrada com o id: " + id);
        }
        roomRepository.deleteById(id);
    }

    private RoomDto convertToDto(Room room, Set<Long> occupiedRoomIds) {
        RoomDto roomDto = new RoomDto();
        roomDto.setId(room.getId());
        roomDto.setName(room.getName());
        roomDto.setCapacity(room.getCapacity());
        roomDto.setBuilding(room.getBuilding());
        roomDto.setFloor(room.getFloor());
        roomDto.setGridRow(room.getGridRow());
        roomDto.setGridCol(room.getGridCol());

        boolean isOccupied = occupiedRoomIds.contains(room.getId());
        roomDto.setStatus(isOccupied ? "ocupada" : "disponível");

        if (room.getResources() != null) {
            roomDto.setResourceIds(room.getResources().stream()
                    .map(Resource::getId)
                    .collect(Collectors.toSet()));

            // ALTERAÇÃO: Passando o iconClass para o DTO de resumo
            roomDto.setResources(room.getResources().stream()
                    .map(resource -> new ResourceSummaryDto(resource.getId(),
                            resource.getName(), resource.getIconClass()))
                    .collect(Collectors.toList()));
        }
        
        // Adicionar informações de avaliação
        Double averageRating = ratingRepository.findAverageScoreByRoomId(room.getId());
        Long ratingCount = ratingRepository.countByRoomId(room.getId());
        roomDto.setAverageRating(averageRating);
        roomDto.setRatingCount(ratingCount);
        
        return roomDto;
    }
    
    private RoomDto convertToDto(Room room) {
        LocalDateTime now = LocalDateTime.now();
        Set<Long> occupiedRoomIds = bookingRepository.findOccupiedRoomIds(now);
        return convertToDto(room, occupiedRoomIds);
    }
}