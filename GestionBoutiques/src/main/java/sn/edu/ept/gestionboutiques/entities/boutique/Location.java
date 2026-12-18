package sn.edu.ept.gestionboutiques.entities.boutique;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sn.edu.ept.gestionboutiques.entities.common.BaseEntity;
import sn.edu.ept.gestionboutiques.entities.common.Schemas;

import sn.edu.ept.gestionboutiques.entities.client.Client;
import sn.edu.ept.gestionboutiques.entities.stock.Exemplaire;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "location", catalog = Schemas.BOUTIQUE,
       indexes = {
           @Index(name = "idx_location_client", columnList = "client_id"),
           @Index(name = "idx_location_boutique_date", columnList = "boutique_id, date_location")
       })
public class Location extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "boutique_id", nullable = false, foreignKey = @ForeignKey(name = "fk_location_boutique"))
    private Boutique boutique;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "exemplaire_id", nullable = false, foreignKey = @ForeignKey(name = "fk_location_exemplaire"))
    private Exemplaire exemplaire;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false, foreignKey = @ForeignKey(name = "fk_location_client"))
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employe_id", nullable = false, foreignKey = @ForeignKey(name = "fk_location_employe"))
    private Employe employe;

    @Column(name = "date_location", nullable = false)
    private LocalDateTime dateLocation;

    @Column(name = "date_retour_prevue", nullable = false)
    private LocalDate dateRetourPrevue;

    @Column(name = "date_retour")
    private LocalDateTime dateRetour;

    /** Prix fige au moment de la location (le tarif peut changer ensuite). */
    @Column(name = "prix", nullable = false, precision = 10, scale = 2)
    private BigDecimal prix;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutLocation statut = StatutLocation.EN_COURS;
}
