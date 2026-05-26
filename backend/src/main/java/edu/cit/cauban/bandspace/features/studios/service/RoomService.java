package edu.cit.cauban.bandspace.features.studios.service;

import edu.cit.cauban.bandspace.features.studios.model.Room;
import edu.cit.cauban.bandspace.features.studios.repository.RoomRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoomService {

    private final RoomRepository roomRepository;

    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    // Fetch all rooms (public catalog, sorted by display_order)
    public List<Room> getAllRooms() {
        return roomRepository.findAllByOrderByDisplayOrderAsc();
    }

    // Fetch a single room by ID
    public Room getRoomById(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Room not found with id: " + id));
    }

    // Admin: Create a new room
    public Room createRoom(Room room) {
        if (room.getName() == null || room.getName().trim().isEmpty()) {
            throw new RuntimeException("Room name cannot be empty.");
        }
        if (room.getStatus() == null || room.getStatus().trim().isEmpty()) {
            room.setStatus("AVAILABLE");
        }
        
        // Give new room the next display order
        long count = roomRepository.count();
        room.setDisplayOrder((int) count);

        return roomRepository.save(room);
    }

    // Admin: Update an existing room
    public Room updateRoom(Long id, Room updatedData) {
        return roomRepository.findById(id).map(room -> {
            if (updatedData.getName() != null) room.setName(updatedData.getName());
            if (updatedData.getDescription() != null) room.setDescription(updatedData.getDescription());
            if (updatedData.getEquipmentList() != null) room.setEquipmentList(updatedData.getEquipmentList());
            if (updatedData.getCapacity() > 0) room.setCapacity(updatedData.getCapacity());
            if (updatedData.getPricePerHour() > 0) room.setPricePerHour(updatedData.getPricePerHour());
            if (updatedData.getStatus() != null) room.setStatus(updatedData.getStatus());
            return roomRepository.save(room);
        }).orElseThrow(() -> new RuntimeException("Room not found with id: " + id));
    }

    // Admin: Delete a room
    public void deleteRoom(Long id) {
        if (!roomRepository.existsById(id)) {
            throw new RuntimeException("Room not found with id: " + id);
        }
        roomRepository.deleteById(id);
    }

    // Admin: Reorder multiple rooms
    public void updateRoomOrders(List<RoomOrderDto> orders) {
        for (RoomOrderDto order : orders) {
            roomRepository.findById(order.getId()).ifPresent(room -> {
                room.setDisplayOrder(order.getDisplayOrder());
                roomRepository.save(room);
            });
        }
    }

    // Admin: Update room image URL
    public Room updateRoomImage(Long id, String imageUrl) {
        return roomRepository.findById(id).map(room -> {
            room.setImageUrl(imageUrl);
            return roomRepository.save(room);
        }).orElseThrow(() -> new RuntimeException("Room not found with id: " + id));
    }
}
