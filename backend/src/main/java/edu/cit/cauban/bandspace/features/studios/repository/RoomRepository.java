package edu.cit.cauban.bandspace.features.studios.repository;

import edu.cit.cauban.bandspace.features.studios.model.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {
    List<Room> findAllByOrderByDisplayOrderAsc();
}