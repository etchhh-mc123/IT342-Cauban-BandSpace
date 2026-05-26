package edu.cit.cauban.bandspace;

import edu.cit.cauban.bandspace.features.studios.model.Room;
import edu.cit.cauban.bandspace.features.studios.repository.RoomRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootApplication
public class BandspaceApplication {

    public static void main(String[] args) {
        SpringApplication.run(BandspaceApplication.class, args);
    }

    @Bean
    CommandLineRunner initDatabase(RoomRepository roomRepository, JdbcTemplate jdbcTemplate) {
        return args -> {
            try {
                System.out.println("Running schema migration for image_url...");
                jdbcTemplate.execute("ALTER TABLE rooms ADD COLUMN IF NOT EXISTS image_url TEXT");
            } catch (Exception e) {
                System.err.println("Migration failed: " + e.getMessage());
            }

            // Persistent Logic: Only add rooms if the database is currently empty
            if (roomRepository.count() == 0) {
                System.out.println("Seeding initial studio data to Supabase...");

                Room studioA = new Room();
                studioA.setName("Studio A - Main Room");
                studioA.setDescription("The largest rehearsal space equipped with premium gear. Ideal for full bands.");
                studioA.setEquipmentList("Pearl Drum Kit, Marshall Amps, 2x Vocals, PA System");
                studioA.setCapacity(8);
                studioA.setPricePerHour(150.0);
                studioA.setStatus("AVAILABLE");

                Room studioB = new Room();
                studioB.setName("Studio B - Acoustic");
                studioB.setDescription("A cozy room perfect for acoustic setups, vocal practice, and soloists.");
                studioB.setEquipmentList("Piano, Acoustic Guitars, 1x Vocal Mic, Monitors");
                studioB.setCapacity(3);
                studioB.setPricePerHour(80.0);
                studioB.setStatus("AVAILABLE");

                Room studioC = new Room();
                studioC.setName("Studio C - Production");
                studioC.setDescription("Geared towards producers and electronic musicians with high-end interfaces.");
                studioC.setEquipmentList("MIDI Keyboard, Audio Interface, Studio Monitors, Synth");
                studioC.setCapacity(2);
                studioC.setPricePerHour(100.0);
                studioC.setStatus("MAINTENANCE");

                Room roomD = new Room();
                roomD.setName("Band Room D");
                roomD.setDescription("Standard rehearsal space for rock and metal bands with heavy-duty equipment.");
                roomD.setEquipmentList("Tama Drum Kit, Orange Amps, Bass Amp, PA System");
                roomD.setCapacity(5);
                roomD.setPricePerHour(120.0);
                roomD.setStatus("AVAILABLE");

                roomRepository.save(studioA);
                roomRepository.save(studioB);
                roomRepository.save(studioC);
                roomRepository.save(roomD);

                System.out.println("Seeding complete. Studios are live!");
            } else {
                System.out.println("Database already has data. Skipping studio seeding to preserve persistence.");
            }
        };
    }
}