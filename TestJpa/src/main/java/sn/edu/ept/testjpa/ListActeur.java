package sn.edu.ept.testjpa;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import sn.edu.ept.testjpa.entities.Actor;

import java.util.List;

/**
 * I-5) Affiche la liste des acteurs de la table stock.actor.
 */
public class ListActeur {

    public static void main(String[] args) {
        EntityManagerFactory emf = JpaUtil.createEmf();
        EntityManager em = emf.createEntityManager();
        try {
            List<Actor> acteurs = em
                    .createQuery("SELECT a FROM Actor a ORDER BY a.actorId", Actor.class)
                    .getResultList();

            System.out.println("=== Liste des acteurs (" + acteurs.size() + ") ===");
            System.out.printf("%-5s | %-15s | %-15s%n", "ID", "PRENOM", "NOM");
            System.out.println("------+-----------------+----------------");
            for (Actor a : acteurs) {
                System.out.printf("%-5d | %-15s | %-15s%n",
                        a.getActorId(), a.getFirstName(), a.getLastName());
            }
        } finally {
            em.close();
            emf.close();
        }
    }
}
