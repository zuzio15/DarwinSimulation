package main.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Objects;

public class Genome {
    private final ArrayList<Integer> genes;
    private int currGene;

    /**
     * Constructor for genome that handles animal creation upon the beginning of simulation. Produces a random genome of given length.
     *
     * @param genomeLength length of genome
     */
    public Genome(int genomeLength) { // random genome
        genes = new ArrayList<>();
        for (int i = 0; i < genomeLength; i++) {
            genes.add((int) (Math.random() * 8));
        }
        this.currGene = (int) (Math.random() * genomeLength);
    }

    /**
     * Constructor for genome that handles newborn animals. Receives premade genome via mating.
     * Random boolean list is generated with number of trues equal to mutations. It is then shuffled and where the value is true, a gene is chosen randomly.
     *
     * @param genomeLength length of genome
     * @param genes        premade genes
     * @param mutations    number of mutations
     */
    public Genome(int genomeLength, ArrayList<Integer> genes, int mutations) { // set genome
        this.currGene = (int) (Math.random() * genomeLength);
        this.genes = genes;

        //mutations handling
        ArrayList<Boolean> shift = new ArrayList<>();
        for (int i = 0; i < genomeLength; i++) {
            shift.add(i < mutations);
        }
        Collections.shuffle(shift);

        for (int i = 0; i < genomeLength; i++) {
            if (shift.get(i)) {
                genes.set(i, (int) (Math.random() * 8));
            }
        }
    }


    public int getGene() {
        int res = genes.get(currGene++);
        currGene %= genes.size(); // prevents leaving bounds
        return res;
    }

    public ArrayList<Integer> getGenes() {
        return genes;
    }

    /**
     * Constructor made for animal movement testing purposes. Allows choice of current gene.
     *
     * @param genomeLength length of genome
     * @param genes        premade genes
     * @param mutations    number of mutations
     * @param currGene     currently chosen gene
     */
    public Genome(int genomeLength, ArrayList<Integer> genes, int mutations, int currGene) { // set genome
        this.currGene = currGene;
        this.genes = genes;

        //mutations handling
        ArrayList<Boolean> shift = new ArrayList<>();
        for (int i = 0; i < genomeLength; i++) {
            shift.add(i < mutations);
        }
        Collections.shuffle(shift);

        for (int i = 0; i < genomeLength; i++) {
            if (shift.get(i)) {
                genes.set(i, (int) (Math.random() * 8));
            }
        }
    }

    public int getCurrGene() {
        return currGene;
    }

    @Override
    public String toString() {
        return genes.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Genome genome = (Genome) o;
        return Objects.equals(genes, genome.genes);
    }

    @Override
    public int hashCode() {
        return Objects.hash(genes);
    }

}
