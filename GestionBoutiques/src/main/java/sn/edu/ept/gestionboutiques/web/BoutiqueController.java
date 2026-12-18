package sn.edu.ept.gestionboutiques.web;

import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import sn.edu.ept.gestionboutiques.entities.boutique.Boutique;
import sn.edu.ept.gestionboutiques.repositories.BoutiqueRepository;
import sn.edu.ept.gestionboutiques.web.Dtos.BoutiqueDto;

import java.util.List;

@RestController
@RequestMapping("/api/boutiques")
@Transactional(readOnly = true)
public class BoutiqueController {

    private final BoutiqueRepository boutiques;

    public BoutiqueController(BoutiqueRepository boutiques) {
        this.boutiques = boutiques;
    }

    @GetMapping
    public List<BoutiqueDto> lister() {
        return boutiques.findAll().stream().map(BoutiqueController::toDto).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<BoutiqueDto> detail(@PathVariable Long id) {
        return boutiques.findById(id).map(BoutiqueController::toDto)
                .map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    static BoutiqueDto toDto(Boutique b) {
        var ville = b.getAdresse().getVille();
        var gerant = b.getGerant() == null ? null : b.getGerant().getPrenom() + " " + b.getGerant().getNom();
        return new BoutiqueDto(b.getId(), b.getCode(), b.getNom(), ville.getNom(), ville.getPays().getNom(),
                b.getDevise(), gerant);
    }
}
