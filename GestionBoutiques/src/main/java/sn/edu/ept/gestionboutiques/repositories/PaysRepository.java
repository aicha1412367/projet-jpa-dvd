package sn.edu.ept.gestionboutiques.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.edu.ept.gestionboutiques.entities.client.Pays;

public interface PaysRepository extends JpaRepository<Pays, Long> {
}
