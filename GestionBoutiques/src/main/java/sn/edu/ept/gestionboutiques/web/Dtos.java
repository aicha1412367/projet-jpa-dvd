package sn.edu.ept.gestionboutiques.web;

import java.util.List;

/** Objets renvoyes en JSON (on n'expose pas directement les entites JPA). */
public final class Dtos {
    private Dtos() {}

    public record BoutiqueDto(Long id, String code, String nom, String ville, String pays,
                              String devise, String gerant) {}

    public record FilmDto(Long id, String titre, Integer anneeSortie, Integer dureeMinutes,
                          String classification, String langue,
                          List<String> categories, List<String> acteurs, List<String> bonus) {}

    public record DisponibiliteDto(Long filmId, String titre, Long boutiqueId, String boutique,
                                   long exemplairesDisponibles) {}
}
