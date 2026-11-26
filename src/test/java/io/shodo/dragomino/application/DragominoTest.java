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
    void le_resume_liste_chaque_joueur_avec_sa_domino_de_depart() {
        var resume = Dragomino.resume(Dragomino.initialiser("Alice", "Bob"));

        assertThat(resume)
                .contains("2 joueurs")
                .contains("Alice : DESERT/VOLCAN")
                .contains("Bob : DESERT/VOLCAN");
    }
}
