package main.model;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

public record StatsSnapshot(int day, int animalNumber, int plantsNumber, int emptySpaces, HashSet<Genome> popularGenes, int averageEnergy, int averageDaysLived, double averageChildren) {
}
