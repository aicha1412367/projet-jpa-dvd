package sn.edu.ept.gestionboutiques.entities.stock;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sn.edu.ept.gestionboutiques.entities.common.BaseEntity;
import sn.edu.ept.gestionboutiques.entities.common.Schemas;

@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "categorie", catalog = Schemas.STOCK,
       uniqueConstraints = @UniqueConstraint(name = "uk_categorie_nom", columnNames = "nom"))
public class Categorie extends BaseEntity {

    @Column(nullable = false, length = 50)
    private String nom;

    public Categorie(String nom) { this.nom = nom; }
}
