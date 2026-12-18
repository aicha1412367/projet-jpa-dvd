package sn.edu.ept.gestionboutiques.entities.client;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sn.edu.ept.gestionboutiques.entities.common.BaseEntity;
import sn.edu.ept.gestionboutiques.entities.common.Schemas;

import sn.edu.ept.gestionboutiques.entities.boutique.Boutique;

/**
 * Client commun a toutes les boutiques (il n'est plus rattache a une seule boutique).
 */
@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "client", catalog = Schemas.CLIENT,
       uniqueConstraints = @UniqueConstraint(name = "uk_client_email", columnNames = "email"),
       indexes = @Index(name = "idx_client_nom", columnList = "nom"))
public class Client extends BaseEntity {

    @Column(nullable = false, length = 60)
    private String prenom;

    @Column(nullable = false, length = 60)
    private String nom;

    @Column(length = 120)
    private String email;

    @Column(length = 25)
    private String telephone;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "adresse_id", foreignKey = @ForeignKey(name = "fk_client_adresse"))
    private Adresse adresse;

    /** Boutique ou le client s'est inscrit (information, pas une restriction). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "boutique_inscription_id", foreignKey = @ForeignKey(name = "fk_client_boutique"))
    private Boutique boutiqueInscription;

    @Column(nullable = false)
    private boolean actif = true;

    public Client(String prenom, String nom, String email) {
        this.prenom = prenom; this.nom = nom; this.email = email;
    }
}
