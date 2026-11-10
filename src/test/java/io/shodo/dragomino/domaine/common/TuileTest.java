package io.shodo.dragomino.domaine.common;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import org.junit.jupiter.api.Test;

class TuileTest {

    @Test
    void une_tuile_a_deux_paysages() {
        var tuile = new Tuile(Paysage.PRAIRIE, Paysage.VOLCAN);

        assertThat(tuile.premier()).isEqualTo(Paysage.PRAIRIE);
        assertThat(tuile.second()).isEqualTo(Paysage.VOLCAN);
    }

    @Test
    void une_tuile_peut_avoir_deux_fois_le_meme_paysage() {
        assertThat(new Tuile(Paysage.DESERT, Paysage.DESERT).second()).isEqualTo(Paysage.DESERT);
    }

    @Test
    void deux_tuiles_de_memes_paysages_sont_egales() {
        assertThat(new Tuile(Paysage.DESERT, Paysage.PRAIRIE)).isEqualTo(new Tuile(Paysage.DESERT, Paysage.PRAIRIE));
    }

    @Test
    void une_tuile_sans_premier_paysage_est_refusee() {
        assertThatNullPointerException().isThrownBy(() -> new Tuile(null, Paysage.DESERT));
    }

    @Test
    void une_tuile_sans_second_paysage_est_refusee() {
        assertThatNullPointerException().isThrownBy(() -> new Tuile(Paysage.DESERT, null));
    }

    @Test
    void la_tuile_de_depart_a_toujours_les_paysages_desert_et_volcan() {
        assertThat(Tuile.DE_DEPART).isEqualTo(new Tuile(Paysage.DESERT, Paysage.VOLCAN));
    }
}
