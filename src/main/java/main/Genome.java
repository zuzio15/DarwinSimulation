package main;

import java.util.ArrayList;
import java.util.Collections;

public class Genome
    {
        private final ArrayList<Integer> genes;
        private int currGene;

        public Genome(int n) { // random genome
            genes = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                genes.add((int) (Math.random() * 8));
            }
            this.currGene = (int) (Math.random() * n);
        }

        public Genome(int n, ArrayList<Integer> genes, int mutations) { // set genome
            this.currGene = (int) (Math.random() * n);
            this.genes = genes;

            //mutations handling
            ArrayList<Boolean> shift = new ArrayList<>();
            for (int i = 0; i < n; i++) {shift.add(i < mutations);}
            Collections.shuffle(shift);

            for (int i = 0; i < n; i++) {
                if (shift.get(i)) {
                    genes.set(i, (int) (Math.random() * 8));
                }
            }
        }


        public int getGene() {
            int res = genes.get(currGene++);
            currGene %= genes.size();
            return res;
        }

        public ArrayList<Integer> getGenes() {
            return genes;
        }
    }
