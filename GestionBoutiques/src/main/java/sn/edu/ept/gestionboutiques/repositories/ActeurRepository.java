package sn.edu.ept.gestionboutiques.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.edu.ept.gestionboutiques.entities.stock.Acteur;

public interface ActeurRepository extends JpaRepository<Acteur, Long> {
}
