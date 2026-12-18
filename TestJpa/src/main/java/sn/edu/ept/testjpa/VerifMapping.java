package sn.edu.ept.testjpa;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import sn.edu.ept.testjpa.entities.*;

import java.util.List;

/**
 * Verifie que toutes les entites generees sont correctement mappees
 * (nombre de lignes par table + lecture du film ajoute en I-2 et de ses relations).
 */
public class VerifMapping {

    public static void main(String[] args) {
        EntityManagerFactory emf = JpaUtil.createEmf();
        EntityManager em = emf.createEntityManager();
        try {
            List<Class<?>> entites = List.of(
                    Country.class, City.class, Address.class, Customer.class,
                    Store.class, Staff.class, Rental.class, Payment.class,
                    Language.class, Category.class, Actor.class, Film.class, FilmText.class,
                    FilmActor.class, FilmCategory.class, Inventory.class);

            System.out.println("=== Nombre de lignes par entite ===");
            for (Class<?> c : entites) {
                Long n = em.createQuery("SELECT COUNT(e) FROM " + c.getSimpleName() + " e", Long.class)
                        .getSingleResult();
                System.out.printf("%-14s : %6d%n", c.getSimpleName(), n);
            }

            Film film = em.createQuery("SELECT f FROM Film f ORDER BY f.filmId DESC", Film.class)
                    .setMaxResults(1).getSingleResult();
            System.out.println("\n=== Dernier film (I-2) ===");
            System.out.println(film.getFilmId() + " - " + film.getTitle() + " (" + film.getReleaseYear()
                    + ", " + film.getRating() + ", langue : " + film.getLanguage().getName().trim() + ")");

            em.createQuery("SELECT fa.actor FROM FilmActor fa WHERE fa.film = :f", Actor.class)
                    .setParameter("f", film).getResultList()
                    .forEach(a -> System.out.println("  acteur    : " + a.getFirstName() + " " + a.getLastName()));
            em.createQuery("SELECT fc.category FROM FilmCategory fc WHERE fc.film = :f", Category.class)
                    .setParameter("f", film).getResultList()
                    .forEach(c -> System.out.println("  categorie : " + c.getName()));

            FilmText ft = em.find(FilmText.class, film.getFilmId());
            System.out.println("  film_text : " + (ft != null ? ft.getTitle() : "ABSENT"));

            Customer cu = em.find(Customer.class, 1);
            System.out.println("\n=== Jointure inter-schemas (client -> boutique -> client) ===");
            System.out.println(cu.getFirstName() + " " + cu.getLastName() + " | boutique "
                    + cu.getStore().getStoreId() + " geree par " + cu.getStore().getManagerStaff().getFirstName()
                    + " | ville : " + cu.getAddress().getCity().getCity()
                    + ", " + cu.getAddress().getCity().getCountry());
        } finally {
            em.close();
            emf.close();
        }
    }
}
