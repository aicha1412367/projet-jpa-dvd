package sn.edu.ept.gestionboutiques.entities.stock;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sn.edu.ept.gestionboutiques.entities.common.BaseEntity;
import sn.edu.ept.gestionboutiques.entities.common.Schemas;

import sn.edu.ept.gestionboutiques.entities.boutique.Boutique;

import java.math.BigDecimal;

/**
 * Tarif d'un film dans une boutique donnee (location et vente).
 */
@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "tarif_film", catalog = Schemas.STOCK,
       uniqueConstraints = @UniqueConstraint(name = "uk_tarif_boutique_film", columnNames = {"boutique_id", "film_id"}))
public class TarifFilm extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "boutique_id", nullable = false, foreignKey = @ForeignKey(name = "fk_tarif_boutique"))
    private Boutique boutique;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "film_id", nullable = false, foreignKey = @ForeignKey(name = "fk_tarif_film"))
    private Film film;

    @Column(name = "prix_location", nullable = false, precision = 10, scale = 2)
    private BigDecimal prixLocation;

    @Column(name = "duree_location_jours", nullable = false)
    private int dureeLocationJours = 3;

    @Column(name = "prix_vente", precision = 10, scale = 2)
    private BigDecimal prixVente;

    @Column(name = "cout_remplacement", nullable = false, precision = 10, scale = 2)
    private BigDecimal coutRemplacement;
}
