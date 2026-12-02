package io.shodo.dragomino.domaine.plateau;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.shodo.dragomino.domaine.common.Domino;
import io.shodo.dragomino.domaine.common.Terrain;
import org.junit.jupiter.api.Test;

class PlateauTest {

    private static final Domino PRAIRIE_VOLCAN = new Domino(Terrain.PRAIRIE, Terrain.VOLCAN);

    @Test
    void un_plateau_neuf_ne_contient_que_le_domino_de_depart() {
        assertThat(new Plateau().dominos()).containsExactly(Domino.DE_DEPART);
    }

    @Test
    void le_domino_de_depart_occupe_deux_cases_cote_a_cote() {
        var plateau = new Plateau();

        assertThat(plateau.terrainEn(new Position(0, 0))).contains(Domino.DE_DEPART.premier());
        assertThat(plateau.terrainEn(new Position(0, 1))).contains(Domino.DE_DEPART.second());
    }

    @Test
    void une_case_vide_n_a_pas_de_terrain() {
        assertThat(new Plateau().terrainEn(new Position(3, 3))).isEmpty();
    }

    @Test
    void poser_un_domino_sur_deux_cases_cote_a_cote_horizontales() {
        var plateau = new Plateau();

        plateau.poser(PRAIRIE_VOLCAN, new Position(0, 2), new Position(0, 3));

        assertThat(plateau.terrainEn(new Position(0, 2))).contains(Terrain.PRAIRIE);
        assertThat(plateau.terrainEn(new Position(0, 3))).contains(Terrain.VOLCAN);
    }

    @Test
    void poser_un_domino_sur_deux_cases_l_une_sous_l_autre() {
        var plateau = new Plateau();

        plateau.poser(PRAIRIE_VOLCAN, new Position(1, 0), new Position(2, 0));

        assertThat(plateau.terrainEn(new Position(1, 0))).contains(Terrain.PRAIRIE);
        assertThat(plateau.terrainEn(new Position(2, 0))).contains(Terrain.VOLCAN);
    }

    @Test
    void poser_un_domino_avec_le_second_terrain_a_gauche_du_premier() {
        var plateau = new Plateau();

        plateau.poser(PRAIRIE_VOLCAN, new Position(0, -1), new Position(0, -2));

        assertThat(plateau.terrainEn(new Position(0, -1))).contains(Terrain.PRAIRIE);
        assertThat(plateau.terrainEn(new Position(0, -2))).contains(Terrain.VOLCAN);
    }

    @Test
    void poser_un_domino_avec_le_second_terrain_au_dessus_du_premier() {
        var plateau = new Plateau();

        plateau.poser(PRAIRIE_VOLCAN, new Position(-1, 0), new Position(-2, 0));

        assertThat(plateau.terrainEn(new Position(-1, 0))).contains(Terrain.PRAIRIE);
        assertThat(plateau.terrainEn(new Position(-2, 0))).contains(Terrain.VOLCAN);
    }

    @Test
    void un_domino_pose_est_ajoute_a_la_suite_du_domino_de_depart() {
        var plateau = new Plateau();

        plateau.poser(PRAIRIE_VOLCAN, new Position(0, 2), new Position(0, 3));

        assertThat(plateau.dominos()).containsExactly(Domino.DE_DEPART, PRAIRIE_VOLCAN);
    }

    @Test
    void un_domino_peut_etre_colle_par_son_seul_second_terrain() {
        var plateau = new Plateau();

        plateau.poser(PRAIRIE_VOLCAN, new Position(0, 3), new Position(0, 2));

        assertThat(plateau.terrainEn(new Position(0, 2))).contains(Terrain.VOLCAN);
        assertThat(plateau.terrainEn(new Position(0, 3))).contains(Terrain.PRAIRIE);
    }

    @Test
    void un_domino_non_colle_a_un_terrain_du_plateau_est_refuse() {
        var plateau = new Plateau();

        assertThatThrownBy(() -> plateau.poser(PRAIRIE_VOLCAN, new Position(5, 5), new Position(5, 6)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(plateau.dominos()).containsExactly(Domino.DE_DEPART);
        assertThat(plateau.terrainEn(new Position(5, 5))).isEmpty();
    }

    @Test
    void un_domino_qui_ne_touche_le_plateau_que_par_une_diagonale_est_refuse() {
        var plateau = new Plateau();

        assertThatThrownBy(() -> plateau.poser(PRAIRIE_VOLCAN, new Position(1, 2), new Position(1, 3)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void un_domino_sur_la_case_d_un_autre_domino_est_refuse() {
        var plateau = new Plateau();

        assertThatThrownBy(() -> plateau.poser(PRAIRIE_VOLCAN, new Position(0, 1), new Position(0, 2)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(plateau.terrainEn(new Position(0, 1))).contains(Domino.DE_DEPART.second());
    }

    @Test
    void un_domino_dont_le_second_terrain_chevauche_un_autre_domino_est_refuse() {
        var plateau = new Plateau();

        assertThatThrownBy(() -> plateau.poser(PRAIRIE_VOLCAN, new Position(0, 2), new Position(0, 1)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(plateau.terrainEn(new Position(0, 2))).isEmpty();
    }

    @Test
    void poser_un_domino_dont_les_terrains_touchent_des_terrains_differents_ne_cree_aucune_connexion() {
        var plateau = new Plateau();

        var connexions = plateau.poser(PRAIRIE_VOLCAN, new Position(0, 2), new Position(0, 3));

        assertThat(connexions).isEmpty();
    }

    @Test
    void poser_un_terrain_contre_un_terrain_de_meme_type_cree_une_connexion_de_ce_type() {
        var plateau = new Plateau();

        var connexions = plateau.poser(new Domino(Terrain.NEIGE, Terrain.PRAIRIE), new Position(0, 2), new Position(0, 3));

        assertThat(connexions).containsExactly(new Connexion(Terrain.NEIGE));
    }

    @Test
    void poser_un_domino_dont_les_deux_terrains_touchent_un_terrain_de_meme_type_cree_deux_connexions() {
        var plateau = new Plateau();

        var connexions = plateau.poser(new Domino(Terrain.NEIGE, Terrain.DESERT), new Position(1, 1), new Position(1, 0));

        assertThat(connexions).containsExactlyInAnyOrder(new Connexion(Terrain.NEIGE), new Connexion(Terrain.DESERT));
    }

    @Test
    void un_domino_a_deux_terrains_identiques_ne_cree_pas_de_connexion_avec_lui_meme() {
        var plateau = new Plateau();

        var connexions = plateau.poser(new Domino(Terrain.VOLCAN, Terrain.VOLCAN), new Position(0, 2), new Position(0, 3));

        assertThat(connexions).isEmpty();
    }

    @Test
    void un_domino_a_deux_terrains_identiques_cree_une_connexion_s_il_touche_un_terrain_de_meme_type() {
        var plateau = new Plateau();

        var connexions = plateau.poser(new Domino(Terrain.NEIGE, Terrain.NEIGE), new Position(0, 2), new Position(0, 3));

        assertThat(connexions).containsExactly(new Connexion(Terrain.NEIGE));
    }

    @Test
    void un_terrain_qui_touche_deux_terrains_de_meme_type_cree_deux_connexions() {
        var plateau = new Plateau();
        plateau.poser(new Domino(Terrain.NEIGE, Terrain.PRAIRIE), new Position(1, 0), new Position(2, 0));

        var connexions = plateau.poser(new Domino(Terrain.NEIGE, Terrain.VOLCAN), new Position(1, 1), new Position(1, 2));

        assertThat(connexions).containsExactly(new Connexion(Terrain.NEIGE), new Connexion(Terrain.NEIGE));
    }

    @Test
    void les_deux_terrains_d_un_domino_sur_la_meme_case_sont_refuses() {
        var plateau = new Plateau();

        assertThatThrownBy(() -> plateau.poser(PRAIRIE_VOLCAN, new Position(0, 2), new Position(0, 2)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(plateau.dominos()).containsExactly(Domino.DE_DEPART);
    }

    @Test
    void les_deux_terrains_d_un_domino_en_diagonale_sont_refuses() {
        var plateau = new Plateau();

        assertThatThrownBy(() -> plateau.poser(PRAIRIE_VOLCAN, new Position(0, 2), new Position(1, 3)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(plateau.terrainEn(new Position(0, 2))).isEmpty();
        assertThat(plateau.terrainEn(new Position(1, 3))).isEmpty();
    }

    @Test
    void les_deux_terrains_d_un_domino_separes_par_une_case_sont_refuses() {
        var plateau = new Plateau();

        assertThatThrownBy(() -> plateau.poser(PRAIRIE_VOLCAN, new Position(0, 2), new Position(0, 4)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(plateau.terrainEn(new Position(0, 2))).isEmpty();
        assertThat(plateau.terrainEn(new Position(0, 4))).isEmpty();
    }

    @Test
    void les_deux_terrains_d_un_domino_trop_eloignes_sont_refuses() {
        var plateau = new Plateau();

        assertThatThrownBy(() -> plateau.poser(PRAIRIE_VOLCAN, new Position(0, 2), new Position(5, 5)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void poser_sans_domino_ou_sans_position_est_refuse() {
        var plateau = new Plateau();

        assertThatThrownBy(() -> plateau.poser(null, new Position(0, 2), new Position(0, 3)))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> plateau.poser(PRAIRIE_VOLCAN, null, new Position(0, 3)))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> plateau.poser(PRAIRIE_VOLCAN, new Position(0, 2), null))
                .isInstanceOf(NullPointerException.class);
        assertThat(plateau.dominos()).containsExactly(Domino.DE_DEPART);
    }

    @Test
    void un_plateau_n_est_jamais_vide() {
        var plateau = new Plateau();
        assertThat(plateau.dominos()).isNotEmpty();

        plateau.poser(PRAIRIE_VOLCAN, new Position(0, 2), new Position(0, 3));
        assertThat(plateau.dominos()).isNotEmpty();

        assertThatThrownBy(() -> plateau.poser(PRAIRIE_VOLCAN, new Position(9, 9), new Position(9, 10)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(plateau.dominos()).isNotEmpty();
    }

    @Test
    void les_dominos_du_plateau_ne_sont_pas_modifiables_de_l_exterieur() {
        var dominos = new Plateau().dominos();

        assertThatThrownBy(() -> dominos.add(Domino.DE_DEPART)).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void les_terrains_exposent_les_cases_occupees_sans_permettre_de_les_modifier() {
        var plateau = new Plateau();
        plateau.poser(PRAIRIE_VOLCAN, new Position(1, 0), new Position(1, 1));

        assertThat(plateau.terrains()).containsOnly(
                java.util.Map.entry(new Position(0, 0), Terrain.DESERT),
                java.util.Map.entry(new Position(0, 1), Terrain.NEIGE),
                java.util.Map.entry(new Position(1, 0), Terrain.PRAIRIE),
                java.util.Map.entry(new Position(1, 1), Terrain.VOLCAN));
        var terrains = plateau.terrains();
        assertThatThrownBy(() -> terrains.put(new Position(5, 5), Terrain.FORET))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
