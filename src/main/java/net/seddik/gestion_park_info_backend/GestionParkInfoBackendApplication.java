package net.seddik.gestion_park_info_backend;

import net.seddik.gestion_park_info_backend.entities.Division;
import net.seddik.gestion_park_info_backend.repositories.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.stream.Stream;

@SpringBootApplication
public class GestionParkInfoBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(GestionParkInfoBackendApplication.class, args);
    }

    //@Bean
    public CommandLineRunner commandLineRunner(AssignmentRepository assignmentRepository,
                                               DivisionRepository divisionRepository,
                                               InterventionRepository interventionRepository,
                                               MaterialRepository materialRepository,
                                               TicketRepository ticketRepository,
                                               FunctionalUserRepository userRepository){
        return args -> {
            Stream.of("DSIT", "DCT", "DAI", "DRH", "DU", "DEI", "DAR", "Cabinet", "SG").forEach(name -> {
                Division division = new Division();
                division.setName(name);
                divisionRepository.save(division);
            });
        };
    }
}
