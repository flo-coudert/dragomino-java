package io.shodo.dragomino.domaine.personne;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import org.junit.jupiter.api.Test;

class PersonneTest {

    @Test
    void une_personne_a_un_nom() {
        assertThat(new Personne("Alice").nom()).isEqualTo("Alice");
    }

    @Test
    void une_personne_sans_nom_est_refusee() {
        assertThatNullPointerException().isThrownBy(() -> new Personne(null));
    }

    @Test
    void une_personne_au_nom_vide_est_refusee() {
        assertThatIllegalArgumentException().isThrownBy(() -> new Personne("  "));
    }
}
