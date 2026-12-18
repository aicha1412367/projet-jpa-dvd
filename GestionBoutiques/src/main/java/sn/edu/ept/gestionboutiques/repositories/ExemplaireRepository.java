package sn.edu.ept.gestionboutiques.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.edu.ept.gestionboutiques.entities.stock.Exemplaire;
import java.util.List;
import java.util.Optional;

public interface ExemplaireRepository extends JpaRepository<Exemplaire, Long> {
    long countByFilmIdAndBoutiqueIdAndDisponibleTrue(Long filmId, Long boutiqueId);
}
