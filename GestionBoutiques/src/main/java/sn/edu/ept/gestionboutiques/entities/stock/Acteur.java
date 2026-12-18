package sn.edu.ept.gestionboutiques.entities.stock;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sn.edu.ept.gestionboutiques.entities.common.BaseEntity;
import sn.edu.ept.gestionboutiques.entities.common.Schemas;

@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "acteur", catalog = Schemas.STOCK,
       indexes = @Index(name = "idx_acteur_nom", columnList = "nom"))
public class Acteur extends BaseEntity {

    @Column(nullable = false, length = 60)
    private String prenom;

    @Column(nullable = false, length = 60)
    private String nom;

    public Acteur(String prenom, String nom) { this.prenom = prenom; this.nom = nom; }
}
