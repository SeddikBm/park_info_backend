package net.seddik.gestion_park_info_backend.specification;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import net.seddik.gestion_park_info_backend.dtos.FunctionalUserSearchDTO;
import net.seddik.gestion_park_info_backend.dtos.MaterialSearchDTO;
import net.seddik.gestion_park_info_backend.dtos.TicketSearchDTO;
import net.seddik.gestion_park_info_backend.entities.FunctionalUser;
import net.seddik.gestion_park_info_backend.entities.Material;
import net.seddik.gestion_park_info_backend.entities.Ticket;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class FiltersSpecificationImpl implements FiltersSpecification {

    @Override
    public Specification<Material> materialSpecification(MaterialSearchDTO materialSearchDTO) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (materialSearchDTO.getInventoryNumber() != null && !materialSearchDTO.getInventoryNumber().isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("inventoryNumber")), "%" + materialSearchDTO.getInventoryNumber().toLowerCase() + "%"));
            }

            if (materialSearchDTO.getDivisionName() != null && !materialSearchDTO.getDivisionName().isEmpty()) {
                predicates.add(cb.equal(root.get("division").get("name"), materialSearchDTO.getDivisionName()));
            }

            if (materialSearchDTO.getInStock()!= null) {
                predicates.add(cb.equal(root.get("inStock"), materialSearchDTO.getInStock()));

                if (!materialSearchDTO.getInStock() && materialSearchDTO.getDivisionName() != null && !materialSearchDTO.getDivisionName().isEmpty()) {
                    predicates.add(cb.equal(root.get("division").get("name"), materialSearchDTO.getDivisionName()));
                }
            }

            if (materialSearchDTO.getCategory() != null) {
                predicates.add(cb.equal(root.get("category"), materialSearchDTO.getCategory()));
            }

            if (materialSearchDTO.getHealthStatus() != null) {
                predicates.add(cb.equal(root.get("healthStatus"), materialSearchDTO.getHealthStatus()));
            }

            if (materialSearchDTO.getAcquisitionDateFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("aquisitionDate"), materialSearchDTO.getAcquisitionDateFrom()));
            }

            if (materialSearchDTO.getAcquisitionDateTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("aquisitionDate"), materialSearchDTO.getAcquisitionDateTo()));
            }

            if (materialSearchDTO.getWarrantyEndDateFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("warrantyEndDate"), materialSearchDTO.getWarrantyEndDateFrom()));
            }

            if (materialSearchDTO.getWarrantyEndDateTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("warrantyEndDate"), materialSearchDTO.getWarrantyEndDateTo()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    @Override
    public Specification<FunctionalUser> functionalUserSpecification(FunctionalUserSearchDTO functionalUserSearchDTO) {
            return (root, query, cb) -> {
                List<Predicate> predicates = new ArrayList<>();

                if (functionalUserSearchDTO.getFullName() != null && !functionalUserSearchDTO.getFullName().isEmpty()) {
                    String likeValue = "%" + functionalUserSearchDTO.getFullName().toLowerCase() + "%";
                    predicates.add(cb.like(
                            cb.concat(cb.concat(cb.lower(root.get("firstName")), " "), cb.lower(root.get("lastName"))),
                            likeValue
                    ));
                }

                if (functionalUserSearchDTO.getCin() != null && !functionalUserSearchDTO.getCin().isEmpty()) {
                    predicates.add(cb.like(cb.lower(root.get("cin")), "%" + functionalUserSearchDTO.getCin().toLowerCase() + "%"));
                }

                if (functionalUserSearchDTO.getPhone() != null && !functionalUserSearchDTO.getPhone().isEmpty()) {
                    predicates.add(cb.like(cb.lower(root.get("phone")), "%" + functionalUserSearchDTO.getPhone().toLowerCase() + "%"));
                }

                if (functionalUserSearchDTO.getEmail() != null && !functionalUserSearchDTO.getEmail().isEmpty()) {
                    predicates.add(cb.like(cb.lower(root.get("email")), "%" + functionalUserSearchDTO.getEmail().toLowerCase() + "%"));
                }

                if (functionalUserSearchDTO.getFunction() != null) {
                    predicates.add(cb.equal(root.get("function"), functionalUserSearchDTO.getFunction()));
                }

                if (functionalUserSearchDTO.getDivisionName() != null && !functionalUserSearchDTO.getDivisionName().isEmpty()) {
                    predicates.add(cb.like(cb.lower(root.get("division").get("name")), "%" + functionalUserSearchDTO.getDivisionName().toLowerCase() + "%"));
                }

                return cb.and(predicates.toArray(new Predicate[0]));
            };
    }

    @Override
    public Specification<Ticket> ticketSpecification(TicketSearchDTO ticketSearchDTO) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (ticketSearchDTO.getSubject() != null && !ticketSearchDTO.getSubject().isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("subject")), "%" + ticketSearchDTO.getSubject().toLowerCase() + "%"));
            }
            if (ticketSearchDTO.getDescription() != null && !ticketSearchDTO.getDescription().isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("description")), "%" + ticketSearchDTO.getDescription().toLowerCase() + "%"));
            }


            if (ticketSearchDTO.getDivisionName() != null && !ticketSearchDTO.getDivisionName().isEmpty()) {
                Join<Object, Object> functionalUserJoin = root.join("functionalUser");
                Join<Object, Object> divisionJoin = functionalUserJoin.join("division");
                predicates.add(
                        cb.like(
                                cb.lower(divisionJoin.get("name")),
                                "%" + ticketSearchDTO.getDivisionName().toLowerCase() + "%"
                        )
                );
            }

            if (ticketSearchDTO.getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), ticketSearchDTO.getStatus()));
            }

            if (ticketSearchDTO.getFunctionalUserFullName() != null && !ticketSearchDTO.getFunctionalUserFullName().isEmpty()) {
                String likeValue = "%" + ticketSearchDTO.getFunctionalUserFullName().toLowerCase() + "%";
                Join<Ticket, FunctionalUser> userJoin = root.join("functionalUser");
                predicates.add(cb.like(
                        cb.concat(cb.concat(cb.lower(userJoin.get("firstName")), " "), cb.lower(userJoin.get("lastName"))),
                        likeValue
                ));
            }

            if (ticketSearchDTO.getCreationDateFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("creationDate"), ticketSearchDTO.getCreationDateFrom()));
            }

            if (ticketSearchDTO.getCreationDateTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("creationDate"), ticketSearchDTO.getCreationDateTo()));
            }

            if (ticketSearchDTO.getClosingDateFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("closingDate"), ticketSearchDTO.getClosingDateFrom()));
            }

            if (ticketSearchDTO.getClosingDateTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("closingDate"), ticketSearchDTO.getClosingDateTo()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
