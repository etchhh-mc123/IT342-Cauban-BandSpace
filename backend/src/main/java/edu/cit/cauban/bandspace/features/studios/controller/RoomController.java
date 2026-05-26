package edu.cit.cauban.bandspace.features.studios.controller;

import edu.cit.cauban.bandspace.features.studios.model.Room;
import edu.cit.cauban.bandspace.features.studios.service.RoomOrderDto;
import edu.cit.cauban.bandspace.features.studios.service.RoomService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/rooms")
@CrossOrigin(origins = "http://localhost:3000")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    // Public: Get all rooms (room catalog for musicians)
    @GetMapping
    public List<Room> getAllRooms() {
        return roomService.getAllRooms();
    }

    // Public: Get single room by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getRoomById(@PathVariable Long id) {
        try {
            Room room = roomService.getRoomById(id);
            return ResponseEntity.ok(room);
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(e.getMessage());
        }
    }

    // Admin: Create a new room
    @PostMapping
    public ResponseEntity<?> createRoom(@RequestBody Room room) {
        try {
            Room created = roomService.createRoom(room);
            return ResponseEntity.status(201).body(created);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Admin: Update a room (also used to toggle MAINTENANCE status)
    @PutMapping("/{id}")
    public ResponseEntity<?> updateRoom(@PathVariable Long id, @RequestBody Room updatedRoom) {
        try {
            Room updated = roomService.updateRoom(id, updatedRoom);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(e.getMessage());
        }
    }

    // Admin: Reorder rooms
    @PutMapping("/reorder")
    public ResponseEntity<?> reorderRooms(@RequestBody List<RoomOrderDto> orders) {
        try {
            roomService.updateRoomOrders(orders);
            return ResponseEntity.ok("Rooms reordered successfully.");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Admin: Delete a room
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRoom(@PathVariable Long id) {
        try {
            roomService.deleteRoom(id);
            return ResponseEntity.ok("Room deleted successfully.");
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(e.getMessage());
        }
    }

    // Admin: Upload a room picture
    @PostMapping("/{id}/image")
    public ResponseEntity<?> uploadRoomImage(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {
        try {
            String uploadDir = "uploads/rooms/";
            Files.createDirectories(Paths.get(uploadDir));

            String ext = "";
            String original = file.getOriginalFilename();
            if (original != null && original.contains(".")) {
                ext = original.substring(original.lastIndexOf("."));
            }
            String filename = "room_" + id + "_" + UUID.randomUUID().toString().substring(0, 8) + ext;
            Path filePath = Paths.get(uploadDir + filename);
            Files.write(filePath, file.getBytes());

            String imageUrl = "/uploads/rooms/" + filename;
            Room updated = roomService.updateRoomImage(id, imageUrl);
            return ResponseEntity.ok(updated);
        } catch (IOException e) {
            return ResponseEntity.status(500).body("Image upload failed: " + e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(e.getMessage());
        }
    }

    // Admin: Remove a room picture
    @DeleteMapping("/{id}/image")
    public ResponseEntity<?> removeRoomImage(@PathVariable Long id) {
        try {
            Room updated = roomService.updateRoomImage(id, null);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(e.getMessage());
        }
    }
}
