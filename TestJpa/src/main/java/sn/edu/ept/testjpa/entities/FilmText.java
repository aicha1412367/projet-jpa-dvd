package sn.edu.ept.testjpa.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
@Entity
@Table(name = "film_text", schema = "stock")
public class FilmText {
    /** Pas d auto-increment : film_id est recopie par le trigger ins_film. */
    @Id
    @Column(name = "film_id", nullable = false)
    private Integer filmId;

    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Lob
    @Column(name = "description", columnDefinition = "text")
    private String description;
}