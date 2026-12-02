package io.shodo.dragomino.domaine.oeuf;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import io.shodo.dragomino.domaine.common.Terrain;
import org.junit.jupiter.api.Test;

class OeufTest {

    @Test
    void un_oeuf_a_un_type_de_terrain_et_un_contenu() {
        var oeuf = new Oeuf(Terrain.PRAIRIE, Oeuf.Contenu.BEBE_DRAGON);

        assertThat(oeuf.terrain()).isEqualTo(Terrain.PRAIRIE);
        assertThat(oeuf.contenu()).isEqualTo(Oeuf.Contenu.BEBE_DRAGON);
    }

    @Test
    void un_oeuf_peut_etre_vide_ou_contenir_un_bebe_dragon() {
        assertThat(Oeuf.Contenu.values()).containsExactlyInAnyOrder(Oeuf.Contenu.VIDE, Oeuf.Contenu.BEBE_DRAGON);
    }

    @Test
    void un_oeuf_sans_terrain_est_refuse() {
        assertThatNullPointerException().isThrownBy(() -> new Oeuf(null, Oeuf.Contenu.VIDE));
    }

    @Test
    void un_oeuf_sans_contenu_est_refuse() {
        assertThatNullPointerException().isThrownBy(() -> new Oeuf(Terrain.VOLCAN, null));
    }
}
