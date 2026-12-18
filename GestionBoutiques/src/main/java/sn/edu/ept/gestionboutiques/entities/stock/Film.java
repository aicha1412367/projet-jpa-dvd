package sn.edu.ept.gestionboutiques.entities.stock;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sn.edu.ept.gestionboutiques.entities.common.BaseEntity;
import sn.edu.ept.gestionboutiques.entities.common.Schemas;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

/**
 * Fiche catalogue d'un film, commune a toutes les boutiques.
 * Les prix sont sortis du film (voir TarifFilm) pour permettre un tarif par boutique.
 * Plus de table film_text ni de trigger : la recherche se fait directement sur film (index sur le titre).
 */
@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "film", catalog = Schemas.STOCK,
       indexes = @Index(name = "idx_film_titre", columnList = "titre"))
public class Film extends BaseEntity {

    @Column(nullable = false, length = 200)
    private String titre;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "annee_sortie")
    private Integer anneeSortie;

    @Column(name = "duree_minutes")
    private Integer dureeMinutes;

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private Classification classification;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "langue_id", nullable = false, foreignKey = @ForeignKey(name = "fk_film_langue"))
    private Langue langue;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "langue_originale_id", foreignKey = @ForeignKey(name = "fk_film_langue_originale"))
    private Langue langueOriginale;

    @ManyToMany
    @JoinTable(name = "film_categorie", catalog = Schemas.STOCK,
               joinColumns = @JoinColumn(name = "film_id"),
               inverseJoinColumns = @JoinColumn(name = "categorie_id"),
               foreignKey = @ForeignKey(name = "fk_film_categorie_film"),
               inverseForeignKey = @ForeignKey(name = "fk_film_categorie_categorie"))
    private Set<Categorie> categories = new HashSet<>();

    @ManyToMany
    @JoinTable(name = "film_acteur", catalog = Schemas.STOCK,
               joinColumns = @JoinColumn(name = "film_id"),
               inverseJoinColumns = @JoinColumn(name = "acteur_id"),
               foreignKey = @ForeignKey(name = "fk_film_acteur_film"),
               inverseForeignKey = @ForeignKey(name = "fk_film_acteur_acteur"))
    private Set<Acteur> acteurs = new HashSet<>();

    @ElementCollection(targetClass = Bonus.class)
    @CollectionTable(name = "film_bonus", catalog = Schemas.STOCK,
                     joinColumns = @JoinColumn(name = "film_id"),
                     foreignKey = @ForeignKey(name = "fk_film_bonus_film"))
    @Enumerated(EnumType.STRING)
    @Column(name = "bonus", length = 20, nullable = false)
    private Set<Bonus> bonus = EnumSet.noneOf(Bonus.class);

    public Film(String titre, Langue langue) { this.titre = titre; this.langue = langue; }
}
