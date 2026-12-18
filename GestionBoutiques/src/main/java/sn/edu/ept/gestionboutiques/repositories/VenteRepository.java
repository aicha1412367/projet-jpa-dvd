package sn.edu.ept.gestionboutiques.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.edu.ept.gestionboutiques.entities.boutique.Vente;

public interface VenteRepository extends JpaRepository<Vente, Long> {
}
