package main.config;

import java.util.HashSet;

/**
 * This class' purpose is to determine whether given configuration data is appropriate for simulation.
 */
public class ConfigValidator {
    final Config config;
    int errors = 0;
    String errorMessage = "";
    HashSet<String> invalidFields = new HashSet<>();

    public ConfigValidator(Config config) {
        this.config = config;
    }

    public int errorCount() {
        return errors;
    }

    public String errorMessage() {
        return errorMessage;
    }

    public HashSet<String> getInvalidFields() {
        return invalidFields;
    }

    /**
     * Runs a series of tests, provided with data as ints in the Config object. Results can then be received via getters.
     */
    public void validate() {
        errors = 0;
        errorMessage = "";
        invalidFields.clear();

        // Range tests
        if (!testWidthRange()) {
            errors++;
            invalidFields.add("width");
        }
        if (!testHeightRange()) {
            errors++;
            invalidFields.add("height");
        }
        if (!testBurningTimeRange()) {
            errors++;
            invalidFields.add("burningTime");
        }
        if (!testStartGrassNumberRange()) {
            errors++;
            invalidFields.add("startGrassNumber");
        }
        if (!testConsumptionEnergyRange()) {
            errors++;
            invalidFields.add("consumptionEnergy");
        }
        if (!testDailyGrassGrowthRange()) {
            errors++;
            invalidFields.add("dailyGrassGrowth");
        }
        if (!testStartAnimalNumberRange()) {
            errors++;
            invalidFields.add("startAnimalNumber");
        }
        if (!testStartEnergyRange()) {
            errors++;
            invalidFields.add("startEnergy");
        }
        if (!testDailyEnergyUsageRange()) {
            errors++;
            invalidFields.add("dailyEnergyUsage");
        }
        if (!testMatingEnergyLimitRange()) {
            errors++;
            invalidFields.add("matingEnergyLimit");
        }
        if (!testMatingEnergyDepletionRange()) {
            errors++;
            invalidFields.add("matingEnergyDepletion");
        }
        if (!testMinimalMutationNumberRange()) {
            errors++;
            invalidFields.add("minimalMutationNumber");
        }
        if (!testMaximalMutationNumberRange()) {
            errors++;
            invalidFields.add("maximalMutationNumber");
        }
        if (!testGenomeLengthRange()) {
            errors++;
            invalidFields.add("genomeLength");
        }
        if (!testFirePercentageRange()) {
            errors++;
            invalidFields.add("firePercentage");
        }
        if (!testBurningDamageRange()) {
            errors++;
            invalidFields.add("burningDamage");
        }
        if (!testSimTickLengthRange()) {
            errors++;
            invalidFields.add("simTickLength");
        }
        if (!testRingBufferRange()) {
            errors++;
            invalidFields.add("ringBuffer");
        }
        if (!testGraphDaysRange()) {
            errors++;
            invalidFields.add("chartDays");
        }


        // Relation tests
        if (!testMutationsRangeCorrect()) {
            errors++;
            invalidFields.add("minimalMutationNumber");
            invalidFields.add("maximalMutationNumber");
        }

        if (!testMaximalMutationWithinGenomeLength()) {
            errors++;
            invalidFields.add("maximalMutationNumber");
            invalidFields.add("genomeLength");
        }

        if (!testMatingEnergyRelation()) {
            errors++;
            invalidFields.add("matingEnergyLimit");
            invalidFields.add("matingEnergyDepletion");
        }

        if (!startingGrassAreaRelation()) {
            errors++;
            invalidFields.add("startGrassNumber");
            invalidFields.add("width");
            invalidFields.add("height");
        }

        if (!startingAnimalsAreaRelation()) {
            errors++;
            invalidFields.add("startAnimalNumber");
            invalidFields.add("width");
            invalidFields.add("height");
        }

    }

    /**
     * Validates that minimal mutation number is not higher than maximal mutation number
     */
    public boolean testMutationsRangeCorrect() {
        if (config.minimalMutationNumber() > config.maximalMutationNumber()) {
            errorMessage = "Minimalna ilość mutacji jest większa od maksymalnej";
            return false;
        }
        return true;
    }

    /**
     * Validates that maximal possible number of mutations doesn't exceed the genome length
     */
    public boolean testMaximalMutationWithinGenomeLength() {
        if (config.maximalMutationNumber() > config.genomeLength()) {
            errorMessage = "Maksymalna dopuszczalna liczba mutacji przekracza długość genomu";
            return false;
        }
        return true;
    }

    /**
     * Validates that energy depletion during mating does not exceed the minimum energy. Therefore, the animal cannot mate and instantly die
     */
    public boolean testMatingEnergyRelation() {
        if (config.matingEnergyDepletion() > config.matingEnergyLimit()) {
            errorMessage = "Zużycie energii przy rozmnażaniu przekracza dolny próg energii rozmnażania";
            return false;
        }
        return true;
    }

    public boolean startingGrassAreaRelation() {
        if (config.startGrassNumber() > config.mapWidth() * config.mapHeight()) {
            errorMessage = "Ilość startowej trawy przekracza pole powierzchni mapy (%d)"
                    .formatted(config.mapWidth() * config.mapHeight());
            return false;
        }
        return true;
    }

    public boolean startingAnimalsAreaRelation() {
        if (config.startAnimalNumber() > config.mapWidth() * config.mapHeight()) {
            errorMessage = "Ilość początkowych zwierząt przekracza pole powierzchni mapy (%d)"
                    .formatted(config.mapWidth() * config.mapHeight());
            return false;
        }
        return true;
    }

    // Below methods exist for sole purpose of checking whether each field is within given limits.

    public boolean isOutOfRange(int min, int max, int val) {
        return min > val || max < val;
    }

    public boolean testWidthRange() {
        if (isOutOfRange(ConfigLimits.MIN_WIDTH, ConfigLimits.MAX_WIDTH, config.mapWidth())) {
            errorMessage = "Dopuszczalny zakres szerokości mapy: %d - %d".formatted(ConfigLimits.MIN_WIDTH, ConfigLimits.MAX_WIDTH);
            return false;
        }
        return true;
    }

    public boolean testHeightRange() {
        if (isOutOfRange(ConfigLimits.MIN_HEIGHT, ConfigLimits.MAX_HEIGHT, config.mapHeight())) {
            errorMessage = "Dopuszczalny zakres wysokości mapy: %d - %d".formatted(ConfigLimits.MIN_HEIGHT, ConfigLimits.MAX_HEIGHT);
            return false;
        }
        return true;
    }

    public boolean testBurningTimeRange() {
        if (!config.variantOn()) return true; // auto-approved if fire variant is off

        if (isOutOfRange(ConfigLimits.BURNING_TIME_MIN, ConfigLimits.BURNING_TIME_MAX, config.burningTime())) {
            errorMessage = "Dopuszczalny czas płonięcia: %d - %d"
                    .formatted(ConfigLimits.BURNING_TIME_MIN, ConfigLimits.BURNING_TIME_MAX);
            return false;
        }
        return true;
    }

    public boolean testStartGrassNumberRange() {
        if (isOutOfRange(ConfigLimits.START_GRASS_NUMBER_MIN, ConfigLimits.START_GRASS_NUMBER_MAX, config.startGrassNumber())) {
            errorMessage = "Dopuszczalna początkowa liczba traw: %d - %d"
                    .formatted(ConfigLimits.START_GRASS_NUMBER_MIN, ConfigLimits.START_GRASS_NUMBER_MAX);
            return false;
        }
        return true;
    }

    public boolean testConsumptionEnergyRange() {
        if (isOutOfRange(ConfigLimits.CONSUMPTION_ENERGY_MIN, ConfigLimits.CONSUMPTION_ENERGY_MAX, config.consumptionEnergy())) {
            errorMessage = "Dopuszczalna konsumpcja energii: %d - %d"
                    .formatted(ConfigLimits.CONSUMPTION_ENERGY_MIN, ConfigLimits.CONSUMPTION_ENERGY_MAX);
            return false;
        }
        return true;
    }

    public boolean testDailyGrassGrowthRange() {
        if (isOutOfRange(ConfigLimits.DAILY_GRASS_GROWTH_MIN, ConfigLimits.DAILY_GRASS_GROWTH_MAX, config.dailyGrassGrowth())) {
            errorMessage = "Dopuszczalny dzienny wzrost trawy: %d - %d"
                    .formatted(ConfigLimits.DAILY_GRASS_GROWTH_MIN, ConfigLimits.DAILY_GRASS_GROWTH_MAX);
            return false;
        }
        return true;
    }

    public boolean testStartAnimalNumberRange() {
        if (isOutOfRange(ConfigLimits.START_ANIMAL_NUMBER_MIN, ConfigLimits.START_ANIMAL_NUMBER_MAX, config.startAnimalNumber())) {
            errorMessage = "Dopuszczalna początkowa liczba zwierząt: %d - %d"
                    .formatted(ConfigLimits.START_ANIMAL_NUMBER_MIN, ConfigLimits.START_ANIMAL_NUMBER_MAX);
            return false;
        }
        return true;
    }

    public boolean testStartEnergyRange() {
        if (isOutOfRange(ConfigLimits.START_ENERGY_MIN, ConfigLimits.START_ENERGY_MAX, config.startEnergy())) {
            errorMessage = "Dopuszczalna początkowa energia: %d - %d"
                    .formatted(ConfigLimits.START_ENERGY_MIN, ConfigLimits.START_ENERGY_MAX);
            return false;
        }
        return true;
    }

    public boolean testDailyEnergyUsageRange() {
        if (isOutOfRange(ConfigLimits.DAILY_ENERGY_USAGE_MIN, ConfigLimits.DAILY_ENERGY_USAGE_MAX, config.dailyEnergyUsage())) {
            errorMessage = "Dopuszczalne dzienne zużycie energii: %d - %d"
                    .formatted(ConfigLimits.DAILY_ENERGY_USAGE_MIN, ConfigLimits.DAILY_ENERGY_USAGE_MAX);
            return false;
        }
        return true;
    }

    public boolean testMatingEnergyLimitRange() {
        if (isOutOfRange(ConfigLimits.MATING_ENERGY_LIMIT_MIN, ConfigLimits.MATING_ENERGY_LIMIT_MAX, config.matingEnergyLimit())) {
            errorMessage = "Dopuszczalny limit energii do rozrodu: %d - %d"
                    .formatted(ConfigLimits.MATING_ENERGY_LIMIT_MIN, ConfigLimits.MATING_ENERGY_LIMIT_MAX);
            return false;
        }
        return true;
    }

    public boolean testMatingEnergyDepletionRange() {
        if (isOutOfRange(ConfigLimits.MATING_ENERGY_DEPLETION_MIN, ConfigLimits.MATING_ENERGY_DEPLETION_MAX, config.matingEnergyDepletion())) {
            errorMessage = "Dopuszczalne zużycie energii przy rozrodzie: %d - %d"
                    .formatted(ConfigLimits.MATING_ENERGY_DEPLETION_MIN, ConfigLimits.MATING_ENERGY_DEPLETION_MAX);
            return false;
        }
        return true;
    }

    public boolean testMinimalMutationNumberRange() {
        if (isOutOfRange(ConfigLimits.MINIMAL_MUTATION_NUMBER_MIN, ConfigLimits.MINIMAL_MUTATION_NUMBER_MAX, config.minimalMutationNumber())) {
            errorMessage = "Dopuszczalna minimalna liczba mutacji: %d - %d"
                    .formatted(ConfigLimits.MINIMAL_MUTATION_NUMBER_MIN, ConfigLimits.MINIMAL_MUTATION_NUMBER_MAX);
            return false;
        }
        return true;
    }

    public boolean testMaximalMutationNumberRange() {
        if (isOutOfRange(ConfigLimits.MAXIMAL_MUTATION_NUMBER_MIN, ConfigLimits.MAXIMAL_MUTATION_NUMBER_MAX, config.maximalMutationNumber())) {
            errorMessage = "Dopuszczalna maksymalna liczba mutacji: %d - %d"
                    .formatted(ConfigLimits.MAXIMAL_MUTATION_NUMBER_MIN, ConfigLimits.MAXIMAL_MUTATION_NUMBER_MAX);
            return false;
        }
        return true;
    }

    public boolean testGenomeLengthRange() {
        if (isOutOfRange(ConfigLimits.GENOME_LENGTH_MIN, ConfigLimits.GENOME_LENGTH_MAX, config.genomeLength())) {
            errorMessage = "Dopuszczalna długość genomu: %d - %d"
                    .formatted(ConfigLimits.GENOME_LENGTH_MIN, ConfigLimits.GENOME_LENGTH_MAX);
            return false;
        }
        return true;
    }

    public boolean testFirePercentageRange() {
        if (!config.variantOn()) return true;

        if (isOutOfRange(ConfigLimits.FIRE_PERCENTAGE_MIN, ConfigLimits.FIRE_PERCENTAGE_MAX, config.firePercentage())) {
            errorMessage = "Dopuszczalny procent pożaru: %d - %d"
                    .formatted(ConfigLimits.FIRE_PERCENTAGE_MIN, ConfigLimits.FIRE_PERCENTAGE_MAX);
            return false;
        }
        return true;
    }

    public boolean testBurningDamageRange() {
        if (!config.variantOn()) return true;

        if (isOutOfRange(ConfigLimits.BURNING_DAMAGE_MIN, ConfigLimits.BURNING_DAMAGE_MAX, config.burningDamage())) {
            errorMessage = "Dopuszczalne obrażenia od płonięcia: %d - %d"
                    .formatted(ConfigLimits.BURNING_DAMAGE_MIN, ConfigLimits.BURNING_DAMAGE_MAX);
            return false;
        }
        return true;
    }

    public boolean testSimTickLengthRange() {
        if (isOutOfRange(ConfigLimits.SIM_TICK_LENGTH_MIN, ConfigLimits.SIM_TICK_LENGTH_MAX, config.simTickLength())) {
            errorMessage = "Dopuszczalna długość ticku symulacji: %d - %d"
                    .formatted(ConfigLimits.SIM_TICK_LENGTH_MIN, ConfigLimits.SIM_TICK_LENGTH_MAX);
            return false;
        }
        return true;
    }

    public boolean testRingBufferRange() {
        if (isOutOfRange(ConfigLimits.RING_BUFFER_MIN, ConfigLimits.RING_BUFFER_MAX, config.ringBuffer())) {
            errorMessage = "Dopuszczalna długość ring buffera: %d - %d"
                    .formatted(ConfigLimits.RING_BUFFER_MIN, ConfigLimits.RING_BUFFER_MAX);
            return false;
        }
        return true;
    }

    public boolean testGraphDaysRange() {
        if (isOutOfRange(ConfigLimits.GRAPH_DAYS_MIN, ConfigLimits.GRAPH_DAYS_MAX, config.chartDays())) {
            errorMessage = "Dopuszczalna ilość dni wykresu: %d - %d"
                    .formatted(ConfigLimits.GRAPH_DAYS_MIN, ConfigLimits.GRAPH_DAYS_MAX);
            return false;
        }
        return true;
    }
}
