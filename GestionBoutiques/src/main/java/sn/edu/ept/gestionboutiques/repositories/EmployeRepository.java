package sn.edu.ept.gestionboutiques.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.edu.ept.gestionboutiques.entities.boutique.Employe;

public interface EmployeRepository extends JpaRepository<Employe, Long> {
}
