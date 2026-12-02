package io.shodo.dragomino.domaine.oeuf;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import io.shodo.dragomino.domaine.common.Terrain;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class BoiteOeufsTest {

    private static final int BEBES_DRAGONS_PAR_TERRAIN = 7;

    private static int nombreDOeufs(Terrain terrain) {
        return switch (terrain) {
            case VOLCAN -> 9;
            case ROCHER -> 10;
            case FORET -> 11;
            case PRAIRIE -> 12;
            case NEIGE -> 13;
            case DESERT -> 14;
        };
    }

    private static java.util.List<Oeuf> piocherTout(BoiteOeufs boiteOeufs, Terrain terrain) {
        return IntStream.range(0, nombreDOeufs(terrain)).mapToObj(i -> boiteOeufs.piocherUnOeuf(terrain)).toList();
    }

    @ParameterizedTest
    @EnumSource(Terrain.class)
    void piocher_un_oeuf_donne_un_oeuf_du_terrain_demande(Terrain terrain) {
        assertThat(new BoiteOeufs().piocherUnOeuf(terrain).terrain()).isEqualTo(terrain);
    }

    @ParameterizedTest
    @EnumSource(Terrain.class)
    void chaque_terrain_a_son_nombre_d_oeufs_dont_7_bebes_dragons(Terrain terrain) {
        var oeufs = piocherTout(new BoiteOeufs(), terrain);

        assertThat(oeufs).hasSize(nombreDOeufs(terrain));
        assertThat(oeufs).filteredOn(oeuf -> oeuf.contenu() == Oeuf.Contenu.BEBE_DRAGON)
                .hasSize(BEBES_DRAGONS_PAR_TERRAIN);
        assertThat(oeufs).filteredOn(oeuf -> oeuf.contenu() == Oeuf.Contenu.VIDE)
                .hasSize(nombreDOeufs(terrain) - BEBES_DRAGONS_PAR_TERRAIN);
    }

    @ParameterizedTest
    @EnumSource(Terrain.class)
    void piocher_dans_un_terrain_epuise_est_refuse(Terrain terrain) {
        var boiteOeufs = new BoiteOeufs();
        piocherTout(boiteOeufs, terrain);

        assertThatIllegalStateException().isThrownBy(() -> boiteOeufs.piocherUnOeuf(terrain));
    }

    @Test
    void epuiser_un_terrain_ne_touche_pas_aux_oeufs_des_autres_terrains() {
        var boiteOeufs = new BoiteOeufs();
        piocherTout(boiteOeufs, Terrain.VOLCAN);

        assertThat(piocherTout(boiteOeufs, Terrain.DESERT)).hasSize(nombreDOeufs(Terrain.DESERT));
    }

    @Test
    void piocher_un_oeuf_sans_terrain_est_refuse() {
        assertThatNullPointerException().isThrownBy(() -> new BoiteOeufs().piocherUnOeuf(null));
    }
}
