package io.shodo.dragomino.application;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import io.shodo.dragomino.domaine.plateau.Position;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Point d'entrée de la webapp : sert la page (ressources {@code web/}) et une petite API sur le serveur HTTP du JDK,
 * sans framework. Une seule partie, jouée sur un même écran. Écoute en local uniquement.
 */
public final class ServeurWeb {

    private static final Logger LOGGER = LoggerFactory.getLogger(ServeurWeb.class);
    private static final int PORT_PAR_DEFAUT = 8080;
    private static final String JSON = "application/json; charset=utf-8";
    private static final Map<String, String> PAGES = Map.of(
            "/", "index.html",
            "/index.html", "index.html",
            "/app.css", "app.css",
            "/app.js", "app.js");

    private ServeurWeb() {}

    @FunctionalInterface
    private interface Action {
        void executer(Map<String, List<String>> parametres);
    }

    static void main(String[] args) throws IOException {
        var port = args.length > 0 ? entier(args[0], "port") : PORT_PAR_DEFAUT;
        var jeu = new JeuWeb();
        var serveur = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), port), 0);
        serveur.createContext("/api/etat", echange -> repondre(echange, 200, JSON, jeu.etat()));
        serveur.createContext("/api/poses", echange -> {
            try {
                var parametres = analyser(String.valueOf(echange.getRequestURI().getRawQuery()));
                repondre(echange, 200, JSON, jeu.posesPossibles(entier(parametres, "domino")));
            } catch (IllegalArgumentException | IllegalStateException e) {
                repondre(echange, 400, JSON, erreur(e.getMessage()));
            }
        });
        serveur.createContext("/api/partie", commande(jeu, p -> jeu.demarrer(p.getOrDefault("noms", List.of()))));
        serveur.createContext("/api/plus-jeune",
                commande(jeu, p -> jeu.designerLePlusJeune(entier(p, "numero"))));
        serveur.createContext("/api/jouer", commande(jeu, p -> jeu.jouer(
                entier(p, "domino"),
                new Position(entier(p, "ligne1"), entier(p, "colonne1")),
                new Position(entier(p, "ligne2"), entier(p, "colonne2")))));
        serveur.createContext("/api/reinitialiser", commande(jeu, p -> jeu.reinitialiser()));
        serveur.createContext("/", ServeurWeb::servirUnFichier);
        serveur.start();
        LOGGER.info("Dragomino est disponible sur http://localhost:{}", port);
    }

    /** Une commande de l'API : POST de paramètres de formulaire, réponse = le nouvel état, ou l'erreur en 400. */
    private static HttpHandler commande(JeuWeb jeu, Action action) {
        return echange -> {
            if (!"POST".equals(echange.getRequestMethod())) {
                repondre(echange, 405, JSON, erreur("Méthode non autorisée"));
                return;
            }
            try {
                action.executer(lireLesParametres(echange));
                repondre(echange, 200, JSON, jeu.etat());
            } catch (IllegalArgumentException | IllegalStateException e) {
                repondre(echange, 400, JSON, erreur(e.getMessage()));
            } catch (RuntimeException e) {
                LOGGER.error("Erreur inattendue", e);
                repondre(echange, 500, JSON, erreur("Erreur interne du serveur"));
            }
        };
    }

    private static void servirUnFichier(HttpExchange echange) throws IOException {
        var fichier = PAGES.get(echange.getRequestURI().getPath());
        if (fichier != null) {
            try (var flux = ServeurWeb.class.getResourceAsStream("/web/" + fichier)) {
                if (flux != null) {
                    repondre(echange, 200, typeDe(fichier), flux.readAllBytes());
                    return;
                }
            }
        }
        repondre(echange, 404, "text/plain; charset=utf-8", "Page introuvable");
    }

    private static String typeDe(String fichier) {
        if (fichier.endsWith(".css")) {
            return "text/css; charset=utf-8";
        }
        if (fichier.endsWith(".js")) {
            return "text/javascript; charset=utf-8";
        }
        return "text/html; charset=utf-8";
    }

    private static Map<String, List<String>> lireLesParametres(HttpExchange echange) throws IOException {
        return analyser(new String(echange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
    }

    /** Les paramètres d'un formulaire ou d'une requête : {@code cle=valeur&cle=valeur}, valeurs décodées. */
    private static Map<String, List<String>> analyser(String corps) {
        var parametres = new HashMap<String, List<String>>();
        if (corps.isBlank() || "null".equals(corps)) {
            return parametres;
        }
        for (var paire : corps.split("&")) {
            var morceaux = paire.split("=", 2);
            var cle = URLDecoder.decode(morceaux[0], StandardCharsets.UTF_8);
            var valeur = morceaux.length > 1 ? URLDecoder.decode(morceaux[1], StandardCharsets.UTF_8) : "";
            parametres.computeIfAbsent(cle, k -> new ArrayList<>()).add(valeur);
        }
        return parametres;
    }

    private static int entier(Map<String, List<String>> parametres, String cle) {
        var valeurs = parametres.getOrDefault(cle, List.of());
        if (valeurs.size() != 1) {
            throw new IllegalArgumentException("Paramètre manquant : " + cle);
        }
        return entier(valeurs.get(0), cle);
    }

    private static int entier(String valeur, String nom) {
        try {
            return Integer.parseInt(valeur.strip());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Valeur invalide pour %s : %s".formatted(nom, valeur));
        }
    }

    private static String erreur(String message) {
        return "{\"erreur\":" + JeuWeb.texte(String.valueOf(message)) + "}";
    }

    private static void repondre(HttpExchange echange, int statut, String type, String corps) throws IOException {
        repondre(echange, statut, type, corps.getBytes(StandardCharsets.UTF_8));
    }

    private static void repondre(HttpExchange echange, int statut, String type, byte[] corps) throws IOException {
        echange.getResponseHeaders().set("Content-Type", type);
        echange.getResponseHeaders().set("Cache-Control", "no-store");
        echange.sendResponseHeaders(statut, corps.length);
        try (var sortie = echange.getResponseBody()) {
            sortie.write(corps);
        }
    }
}
