package io.shodo.dragomino.domaine.plateau;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.shodo.dragomino.domaine.common.Domino;
import io.shodo.dragomino.domaine.common.Terrain;
import org.junit.jupiter.api.Test;

class PlateauTest {

    @Test
    void un_plateau_neuf_ne_contient_que_le_domino_de_depart() {
        assertThat(new Plateau().dominos()).containsExactly(Domino.DE_DEPART);
    }

    @Test
    void poser_un_domino_le_place_apres_le_domino_de_depart() {
        var plateau = new Plateau();
        var domino = new Domino(Terrain.PRAIRIE, Terrain.VOLCAN);

        plateau.poser(domino);

        assertThat(plateau.dominos()).containsExactly(Domino.DE_DEPART, domino);
    }

    @Test
    void un_plateau_n_est_jamais_vide() {
        var plateau = new Plateau();
        assertThat(plateau.dominos()).isNotEmpty();

        plateau.poser(new Domino(Terrain.PRAIRIE, Terrain.VOLCAN));
        assertThat(plateau.dominos()).isNotEmpty();

        assertThatThrownBy(() -> plateau.poser(null)).isInstanceOf(NullPointerException.class);
        assertThat(plateau.dominos()).isNotEmpty();
    }

    @Test
    void poser_un_domino_nul_est_refuse() {
        var plateau = new Plateau();

        assertThatThrownBy(() -> plateau.poser(null)).isInstanceOf(NullPointerException.class);
        assertThat(plateau.dominos()).containsExactly(Domino.DE_DEPART);
    }

    @Test
    void les_dominos_du_plateau_ne_sont_pas_modifiables_de_l_exterieur() {
        var dominos = new Plateau().dominos();

        assertThatThrownBy(() -> dominos.add(Domino.DE_DEPART)).isInstanceOf(UnsupportedOperationException.class);
    }
}
