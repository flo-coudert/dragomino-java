package io.shodo.dragomino.domaine.common;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class PlateauTest {

    @Test
    void un_plateau_neuf_ne_contient_que_la_domino_de_depart() {
        assertThat(new Plateau().dominos()).containsExactly(Domino.DE_DEPART);
    }

    @Test
    void les_dominos_du_plateau_ne_sont_pas_modifiables_de_l_exterieur() {
        var dominos = new Plateau().dominos();

        assertThatThrownBy(() -> dominos.add(Domino.DE_DEPART)).isInstanceOf(UnsupportedOperationException.class);
    }
}
