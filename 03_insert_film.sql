-- I-2) Insertion d'un nouveau film dans stock.film
-- Exécution : mysql -u root -p < 03_insert_film.sql

USE stock;

INSERT INTO stock.film (title, description, release_year, language_id, original_language_id,
                        rental_duration, rental_rate, length, replacement_cost, rating, special_features)
VALUES ('THIES POLYTECHNIQUE',
        'A Epic Story of a Student and an Engineer who must Restore a Database in Senegal',
        2026, 1, NULL, 5, 2.99, 118, 19.99, 'PG-13', 'Trailers,Behind the Scenes');

SET @new_film = LAST_INSERT_ID();

-- Rattachement à une catégorie (Drama) et à deux acteurs, pour que la vue film_list soit complète
INSERT INTO stock.film_category (film_id, category_id)
SELECT @new_film, category_id FROM stock.category WHERE name = 'Drama';

INSERT INTO stock.film_actor (actor_id, film_id) VALUES (1, @new_film), (2, @new_film);

-- Vérifications (I-3)
SELECT * FROM stock.film      WHERE film_id = @new_film;
SELECT * FROM stock.film_text WHERE film_id = @new_film;
SELECT * FROM stock.film_list WHERE FID     = @new_film;
