package sn.edu.ept.gestionboutiques.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.edu.ept.gestionboutiques.entities.stock.TarifFilm;

public interface TarifFilmRepository extends JpaRepository<TarifFilm, Long> {
}
