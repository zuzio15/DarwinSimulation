package main;

import main.model.Genome;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

class GenomeTest {

    @Test
    public void randomGenomeTest() {
        //given
        Genome genome = new Genome(5);

        //then
        for (int i = 0; i < 5; i++) {
            int gene = genome.getGene();
            assertTrue(0 <= gene && gene <= 7);
        }
    }

    @Test
    public void premadeGenomeTest() {
        //given
        ArrayList<Integer> genes1 = new ArrayList<>(List.of(1, 2));
        ArrayList<Integer> genes2 = new ArrayList<>(List.of(3, 4, 5));

        //when
        Genome genome1 = new Genome(2, genes1, 0);
        Genome genome2 = new Genome(2, genes2, 0);

        genes1 = genome1.getGenes();
        genes2 = genome2.getGenes();

        ArrayList<Integer> genes = genes1;
        genes.addAll(genes2);

        Genome finalGenome = new Genome(5, genes, 0);

        ArrayList<Integer> expected = new ArrayList<>(List.of(1, 2, 3, 4, 5));

        //then
        assertEquals(expected, finalGenome.getGenes());
    }

    @Test
    public void mutationTest() { // warning: due to random nature of mutations, might need additional double-checking upon modification
        for (int x = 0; x < 1000; x++) { // run test 1000 times to minimize risk of error
            Genome genome = new Genome(10, new ArrayList<>(List.of(0, 1, 2, 3, 4, 5, 6, 7, 0, 1)), 2);
            ArrayList<Integer> expected = new ArrayList<>(List.of(0, 1, 2, 3, 4, 5, 6, 7, 0, 1));

            int changed = 0;
            for (int i = 0; i < 10; i++) {
                if (!Objects.equals(expected.get(i), genome.getGenes().get(i))) {
                    changed++;
                }
            }
            assertTrue(changed <= 2);
        }
    }

}