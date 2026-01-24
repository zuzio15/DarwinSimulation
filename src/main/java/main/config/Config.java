package main.config;

public record Config(int mapWidth,
                     int mapHeight,
                     boolean variantOn,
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
                     int burningDamage,
                     int simTickLength,
                     int ringBuffer,
                     int chartDays
) {
    public Config() {
        this(20, 20, false, 20, 4, 5, 5, 5, 1, 3, 2, 2, 7, 10, 30, 4, 2, 50, 100, 50);
    }
}


