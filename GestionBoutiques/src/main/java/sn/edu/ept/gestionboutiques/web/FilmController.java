package sn.edu.ept.gestionboutiques.web;

import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import sn.edu.ept.gestionboutiques.entities.stock.Film;
import sn.edu.ept.gestionboutiques.repositories.BoutiqueRepository;
import sn.edu.ept.gestionboutiques.repositories.ExemplaireRepository;
import sn.edu.ept.gestionboutiques.repositories.FilmRepository;
import sn.edu.ept.gestionboutiques.web.Dtos.DisponibiliteDto;
import sn.edu.ept.gestionboutiques.web.Dtos.FilmDto;

import java.util.List;

@RestController
@RequestMapping("/api/films")
@Transactional(readOnly = true)
public class FilmController {

    private final FilmRepository films;
    private final BoutiqueRepository boutiques;
    private final ExemplaireRepository exemplaires;

    public FilmController(FilmRepository films, BoutiqueRepository boutiques, ExemplaireRepository exemplaires) {
        this.films = films;
        this.boutiques = boutiques;
        this.exemplaires = exemplaires;
    }

    /** GET /api/films?titre=xxx */
    @GetMapping
    public List<FilmDto> rechercher(@RequestParam(defaultValue = "") String titre) {
        return films.findByTitreContainingIgnoreCaseOrderByTitre(titre).stream().map(FilmController::toDto).toList();
    }

    /** GET /api/films/{id}/disponibilite?boutique=1 */
    @GetMapping("/{id}/disponibilite")
    public ResponseEntity<DisponibiliteDto> disponibilite(@PathVariable Long id, @RequestParam("boutique") Long boutiqueId) {
        var film = films.findById(id);
        var boutique = boutiques.findById(boutiqueId);
        if (film.isEmpty() || boutique.isEmpty()) return ResponseEntity.notFound().build();
        long n = exemplaires.countByFilmIdAndBoutiqueIdAndDisponibleTrue(id, boutiqueId);
        return ResponseEntity.ok(new DisponibiliteDto(id, film.get().getTitre(), boutiqueId, boutique.get().getNom(), n));
    }

    static FilmDto toDto(Film f) {
        return new FilmDto(f.getId(), f.getTitre(), f.getAnneeSortie(), f.getDureeMinutes(),
                f.getClassification() == null ? null : f.getClassification().name(),
                f.getLangue().getNom(),
                f.getCategories().stream().map(c -> c.getNom()).sorted().toList(),
                f.getActeurs().stream().map(a -> a.getPrenom() + " " + a.getNom()).sorted().toList(),
                f.getBonus().stream().map(Enum::name).sorted().toList());
    }
}
