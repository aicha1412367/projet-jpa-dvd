package sn.edu.ept.gestionboutiques.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.edu.ept.gestionboutiques.entities.stock.Langue;

public interface LangueRepository extends JpaRepository<Langue, Long> {
}
