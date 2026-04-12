package edu.cit.cauban.bandspace.repository;

import edu.cit.cauban.bandspace.model.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {
    // Inherits standard CRUD methods like findAll() and findById()
}