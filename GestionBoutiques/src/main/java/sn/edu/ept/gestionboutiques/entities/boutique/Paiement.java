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

/**
 * Paiement d'une location OU d'une vente.
 */
@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "paiement", catalog = Schemas.BOUTIQUE,
       indexes = @Index(name = "idx_paiement_boutique_date", columnList = "boutique_id, date_paiement"))
public class Paiement extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "boutique_id", nullable = false, foreignKey = @ForeignKey(name = "fk_paiement_boutique"))
    private Boutique boutique;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", foreignKey = @ForeignKey(name = "fk_paiement_client"))
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employe_id", nullable = false, foreignKey = @ForeignKey(name = "fk_paiement_employe"))
    private Employe employe;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id", foreignKey = @ForeignKey(name = "fk_paiement_location"))
    private Location location;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vente_id", foreignKey = @ForeignKey(name = "fk_paiement_vente"))
    private Vente vente;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal montant;

    @Column(nullable = false, length = 3)
    private String devise = "XOF";

    @Enumerated(EnumType.STRING)
    @Column(name = "mode_paiement", nullable = false, length = 20)
    private ModePaiement modePaiement;

    @Column(name = "date_paiement", nullable = false)
    private LocalDateTime datePaiement;
}
