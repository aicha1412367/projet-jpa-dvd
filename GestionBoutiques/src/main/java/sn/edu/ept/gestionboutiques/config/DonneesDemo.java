package sn.edu.ept.gestionboutiques.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import sn.edu.ept.gestionboutiques.entities.boutique.*;
import sn.edu.ept.gestionboutiques.entities.client.*;
import sn.edu.ept.gestionboutiques.entities.stock.*;
import sn.edu.ept.gestionboutiques.repositories.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumSet;

/**
 * Insere un petit jeu de donnees (2 boutiques, 1 film, exemplaires, location, vente, paiements)
 * au premier demarrage, pour verifier le mapping de bout en bout.
 */
@Component
@ConditionalOnProperty(name = "app.demo-data", havingValue = "true")
public class DonneesDemo implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DonneesDemo.class);

    private final PaysRepository paysRepo;
    private final VilleRepository villeRepo;
    private final AdresseRepository adresseRepo;
    private final ClientRepository clientRepo;
    private final BoutiqueRepository boutiqueRepo;
    private final EmployeRepository employeRepo;
    private final LangueRepository langueRepo;
    private final CategorieRepository categorieRepo;
    private final ActeurRepository acteurRepo;
    private final FilmRepository filmRepo;
    private final TarifFilmRepository tarifRepo;
    private final ExemplaireRepository exemplaireRepo;
    private final StockVenteRepository stockRepo;
    private final LocationRepository locationRepo;
    private final VenteRepository venteRepo;
    private final PaiementRepository paiementRepo;

    public DonneesDemo(PaysRepository paysRepo, VilleRepository villeRepo, AdresseRepository adresseRepo,
                       ClientRepository clientRepo, BoutiqueRepository boutiqueRepo, EmployeRepository employeRepo,
                       LangueRepository langueRepo, CategorieRepository categorieRepo, ActeurRepository acteurRepo,
                       FilmRepository filmRepo, TarifFilmRepository tarifRepo, ExemplaireRepository exemplaireRepo,
                       StockVenteRepository stockRepo, LocationRepository locationRepo, VenteRepository venteRepo,
                       PaiementRepository paiementRepo) {
        this.paysRepo = paysRepo;
        this.villeRepo = villeRepo;
        this.adresseRepo = adresseRepo;
        this.clientRepo = clientRepo;
        this.boutiqueRepo = boutiqueRepo;
        this.employeRepo = employeRepo;
        this.langueRepo = langueRepo;
        this.categorieRepo = categorieRepo;
        this.acteurRepo = acteurRepo;
        this.filmRepo = filmRepo;
        this.tarifRepo = tarifRepo;
        this.exemplaireRepo = exemplaireRepo;
        this.stockRepo = stockRepo;
        this.locationRepo = locationRepo;
        this.venteRepo = venteRepo;
        this.paiementRepo = paiementRepo;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (boutiqueRepo.count() > 0) {
            log.info("Donnees de demonstration deja presentes : {} boutique(s)", boutiqueRepo.count());
            return;
        }

        // ---- client : localisation ----
        Pays senegal = paysRepo.save(new Pays("Senegal", "SN"));
        Ville dakar = villeRepo.save(new Ville("Dakar", senegal));
        Ville thies = villeRepo.save(new Ville("Thies", senegal));
        Adresse adrDakar = adresseRepo.save(new Adresse("12 avenue Cheikh Anta Diop", "Fann", dakar));
        Adresse adrThies = adresseRepo.save(new Adresse("Route de Khombole", "EPT", thies));

        // ---- boutique : 2 boutiques et leurs gerants ----
        Boutique bDakar = boutiqueRepo.save(new Boutique("DKR-01", "DVD Shop Dakar", adrDakar));
        Boutique bThies = boutiqueRepo.save(new Boutique("THS-01", "DVD Shop Thies", adrThies));
        Employe gDakar = employe("Awa", "Diop", "adiop", Role.GERANT, bDakar);
        Employe gThies = employe("Moussa", "Fall", "mfall", Role.GERANT, bThies);
        Employe vendeur = employe("Fatou", "Ndiaye", "fndiaye", Role.VENDEUR, bThies);
        bDakar.setGerant(gDakar);
        bThies.setGerant(gThies);

        // ---- stock : catalogue commun ----
        Langue fr = langueRepo.save(new Langue("fr", "Francais"));
        Langue wo = langueRepo.save(new Langue("wo", "Wolof"));
        Categorie drame = categorieRepo.save(new Categorie("Drame"));
        Categorie comedie = categorieRepo.save(new Categorie("Comedie"));
        Acteur a1 = acteurRepo.save(new Acteur("Omar", "Sy"));
        Acteur a2 = acteurRepo.save(new Acteur("Mati", "Diop"));

        Film film = new Film("Atlantique", fr);
        film.setLangueOriginale(wo);
        film.setAnneeSortie(2019);
        film.setDureeMinutes(105);
        film.setClassification(Classification.PG_13);
        film.setDescription("Dans une banlieue populaire de Dakar, des ouvriers partent par l'ocean...");
        film.getCategories().add(drame);
        film.getActeurs().addAll(java.util.List.of(a1, a2));
        film.setBonus(EnumSet.of(Bonus.BANDE_ANNONCE, Bonus.MAKING_OF));
        film = filmRepo.save(film);

        Film film2 = new Film("Le Mandat", wo);
        film2.setAnneeSortie(1968);
        film2.setClassification(Classification.G);
        film2.getCategories().add(comedie);
        film2 = filmRepo.save(film2);

        // tarifs differents selon la boutique
        tarif(bDakar, film, "1500", "7500");
        tarif(bThies, film, "1000", "6000");
        tarif(bThies, film2, "800", null);

        // exemplaires de location et stock de vente
        Exemplaire ex1 = exemplaire(film, bThies, "THS-ATL-001");
        exemplaire(film, bThies, "THS-ATL-002");
        exemplaire(film, bDakar, "DKR-ATL-001");
        StockVente sv = new StockVente();
        sv.setBoutique(bDakar);
        sv.setFilm(film);
        sv.setQuantite(10);
        stockRepo.save(sv);

        // ---- client commun aux boutiques ----
        Client client = new Client("Aminata", "Sow", "aminata.sow@example.com");
        client.setTelephone("+221770000000");
        client.setBoutiqueInscription(bThies);
        client = clientRepo.save(client);

        // ---- location a Thies ----
        Location loc = new Location();
        loc.setBoutique(bThies);
        loc.setExemplaire(ex1);
        loc.setClient(client);
        loc.setEmploye(vendeur);
        loc.setDateLocation(LocalDateTime.now());
        loc.setDateRetourPrevue(LocalDate.now().plusDays(3));
        loc.setPrix(new BigDecimal("1000"));
        loc = locationRepo.save(loc);
        ex1.setDisponible(false);
        paiement(bThies, client, vendeur, loc, null, "1000", ModePaiement.MOBILE_MONEY);

        // ---- le meme client achete un DVD a Dakar ----
        Vente vente = new Vente();
        vente.setBoutique(bDakar);
        vente.setClient(client);
        vente.setEmploye(gDakar);
        vente.setDateVente(LocalDateTime.now());
        vente.ajouterLigne(new LigneVente(film, 1, new BigDecimal("7500")));
        vente = venteRepo.save(vente);
        sv.setQuantite(sv.getQuantite() - 1);
        paiement(bDakar, client, gDakar, null, vente, "7500", ModePaiement.CARTE);

        log.info("Donnees de demonstration inserees : 2 boutiques, 2 films, 3 exemplaires, 1 location, 1 vente");
    }

    private Employe employe(String prenom, String nom, String username, Role role, Boutique b) {
        Employe e = new Employe();
        e.setPrenom(prenom);
        e.setNom(nom);
        e.setUsername(username);
        // valeur d'exemple : en production on stockerait un hash BCrypt (Spring Security)
        e.setMotDePasseHash("{noop}changeme");
        e.setRole(role);
        e.setBoutique(b);
        return employeRepo.save(e);
    }

    private void tarif(Boutique b, Film f, String prixLocation, String prixVente) {
        TarifFilm t = new TarifFilm();
        t.setBoutique(b);
        t.setFilm(f);
        t.setPrixLocation(new BigDecimal(prixLocation));
        t.setPrixVente(prixVente == null ? null : new BigDecimal(prixVente));
        t.setCoutRemplacement(new BigDecimal("10000"));
        tarifRepo.save(t);
    }

    private Exemplaire exemplaire(Film f, Boutique b, String codeBarre) {
        Exemplaire e = new Exemplaire();
        e.setFilm(f);
        e.setBoutique(b);
        e.setCodeBarre(codeBarre);
        return exemplaireRepo.save(e);
    }

    private void paiement(Boutique b, Client c, Employe e, Location l, Vente v, String montant, ModePaiement mode) {
        Paiement p = new Paiement();
        p.setBoutique(b);
        p.setClient(c);
        p.setEmploye(e);
        p.setLocation(l);
        p.setVente(v);
        p.setMontant(new BigDecimal(montant));
        p.setModePaiement(mode);
        p.setDatePaiement(LocalDateTime.now());
        paiementRepo.save(p);
    }
}
