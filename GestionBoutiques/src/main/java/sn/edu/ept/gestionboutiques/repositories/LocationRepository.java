package sn.edu.ept.gestionboutiques.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.edu.ept.gestionboutiques.entities.boutique.Location;

public interface LocationRepository extends JpaRepository<Location, Long> {
}
