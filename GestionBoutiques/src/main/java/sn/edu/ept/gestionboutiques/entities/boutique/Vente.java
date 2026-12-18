package sn.edu.ept.gestionboutiques.entities.boutique;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sn.edu.ept.gestionboutiques.entities.common.BaseEntity;
import sn.edu.ept.gestionboutiques.entities.common.Schemas;

import sn.edu.ept.gestionboutiques.entities.client.Client;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Vente de DVD : absente de l'ancien modele qui ne gerait que la location.
 */
@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "vente", catalog = Schemas.BOUTIQUE,
       indexes = @Index(name = "idx_vente_boutique_date", columnList = "boutique_id, date_vente"))
public class Vente extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "boutique_id", nullable = false, foreignKey = @ForeignKey(name = "fk_vente_boutique"))
    private Boutique boutique;

    /** Client facultatif (vente au comptoir anonyme possible). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", foreignKey = @ForeignKey(name = "fk_vente_client"))
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employe_id", nullable = false, foreignKey = @ForeignKey(name = "fk_vente_employe"))
    private Employe employe;

    @Column(name = "date_vente", nullable = false)
    private LocalDateTime dateVente;

    @Column(name = "montant_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal montantTotal = BigDecimal.ZERO;

    @OneToMany(mappedBy = "vente", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LigneVente> lignes = new ArrayList<>();

    public void ajouterLigne(LigneVente ligne) {
        ligne.setVente(this);
        lignes.add(ligne);
        montantTotal = montantTotal.add(ligne.getPrixUnitaire().multiply(BigDecimal.valueOf(ligne.getQuantite())));
    }
}
