package sn.edu.ept.gestionboutiques.entities.client;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sn.edu.ept.gestionboutiques.entities.common.BaseEntity;
import sn.edu.ept.gestionboutiques.entities.common.Schemas;

@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "ville", catalog = Schemas.CLIENT,
       uniqueConstraints = @UniqueConstraint(name = "uk_ville_pays", columnNames = {"nom", "pays_id"}))
public class Ville extends BaseEntity {

    @Column(nullable = false, length = 80)
    private String nom;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pays_id", nullable = false, foreignKey = @ForeignKey(name = "fk_ville_pays"))
    private Pays pays;

    public Ville(String nom, Pays pays) { this.nom = nom; this.pays = pays; }
}
