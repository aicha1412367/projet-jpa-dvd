package sn.edu.ept.gestionboutiques.entities.client;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sn.edu.ept.gestionboutiques.entities.common.BaseEntity;
import sn.edu.ept.gestionboutiques.entities.common.Schemas;

@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "pays", catalog = Schemas.CLIENT,
       uniqueConstraints = @UniqueConstraint(name = "uk_pays_code", columnNames = "code_iso"))
public class Pays extends BaseEntity {

    @Column(nullable = false, length = 80)
    private String nom;

    /** Code ISO 3166-1 alpha-2 (SN, FR, ...) */
    @Column(name = "code_iso", nullable = false, length = 2)
    private String codeIso;

    public Pays(String nom, String codeIso) { this.nom = nom; this.codeIso = codeIso; }
}
