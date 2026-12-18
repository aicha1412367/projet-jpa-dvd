package sn.edu.ept.gestionboutiques.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.edu.ept.gestionboutiques.entities.client.Ville;

public interface VilleRepository extends JpaRepository<Ville, Long> {
}
