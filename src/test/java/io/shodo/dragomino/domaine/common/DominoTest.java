package io.shodo.dragomino.domaine.common;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import org.junit.jupiter.api.Test;

class DominoTest {

    @Test
    void une_domino_a_deux_paysages() {
        var domino = new Domino(Terrain.PRAIRIE, Terrain.VOLCAN);

        assertThat(domino.premier()).isEqualTo(Terrain.PRAIRIE);
        assertThat(domino.second()).isEqualTo(Terrain.VOLCAN);
    }

    @Test
    void une_domino_peut_avoir_deux_fois_le_meme_paysage() {
        assertThat(new Domino(Terrain.DESERT, Terrain.DESERT).second()).isEqualTo(Terrain.DESERT);
    }

    @Test
    void deux_dominos_de_memes_paysages_sont_egales() {
        assertThat(new Domino(Terrain.DESERT, Terrain.PRAIRIE)).isEqualTo(new Domino(Terrain.DESERT, Terrain.PRAIRIE));
    }

    @Test
    void une_domino_sans_premier_paysage_est_refusee() {
        assertThatNullPointerException().isThrownBy(() -> new Domino(null, Terrain.DESERT));
    }

    @Test
    void une_domino_sans_second_paysage_est_refusee() {
        assertThatNullPointerException().isThrownBy(() -> new Domino(Terrain.DESERT, null));
    }

    @Test
    void la_domino_de_depart_a_toujours_les_paysages_desert_et_volcan() {
        assertThat(Domino.DE_DEPART).isEqualTo(new Domino(Terrain.DESERT, Terrain.VOLCAN));
    }
}
