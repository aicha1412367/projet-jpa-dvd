package sn.edu.ept.gestionboutiques.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.edu.ept.gestionboutiques.entities.client.Adresse;

public interface AdresseRepository extends JpaRepository<Adresse, Long> {
}
