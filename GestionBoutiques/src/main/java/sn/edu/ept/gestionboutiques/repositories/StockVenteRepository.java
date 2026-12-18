package sn.edu.ept.gestionboutiques.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.edu.ept.gestionboutiques.entities.stock.StockVente;

public interface StockVenteRepository extends JpaRepository<StockVente, Long> {
}
