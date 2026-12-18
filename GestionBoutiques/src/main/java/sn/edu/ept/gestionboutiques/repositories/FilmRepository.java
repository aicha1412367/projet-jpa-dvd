package sn.edu.ept.gestionboutiques.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.edu.ept.gestionboutiques.entities.stock.Film;
import java.util.List;
import java.util.Optional;

public interface FilmRepository extends JpaRepository<Film, Long> {
    List<Film> findByTitreContainingIgnoreCaseOrderByTitre(String titre);
}
