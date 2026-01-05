package main;

public record Config(int mapHeight,
                     int mapWidth,
                     boolean variant,
                     int startGrassNumber,
                     int consumptionEnergy,
                     int dailyGrassGrowth,
                     int startAnimalNumber,
                     int startEnergy,
                     int dailyEnergyUsage,
                     int matingEnergy,
                     int matingConsumptionEnergy,
                     int minimalMutationNumber,
                     int maximalMutationNUmber,
                     int genomeLength
    ) {

    public Config() { this( 10, 10, false, 20, 4, 5, 4, 5, 1, 3, 2, 2, 7, 10 ); }
}
