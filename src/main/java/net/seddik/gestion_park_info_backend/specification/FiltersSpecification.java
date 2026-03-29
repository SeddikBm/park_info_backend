package net.seddik.gestion_park_info_backend.specification;

import net.seddik.gestion_park_info_backend.dtos.FunctionalUserSearchDTO;
import net.seddik.gestion_park_info_backend.dtos.MaterialSearchDTO;
import net.seddik.gestion_park_info_backend.dtos.TicketSearchDTO;
import net.seddik.gestion_park_info_backend.entities.FunctionalUser;
import net.seddik.gestion_park_info_backend.entities.Material;
import net.seddik.gestion_park_info_backend.entities.Ticket;
import org.springframework.data.jpa.domain.Specification;

public interface FiltersSpecification {
    Specification<Material> materialSpecification(MaterialSearchDTO materialSearchDTO);
    Specification<FunctionalUser> functionalUserSpecification(FunctionalUserSearchDTO functionalUserSearchDTO);
    Specification<Ticket> ticketSpecification(TicketSearchDTO ticketSearchDTO);
}
