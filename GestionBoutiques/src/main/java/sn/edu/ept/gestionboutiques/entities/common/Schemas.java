package sn.edu.ept.gestionboutiques.entities.common;

/**
 * Noms des schemas. Sous MySQL, un "schema" est un catalogue (une base) :
 * on utilise donc l'attribut catalog de @Table pour que Hibernate prefixe les tables.
 */
public final class Schemas {
    public static final String CLIENT = "gb_client";
    public static final String BOUTIQUE = "gb_boutique";
    public static final String STOCK = "gb_stock";

    private Schemas() {}
}
