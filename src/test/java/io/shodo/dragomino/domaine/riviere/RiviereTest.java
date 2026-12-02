package io.shodo.dragomino.domaine.riviere;

import io.shodo.dragomino.domaine.common.Domino;
import io.shodo.dragomino.domaine.common.Terrain;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class RiviereTest {

    @Test
    public void remplir_riviere() {
        Riviere riviere = new Riviere();
        riviere.remplirRiviere(List.of(new Domino(Terrain.DESERT, Terrain.PRAIRIE), new Domino(Terrain.DESERT, Terrain.VOLCAN),
                new Domino(Terrain.DESERT, Terrain.VOLCAN), new Domino(Terrain.VOLCAN, Terrain.VOLCAN)));

        assertThat(riviere.getDominos()).hasSize(4);
    }

    @Test
    public void remplir_riviere_vide_les_dominos_restants_de_la_manche_precedente() {
        Riviere riviere = new Riviere();
        riviere.remplirRiviere(List.of(new Domino(Terrain.DESERT, Terrain.PRAIRIE), new Domino(Terrain.DESERT, Terrain.VOLCAN),
                new Domino(Terrain.DESERT, Terrain.VOLCAN), new Domino(Terrain.VOLCAN, Terrain.VOLCAN)));
        List<Domino> nouvelleManche = List.of(new Domino(Terrain.PRAIRIE, Terrain.PRAIRIE), new Domino(Terrain.PRAIRIE, Terrain.VOLCAN),
                new Domino(Terrain.DESERT, Terrain.DESERT), new Domino(Terrain.VOLCAN, Terrain.PRAIRIE));

        riviere.remplirRiviere(nouvelleManche);

        assertThat(riviere.getDominos()).containsExactlyElementsOf(nouvelleManche);
    }

    @Test
    public void remplir_riviere_avec_moins_de_4_dominos_est_refuse() {
        Riviere riviere = new Riviere();
        List<Domino> troisDominos = List.of(new Domino(Terrain.DESERT, Terrain.PRAIRIE),
                new Domino(Terrain.DESERT, Terrain.VOLCAN), new Domino(Terrain.VOLCAN, Terrain.VOLCAN));

        assertThatThrownBy(() -> riviere.remplirRiviere(troisDominos))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(riviere.getDominos()).isEmpty();
    }

    @Test
    public void remplir_riviere_avec_plus_de_4_dominos_est_refuse() {
        Riviere riviere = new Riviere();
        List<Domino> cinqDominos = List.of(new Domino(Terrain.DESERT, Terrain.PRAIRIE),
                new Domino(Terrain.DESERT, Terrain.VOLCAN), new Domino(Terrain.DESERT, Terrain.VOLCAN),
                new Domino(Terrain.VOLCAN, Terrain.VOLCAN), new Domino(Terrain.PRAIRIE, Terrain.PRAIRIE));

        assertThatThrownBy(() -> riviere.remplirRiviere(cinqDominos))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(riviere.getDominos()).isEmpty();
    }

    @Test
    public void choisir_un_domino_de_la_riviere_le_retire_de_la_riviere() {
        Riviere riviere = new Riviere();
        Domino choisi = new Domino(Terrain.VOLCAN, Terrain.VOLCAN);
        riviere.remplirRiviere(List.of(new Domino(Terrain.DESERT, Terrain.PRAIRIE), new Domino(Terrain.DESERT, Terrain.VOLCAN),
                new Domino(Terrain.PRAIRIE, Terrain.PRAIRIE), choisi));

        Domino resultat = riviere.choisirUnDomino(choisi);

        assertThat(resultat).isEqualTo(choisi);
        assertThat(riviere.getDominos()).hasSize(3).doesNotContain(choisi);
    }

    @Test
    public void choisir_un_domino_dans_une_riviere_vide_est_refuse() {
        Riviere riviere = new Riviere();

        assertThatThrownBy(() -> riviere.choisirUnDomino(new Domino(Terrain.DESERT, Terrain.DESERT)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("La rivière est vide");
    }

    @Test
    public void choisir_un_domino_absent_de_la_riviere_est_refuse() {
        Riviere riviere = new Riviere();
        riviere.remplirRiviere(List.of(new Domino(Terrain.DESERT, Terrain.PRAIRIE), new Domino(Terrain.DESERT, Terrain.VOLCAN),
                new Domino(Terrain.PRAIRIE, Terrain.PRAIRIE), new Domino(Terrain.VOLCAN, Terrain.VOLCAN)));

        assertThatThrownBy(() -> riviere.choisirUnDomino(new Domino(Terrain.DESERT, Terrain.DESERT)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(riviere.getDominos()).hasSize(4);
    }

    @Test
    public void vider_la_riviere_jette_tous_les_dominos_restants() {
        Riviere riviere = new Riviere();
        riviere.remplirRiviere(List.of(new Domino(Terrain.DESERT, Terrain.PRAIRIE), new Domino(Terrain.DESERT, Terrain.VOLCAN),
                new Domino(Terrain.PRAIRIE, Terrain.PRAIRIE), new Domino(Terrain.VOLCAN, Terrain.VOLCAN)));

        riviere.vider();

        assertThat(riviere.getDominos()).isEmpty();
    }
}
