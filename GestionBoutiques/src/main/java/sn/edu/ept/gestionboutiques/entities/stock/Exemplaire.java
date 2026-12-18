package sn.edu.ept.gestionboutiques.entities.stock;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sn.edu.ept.gestionboutiques.entities.common.BaseEntity;
import sn.edu.ept.gestionboutiques.entities.common.Schemas;

import sn.edu.ept.gestionboutiques.entities.boutique.Boutique;

/**
 * Copie physique d'un DVD destinee a la location (ancienne table inventory).
 */
@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "exemplaire", catalog = Schemas.STOCK,
       uniqueConstraints = @UniqueConstraint(name = "uk_exemplaire_code_barre", columnNames = "code_barre"),
       indexes = @Index(name = "idx_exemplaire_boutique_film", columnList = "boutique_id, film_id"))
public class Exemplaire extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "film_id", nullable = false, foreignKey = @ForeignKey(name = "fk_exemplaire_film"))
    private Film film;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "boutique_id", nullable = false, foreignKey = @ForeignKey(name = "fk_exemplaire_boutique"))
    private Boutique boutique;

    @Column(name = "code_barre", nullable = false, length = 40)
    private String codeBarre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private EtatExemplaire etat = EtatExemplaire.NEUF;

    @Column(nullable = false)
    private boolean disponible = true;
}
