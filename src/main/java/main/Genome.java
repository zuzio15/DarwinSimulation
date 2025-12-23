package main;

import java.util.Iterator;

public class Genome
    {
        private final int[] genes;
        private int currGene = 0;

        public Genome(int n, int currGene) {
            genes = new int[n];
            for (int i = 0; i < n; i++) {
                genes[i] = (int) (Math.random() * 8);
            }
            this.currGene = currGene;
        }

        public int getGene() {
            int res = genes[currGene++];
            currGene %= genes.length;
            return res;
        }
    }
