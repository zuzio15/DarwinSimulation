package main.model;

import java.util.ArrayList;

public record StatsSnapshot(int day,int animalNumber, int plantsNumber, int emptySpaces, Genome popularGenes, int averageEnergy, int averageDaysLived, double averageChildren) {
}
