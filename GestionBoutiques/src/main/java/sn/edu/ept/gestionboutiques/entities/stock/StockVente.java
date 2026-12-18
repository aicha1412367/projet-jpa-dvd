package sn.edu.ept.gestionboutiques.entities.stock;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sn.edu.ept.gestionboutiques.entities.common.BaseEntity;
import sn.edu.ept.gestionboutiques.entities.common.Schemas;

import sn.edu.ept.gestionboutiques.entities.boutique.Boutique;

/**
 * Quantite de DVD neufs disponibles a la vente pour un film dans une boutique.
 */
@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "stock_vente", catalog = Schemas.STOCK,
       uniqueConstraints = @UniqueConstraint(name = "uk_stock_boutique_film", columnNames = {"boutique_id", "film_id"}))
public class StockVente extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "boutique_id", nullable = false, foreignKey = @ForeignKey(name = "fk_stock_boutique"))
    private Boutique boutique;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "film_id", nullable = false, foreignKey = @ForeignKey(name = "fk_stock_film"))
    private Film film;

    @Column(nullable = false)
    private int quantite;

    @Column(name = "seuil_alerte", nullable = false)
    private int seuilAlerte = 2;
}
