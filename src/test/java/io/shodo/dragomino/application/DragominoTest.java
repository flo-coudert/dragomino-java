package io.shodo.dragomino.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import io.shodo.dragomino.domaine.partie.Joueur;
import io.shodo.dragomino.domaine.personne.Personne;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

import io.shodo.dragomino.domaine.plateau.Position;
import org.junit.jupiter.api.Test;

class DragominoTest {

    private final ByteArrayOutputStream sortie = new ByteArrayOutputStream();
    private final PrintStream invites = new PrintStream(sortie, true, StandardCharsets.UTF_8);

    private List<String> saisir(String entree) throws IOException {
        return Dragomino.saisirNoms(new BufferedReader(new StringReader(entree)), invites);
    }

    @Test
    void initialiser_cree_un_joueur_par_nom_dans_l_ordre_saisi() {
        var partie = Dragomino.initialiser("Alice", "Bob", "Chloé");

        assertThat(partie.joueurs())
                .extracting(Joueur::personne)
                .containsExactly(new Personne("Alice"), new Personne("Bob"), new Personne("Chloé"));
    }

    @Test
    void initialiser_refuse_moins_de_2_noms() {
        assertThatIllegalArgumentException().isThrownBy(() -> Dragomino.initialiser("Alice"));
    }

    @Test
    void initialiser_refuse_plus_de_4_noms() {
        assertThatIllegalArgumentException().isThrownBy(() -> Dragomino.initialiser("A", "B", "C", "D", "E"));
    }

    @Test
    void initialiser_refuse_un_nom_vide() {
        assertThatIllegalArgumentException().isThrownBy(() -> Dragomino.initialiser("Alice", " "));
    }

    @Test
    void initialiser_refuse_un_nom_en_double() {
        assertThatIllegalArgumentException().isThrownBy(() -> Dragomino.initialiser("Alice", "Alice"));
    }

    @Test
    void la_saisie_s_arrete_sur_une_ligne_vide_a_partir_de_2_noms() throws IOException {
        assertThat(saisir("Alice\nBob\n\nChloé\n")).containsExactly("Alice", "Bob");
    }

    @Test
    void la_saisie_s_arrete_seule_a_4_noms() throws IOException {
        assertThat(saisir("A\nB\nC\nD\nE\n")).containsExactly("A", "B", "C", "D");
    }

    @Test
    void la_saisie_refuse_une_ligne_vide_avant_2_noms() throws IOException {
        assertThat(saisir("Alice\n\n  \nBob\n\n")).containsExactly("Alice", "Bob");
    }

    @Test
    void la_saisie_retire_les_espaces_autour_des_noms() throws IOException {
        assertThat(saisir("  Alice \nBob\n\n")).containsExactly("Alice", "Bob");
    }

    @Test
    void la_fin_de_flux_termine_la_saisie() throws IOException {
        assertThat(saisir("Alice\n")).containsExactly("Alice");
    }

    @Test
    void les_invites_numerotent_les_joueurs_et_precisent_quand_terminer() throws IOException {
        saisir("Alice\nBob\n\n");

        assertThat(sortie.toString(StandardCharsets.UTF_8))
                .contains("Nom du joueur 1 :")
                .contains("Nom du joueur 2 :")
                .contains("Nom du joueur 3 (vide pour terminer) :");
    }

    @Test
    void le_resume_liste_chaque_joueur_avec_son_domino_de_depart() {
        var partie = Dragomino.initialiser("Alice", "Bob");
        partie.designerLePlusJeune(new Personne("Alice"));
        var resume = Dragomino.resume(partie);

        assertThat(resume)
                .contains("2 joueurs")
                .contains("Alice : DESERT/NEIGE")
                .contains("Bob : DESERT/NEIGE");
    }

    @Test
    void le_resume_affiche_la_riviere() {
        var partie = Dragomino.initialiser("Alice", "Bob");
        partie.designerLePlusJeune(new Personne("Alice"));
        var attendu = partie.riviere().getDominos().stream()
                .map(domino -> domino.premier() + "/" + domino.second())
                .collect(java.util.stream.Collectors.joining(", "));

        assertThat(Dragomino.resume(partie)).contains("Rivière : " + attendu);
    }

    @Test
    void demander_le_plus_jeune_designe_le_joueur_saisi() throws IOException {
        var partie = Dragomino.initialiser("Alice", "Bob", "Chloé");

        Dragomino.demanderLePlusJeune(new BufferedReader(new StringReader("2\n")), invites, partie);

        assertThat(partie.joueurCourant().personne()).isEqualTo(new Personne("Bob"));
        assertThat(sortie.toString(StandardCharsets.UTF_8))
                .contains("Qui est le plus jeune joueur ?")
                .contains("1. Alice")
                .contains("2. Bob")
                .contains("3. Chloé");
    }

    @Test
    void demander_le_plus_jeune_redemande_si_le_choix_est_invalide() throws IOException {
        var partie = Dragomino.initialiser("Alice", "Bob");

        Dragomino.demanderLePlusJeune(new BufferedReader(new StringReader("Zoé\n0\n3\n1\n")), invites, partie);

        assertThat(partie.joueurCourant().personne()).isEqualTo(new Personne("Alice"));
        assertThat(sortie.toString(StandardCharsets.UTF_8)).contains("Choix invalide : Zoé").contains("Choix invalide : 0").contains("Choix invalide : 3");
    }

    @Test
    void demander_le_plus_jeune_sans_reponse_est_refuse() {
        var partie = Dragomino.initialiser("Alice", "Bob");

        assertThatIllegalArgumentException().isThrownBy(
                () -> Dragomino.demanderLePlusJeune(new BufferedReader(new StringReader("")), invites, partie));
    }

    @Test
    void le_resume_indique_qui_commence_et_l_ordre_des_tours() throws IOException {
        var partie = Dragomino.initialiser("Alice", "Bob", "Chloé");
        partie.designerLePlusJeune(new Personne("Bob"));

        assertThat(Dragomino.resume(partie))
                .contains("Premier joueur : Bob")
                .contains("Ordre des tours : Bob, Chloé, Alice");
    }

    @Test
    void jouer_un_tour_pose_le_domino_choisi_dans_la_riviere_sur_le_plateau_du_joueur_courant() throws IOException {
        var partie = Dragomino.initialiser("Alice", "Bob");
        partie.designerLePlusJeune(new Personne("Bob"));
        var choisi = partie.riviere().getDominos().get(1);

        Dragomino.jouerUnTour(new BufferedReader(new StringReader("2\n1 0\n1 1\n")), invites, partie);

        assertThat(partie.joueurCourant().plateau().dominos()).containsExactly(
                io.shodo.dragomino.domaine.common.Domino.DE_DEPART, choisi);
        assertThat(partie.riviere().getDominos()).hasSize(3).doesNotContain(choisi);
        assertThat(sortie.toString(StandardCharsets.UTF_8))
                .contains("Tour de Bob")
                .contains("2. " + choisi.premier() + "/" + choisi.second());
    }

    @Test
    void jouer_un_tour_redemande_le_choix_et_la_pose_en_cas_d_erreur() throws IOException {
        var partie = Dragomino.initialiser("Alice", "Bob");
        partie.designerLePlusJeune(new Personne("Alice"));
        var choisi = partie.riviere().getDominos().get(0);

        Dragomino.jouerUnTour(
                new BufferedReader(new StringReader("9\n1\nabc\n0 0\n0 1\n1 0\n1 1\n")), invites, partie);

        assertThat(partie.joueurCourant().plateau().dominos()).contains(choisi);
        assertThat(sortie.toString(StandardCharsets.UTF_8))
                .contains("Choix invalide : 9")
                .contains("Position invalide : abc")
                .contains("Pose refusée");
    }

    @Test
    void jouer_un_tour_sans_reponse_est_refuse() {
        var partie = Dragomino.initialiser("Alice", "Bob");
        partie.designerLePlusJeune(new Personne("Alice"));

        assertThatIllegalArgumentException().isThrownBy(
                () -> Dragomino.jouerUnTour(new BufferedReader(new StringReader("")), invites, partie));
    }

    @Test
    void dessiner_le_plateau_montre_une_grille_de_terrains_avec_ses_numeros_de_colonnes_et_de_lignes() {
        var plateau = new io.shodo.dragomino.domaine.plateau.Plateau();
        plateau.poser(new io.shodo.dragomino.domaine.common.Domino(
                        io.shodo.dragomino.domaine.common.Terrain.PRAIRIE,
                        io.shodo.dragomino.domaine.common.Terrain.VOLCAN),
                new Position(1, 1), new Position(1, 2));

        assertThat(Dragomino.dessiner(plateau)).isEqualTo(String.join("\n",
                "   0   1   2",
                "0 DES NEI ···",
                "1 ··· PRA VOL"));
    }

    @Test
    void jouer_un_tour_affiche_le_plateau_au_debut_et_a_la_fin_du_tour() throws IOException {
        var partie = Dragomino.initialiser("Alice", "Bob");
        partie.designerLePlusJeune(new Personne("Alice"));

        Dragomino.jouerUnTour(new BufferedReader(new StringReader("1\n1 0\n1 1\n")), invites, partie);

        var texte = sortie.toString(StandardCharsets.UTF_8);
        var debut = texte.indexOf("Plateau de Alice (début du tour)");
        var fin = texte.indexOf("Plateau de Alice (fin du tour)");
        assertThat(debut).isNotNegative();
        assertThat(fin).isGreaterThan(debut);
        assertThat(texte.substring(debut, fin)).contains("\n   0   1\n0 DES NEI\n");
        assertThat(texte.substring(debut, fin).lines().filter(l -> l.matches("\\d [A-Z·]{3} [A-Z·]{3}")).count())
                .isEqualTo(1);
        assertThat(texte.substring(fin).lines().filter(l -> l.matches("[01] [A-Z·]{3} [A-Z·]{3}")).count())
                .isEqualTo(2);
        assertThat(texte.substring(fin)).contains("\n   0   1\n");
    }

    @Test
    void jouer_la_manche_donne_un_tour_a_chaque_joueur_dans_l_ordre_puis_jette_le_reste_de_la_riviere()
            throws IOException {
        var partie = Dragomino.initialiser("Alice", "Bob", "Chloé");
        partie.designerLePlusJeune(new Personne("Bob"));
        var entree = "1\n1 0\n1 1\n" + "1\n1 0\n1 1\n" + "1\n1 0\n1 1\n";

        Dragomino.jouerLaManche(new BufferedReader(new StringReader(entree)), invites, partie);

        assertThat(partie.riviere().getDominos()).isEmpty();
        assertThat(partie.joueurs()).allSatisfy(joueur -> assertThat(joueur.plateau().dominos()).hasSize(2));
        var texte = sortie.toString(StandardCharsets.UTF_8);
        assertThat(texte.lines().filter(l -> l.startsWith("Tour de ")).toList())
                .containsExactly("Tour de Bob.", "Tour de Chloé.", "Tour de Alice.");
    }

    @Test
    void jouer_la_manche_a_4_joueurs_utilise_les_4_dominos_de_la_riviere() throws IOException {
        var partie = Dragomino.initialiser("Alice", "Bob", "Chloé", "David");
        partie.designerLePlusJeune(new Personne("Alice"));
        var entree = "1\n1 0\n1 1\n".repeat(4);

        Dragomino.jouerLaManche(new BufferedReader(new StringReader(entree)), invites, partie);

        assertThat(partie.riviere().getDominos()).isEmpty();
        assertThat(sortie.toString(StandardCharsets.UTF_8).lines().filter(l -> l.startsWith("Tour de ")).count())
                .isEqualTo(4);
    }

    @Test
    void jouer_la_manche_ne_joue_aucun_tour_si_la_riviere_est_vide() throws IOException {
        var partie = Dragomino.initialiser("Alice", "Bob");
        partie.designerLePlusJeune(new Personne("Alice"));
        partie.riviere().getDominos().clear();

        Dragomino.jouerLaManche(new BufferedReader(new StringReader("")), invites, partie);

        assertThat(sortie.toString(StandardCharsets.UTF_8)).doesNotContain("Tour de");
    }
}
