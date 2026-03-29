package net.seddik.gestion_park_info_backend.repositories;

import net.seddik.gestion_park_info_backend.entities.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface AssignmentRepository extends JpaRepository<Assignment,Long> {
    List<Assignment> findByMaterialId(Long id);
    Optional<Assignment> findTopByMaterialIdOrderByAssignmentDateDesc(Long id);
    Optional<Assignment> findTopByMaterialIdAndReturnDateNullOrderByAssignmentDateDesc(Long id);
    @Query("select function('DATE_FORMAT', a.assignmentDate, '%Y-%m') , COUNT(a) " +
            "from Assignment a " +
            "group by function('DATE_FORMAT', a.assignmentDate, '%Y-%m') " +
            "order by function('DATE_FORMAT', a.assignmentDate, '%Y-%m')")
    List<Object[]> countAssignmentByMonth();

    @Query("select function('DATE_FORMAT', a.returnDate, '%Y-%m') , COUNT(a) " +
            "from Assignment a where a.returnDate is not null " +
            "group by function('DATE_FORMAT', a.returnDate, '%Y-%m') " +
            "order by function('DATE_FORMAT', a.returnDate, '%Y-%m')")
    List<Object[]> countReturnByMonth();

    @Query("select function('DATE_FORMAT', a.assignmentDate, '%Y-%m-%d'), count(a) " +
            "from Assignment a " +
            "group by function('DATE_FORMAT', a.assignmentDate, '%Y-%m-%d') " +
            "order by function('DATE_FORMAT', a.assignmentDate, '%Y-%m-%d')")
    List<Object[]> countAssignmentByDay();

    @Query("select function('DATE_FORMAT', a.returnDate, '%Y-%m-%d'), count(a) " +
            "from Assignment a where a.returnDate is not null " +
            "group by function('DATE_FORMAT', a.returnDate, '%Y-%m-%d') " +
            "order by function('DATE_FORMAT', a.returnDate, '%Y-%m-%d')")
    List<Object[]> countReturnByDay();
}
