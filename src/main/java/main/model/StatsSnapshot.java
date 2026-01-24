package main.model;

import java.util.HashSet;

/**
 * Contains all simulation statistics from specified day
 */
public record StatsSnapshot(int day, int animalNumber, int plantsNumber, int emptySpaces, HashSet<Genome> popularGenes,
                            double averageEnergy, double averageDaysLived, double averageChildren) {
}
