package main.model;

import java.util.ArrayList;
import java.util.List;

public record StatsSnapshot(int day, int animalNumber, int plantsNumber, int emptySpaces, List<Genome> popularGenes, int averageEnergy, int averageDaysLived, double averageChildren) {
}
