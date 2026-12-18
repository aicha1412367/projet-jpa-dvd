package sn.edu.ept.gestionboutiques.entities.client;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sn.edu.ept.gestionboutiques.entities.common.BaseEntity;
import sn.edu.ept.gestionboutiques.entities.common.Schemas;

import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "adresse", catalog = Schemas.CLIENT)
public class Adresse extends BaseEntity {

    @Column(nullable = false, length = 150)
    private String ligne1;

    @Column(length = 150)
    private String ligne2;

    @Column(length = 80)
    private String quartier;

    @Column(name = "code_postal", length = 15)
    private String codePostal;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ville_id", nullable = false, foreignKey = @ForeignKey(name = "fk_adresse_ville"))
    private Ville ville;

    /** Coordonnees GPS facultatives (remplacent la colonne GEOMETRY NOT NULL). */
    @Column(precision = 9, scale = 6)
    private BigDecimal latitude;

    @Column(precision = 9, scale = 6)
    private BigDecimal longitude;

    public Adresse(String ligne1, String quartier, Ville ville) {
        this.ligne1 = ligne1; this.quartier = quartier; this.ville = ville;
    }
}
