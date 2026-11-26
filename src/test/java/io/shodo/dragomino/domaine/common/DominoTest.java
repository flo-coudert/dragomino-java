package io.shodo.dragomino.domaine.common;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import org.junit.jupiter.api.Test;

class DominoTest {

    @Test
    void un_domino_a_deux_paysages() {
        var domino = new Domino(Terrain.PRAIRIE, Terrain.VOLCAN);

        assertThat(domino.premier()).isEqualTo(Terrain.PRAIRIE);
        assertThat(domino.second()).isEqualTo(Terrain.VOLCAN);
    }

    @Test
    void un_domino_peut_avoir_deux_fois_le_meme_paysage() {
        assertThat(new Domino(Terrain.DESERT, Terrain.DESERT).second()).isEqualTo(Terrain.DESERT);
    }

    @Test
    void deux_dominos_de_memes_paysages_sont_egaux() {
        assertThat(new Domino(Terrain.DESERT, Terrain.PRAIRIE)).isEqualTo(new Domino(Terrain.DESERT, Terrain.PRAIRIE));
    }

    @Test
    void un_domino_sans_premier_paysage_est_refuse() {
        assertThatNullPointerException().isThrownBy(() -> new Domino(null, Terrain.DESERT));
    }

    @Test
    void un_domino_sans_second_paysage_est_refuse() {
        assertThatNullPointerException().isThrownBy(() -> new Domino(Terrain.DESERT, null));
    }

    @Test
    void le_domino_de_depart_a_toujours_les_paysages_desert_et_neige() {
        assertThat(Domino.DE_DEPART).isEqualTo(new Domino(Terrain.DESERT, Terrain.NEIGE));
    }
}
