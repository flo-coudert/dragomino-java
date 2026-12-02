package io.shodo.dragomino.domaine.domino;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class BoiteDominosTest {

    @Test
    void la_boite_contient_28_dominos() {
        assertThat(new BoiteDominos().piocher(28)).hasSize(28);
    }

    @Test
    void la_composition_suit_la_planche_officielle() {
        var parTerrains = new BoiteDominos().piocher(28).stream()
                .collect(Collectors.groupingBy(d -> d.premier() + "/" + d.second(), Collectors.counting()));

        assertThat(parTerrains).containsOnly(
                Map.entry("DESERT/VOLCAN", 2L), Map.entry("DESERT/DESERT", 1L), Map.entry("DESERT/ROCHER", 1L),
                Map.entry("NEIGE/NEIGE", 1L), Map.entry("DESERT/FORET", 2L), Map.entry("NEIGE/ROCHER", 2L),
                Map.entry("NEIGE/VOLCAN", 2L), Map.entry("DESERT/PRAIRIE", 3L), Map.entry("NEIGE/FORET", 2L),
                Map.entry("PRAIRIE/ROCHER", 2L), Map.entry("PRAIRIE/VOLCAN", 1L), Map.entry("FORET/VOLCAN", 2L),
                Map.entry("NEIGE/PRAIRIE", 2L), Map.entry("PRAIRIE/FORET", 2L), Map.entry("FORET/ROCHER", 2L),
                Map.entry("ROCHER/VOLCAN", 1L));
    }

    @Test
    void la_boite_est_melangee() {
        var ordreFixe = new BoiteDominos(new Random(1)).piocher(28);

        assertThat(new BoiteDominos(new Random(2)).piocher(28)).isNotEqualTo(ordreFixe);
        assertThat(new BoiteDominos(new Random(1)).piocher(28)).isEqualTo(ordreFixe);
    }

    @Test
    void le_melange_conserve_les_28_dominos() {
        var melanges = new BoiteDominos(new Random(42)).piocher(28);
        var planche = new BoiteDominos(new Random(7)).piocher(28);

        assertThat(melanges).containsExactlyInAnyOrderElementsOf(planche);
    }

    @Test
    void piocher_retire_les_dominos_de_la_boite() {
        var boite = new BoiteDominos();

        boite.piocher(4);

        assertThat(boite.restants()).isEqualTo(24);
        assertThat(boite.piocher(24)).hasSize(24);
    }

    @Test
    void piocher_plus_que_le_reste_est_refuse() {
        var boite = new BoiteDominos();
        boite.piocher(28);

        assertThatIllegalStateException().isThrownBy(() -> boite.piocher(1));
    }

    @Test
    void piocher_un_nombre_negatif_est_refuse() {
        assertThatIllegalArgumentException().isThrownBy(() -> new BoiteDominos().piocher(-1));
    }
}
