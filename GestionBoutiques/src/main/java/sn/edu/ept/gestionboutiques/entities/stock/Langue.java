package sn.edu.ept.gestionboutiques.entities.stock;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sn.edu.ept.gestionboutiques.entities.common.BaseEntity;
import sn.edu.ept.gestionboutiques.entities.common.Schemas;

@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "langue", catalog = Schemas.STOCK,
       uniqueConstraints = @UniqueConstraint(name = "uk_langue_code", columnNames = "code"))
public class Langue extends BaseEntity {

    /** Code ISO 639-1 (fr, en, wo...). */
    @Column(nullable = false, length = 5)
    private String code;

    @Column(nullable = false, length = 40)
    private String nom;

    public Langue(String code, String nom) { this.code = code; this.nom = nom; }
}
