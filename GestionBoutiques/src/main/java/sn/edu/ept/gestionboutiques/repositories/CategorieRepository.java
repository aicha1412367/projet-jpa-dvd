package sn.edu.ept.gestionboutiques.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.edu.ept.gestionboutiques.entities.stock.Categorie;

public interface CategorieRepository extends JpaRepository<Categorie, Long> {
}
