package sn.edu.ept.gestionboutiques.entities.boutique;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sn.edu.ept.gestionboutiques.entities.common.BaseEntity;
import sn.edu.ept.gestionboutiques.entities.common.Schemas;

import sn.edu.ept.gestionboutiques.entities.client.Adresse;

/**
 * Une boutique de la chaine. Le nombre de boutiques n'est plus limite (id BIGINT).
 */
@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "boutique", catalog = Schemas.BOUTIQUE,
       uniqueConstraints = @UniqueConstraint(name = "uk_boutique_code", columnNames = "code"))
public class Boutique extends BaseEntity {

    @Column(nullable = false, length = 20)
    private String code;

    @Column(nullable = false, length = 100)
    private String nom;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "adresse_id", nullable = false, foreignKey = @ForeignKey(name = "fk_boutique_adresse"))
    private Adresse adresse;

    @Column(length = 25)
    private String telephone;

    @Column(length = 120)
    private String email;

    /** Devise utilisee pour les prix de la boutique (XOF, EUR...). */
    @Column(nullable = false, length = 3)
    private String devise = "XOF";

    @Column(nullable = false)
    private boolean active = true;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gerant_id", unique = true, foreignKey = @ForeignKey(name = "fk_boutique_gerant"))
    private Employe gerant;

    public Boutique(String code, String nom, Adresse adresse) {
        this.code = code; this.nom = nom; this.adresse = adresse;
    }
}
