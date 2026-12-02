package io.shodo.dragomino.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

import io.shodo.dragomino.domaine.plateau.Position;
import java.util.List;
import org.junit.jupiter.api.Test;

class JeuWebTest {

    private final JeuWeb jeu = new JeuWeb();

    @Test
    void sans_partie_la_phase_est_aucune() {
        assertThat(jeu.etat()).isEqualTo("{\"phase\":\"AUCUNE\"}");
    }

    @Test
    void apres_le_demarrage_on_attend_la_designation_du_plus_jeune() {
        jeu.demarrer(List.of("Alice", " Bob "));

        assertThat(jeu.etat())
                .contains("\"phase\":\"PLUS_JEUNE\"")
                .contains("\"nom\":\"Alice\"")
                .contains("\"nom\":\"Bob\"")
                .doesNotContain("\"courant\"")
                .doesNotContain("\"riviere\"");
    }

    @Test
    void demarrer_refuse_les_memes_noms_que_le_domaine() {
        assertThatIllegalArgumentException().isThrownBy(() -> jeu.demarrer(List.of("Alice")));
        assertThatIllegalArgumentException().isThrownBy(() -> jeu.demarrer(List.of("Alice", "Alice")));
    }

    @Test
    void designer_le_plus_jeune_lance_la_manche_avec_lui_comme_joueur_courant() {
        jeu.demarrer(List.of("Alice", "Bob", "Chloé"));

        jeu.designerLePlusJeune(2);

        assertThat(jeu.etat())
                .contains("\"phase\":\"EN_COURS\"")
                .contains("\"courant\":1")
                .contains("\"riviere\":[{");
    }

    @Test
    void designer_un_joueur_inconnu_est_refuse() {
        jeu.demarrer(List.of("Alice", "Bob"));

        assertThatIllegalArgumentException().isThrownBy(() -> jeu.designerLePlusJeune(3));
        assertThat(jeu.phase()).isEqualTo(JeuWeb.Phase.PLUS_JEUNE);
    }

    @Test
    void on_ne_joue_pas_avant_la_designation_du_plus_jeune() {
        jeu.demarrer(List.of("Alice", "Bob"));

        assertThatIllegalStateException().isThrownBy(() -> jeu.jouer(1, new Position(1, 0), new Position(1, 1)));
    }

    @Test
    void jouer_pose_le_domino_sur_le_plateau_du_joueur_courant_puis_passe_la_main() {
        jeu.demarrer(List.of("Alice", "Bob"));
        jeu.designerLePlusJeune(1);

        jeu.jouer(1, new Position(1, 0), new Position(1, 1));

        assertThat(jeu.etat()).contains("\"courant\":1").contains("\"ligne\":1");
    }

    @Test
    void un_domino_inconnu_est_refuse_et_le_tour_reste_inchange() {
        jeu.demarrer(List.of("Alice", "Bob"));
        jeu.designerLePlusJeune(1);

        assertThatIllegalArgumentException().isThrownBy(() -> jeu.jouer(9, new Position(1, 0), new Position(1, 1)));

        assertThat(jeu.etat()).contains("\"courant\":0");
    }

    @Test
    void la_manche_se_termine_quand_la_riviere_est_vide() {
        jeu.demarrer(List.of("Alice", "Bob"));
        jeu.designerLePlusJeune(1);

        jeu.jouer(1, new Position(1, 0), new Position(1, 1));
        jeu.jouer(1, new Position(1, 0), new Position(1, 1));

        assertThat(jeu.phase()).isEqualTo(JeuWeb.Phase.TERMINEE);
        assertThat(jeu.etat()).contains("\"phase\":\"TERMINEE\"").contains("\"riviere\":[]");
    }

    @Test
    void les_poses_possibles_ne_proposent_que_des_cases_libres_et_incluent_la_pose_habituelle() {
        jeu.demarrer(List.of("Alice", "Bob"));
        jeu.designerLePlusJeune(1);

        var poses = jeu.posesPossibles(1);

        assertThat(poses)
                .startsWith("{\"poses\":[{")
                .contains("{\"ligne1\":1,\"colonne1\":0,\"ligne2\":1,\"colonne2\":1}")
                .doesNotContain("\"ligne1\":0,\"colonne1\":0")
                .doesNotContain("\"ligne2\":0,\"colonne2\":0");
    }

    @Test
    void les_poses_possibles_sont_refusees_hors_manche_ou_pour_un_domino_inconnu() {
        jeu.demarrer(List.of("Alice", "Bob"));
        assertThatIllegalStateException().isThrownBy(() -> jeu.posesPossibles(1));

        jeu.designerLePlusJeune(1);
        assertThatIllegalArgumentException().isThrownBy(() -> jeu.posesPossibles(9));
    }

    @Test
    void reinitialiser_efface_la_partie() {
        jeu.demarrer(List.of("Alice", "Bob"));

        jeu.reinitialiser();

        assertThat(jeu.phase()).isEqualTo(JeuWeb.Phase.AUCUNE);
    }

    @Test
    void texte_echappe_les_caracteres_speciaux_du_json() {
        assertThat(JeuWeb.texte("Al\"ice\\\n")).isEqualTo("\"Al\\\"ice\\\\\\n\"");
        assertThat(JeuWeb.texte("Chloé")).isEqualTo("\"Chloé\"");
    }
}
