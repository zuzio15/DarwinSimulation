package main.model;

import java.util.HashSet;


public record StatsSnapshot(int day, int animalNumber, int plantsNumber, int emptySpaces, HashSet<Genome> popularGenes,
                            int averageEnergy, int averageDaysLived, double averageChildren) {
}
