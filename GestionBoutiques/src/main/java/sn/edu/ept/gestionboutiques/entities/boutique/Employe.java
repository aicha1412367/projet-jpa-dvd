package sn.edu.ept.gestionboutiques.entities.boutique;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sn.edu.ept.gestionboutiques.entities.common.BaseEntity;
import sn.edu.ept.gestionboutiques.entities.common.Schemas;

import sn.edu.ept.gestionboutiques.entities.client.Adresse;

@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "employe", catalog = Schemas.BOUTIQUE,
       uniqueConstraints = @UniqueConstraint(name = "uk_employe_username", columnNames = "username"),
       indexes = @Index(name = "idx_employe_boutique", columnList = "boutique_id"))
public class Employe extends BaseEntity {

    @Column(nullable = false, length = 60)
    private String prenom;

    @Column(nullable = false, length = 60)
    private String nom;

    @Column(length = 120)
    private String email;

    @Column(nullable = false, length = 50)
    private String username;

    /** Hash BCrypt (60 caracteres) et non plus SHA1. */
    @Column(name = "mot_de_passe_hash", nullable = false, length = 100)
    private String motDePasseHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role = Role.VENDEUR;

    /** Boutique d'affectation ; null pour un administrateur de la chaine. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "boutique_id", foreignKey = @ForeignKey(name = "fk_employe_boutique"))
    private Boutique boutique;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "adresse_id", foreignKey = @ForeignKey(name = "fk_employe_adresse"))
    private Adresse adresse;

    /** URL de la photo (fichier stocke hors base) au lieu d'un BLOB. */
    @Column(name = "photo_url", length = 255)
    private String photoUrl;

    @Column(nullable = false)
    private boolean actif = true;
}
