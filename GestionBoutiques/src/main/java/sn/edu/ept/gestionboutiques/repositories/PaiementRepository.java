package sn.edu.ept.gestionboutiques.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.edu.ept.gestionboutiques.entities.boutique.Paiement;

public interface PaiementRepository extends JpaRepository<Paiement, Long> {
}
