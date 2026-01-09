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
                     int matingEnergyLimit,
                     int matingEnergyDepletion,
                     int minimalMutationNumber,
                     int maximalMutationNumber,
                     int genomeLength,
                     int firePercentage,
                     int burningTime, //ma byc >0
                     int burningDamage
    ) {
    public Config() { this( 10, 10, false, 20, 4, 5, 7, 5, 1, 3, 2,2, 7, 10,1,2, 2); }
}


