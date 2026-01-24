package main.view.charts;

public enum ChartType {
    FOLLOW_ANIMALS,
    FOLLOW_PLANTS,
    FOLLOW_VACANT_SPACES,
    FOLLOW_AVG_LIFESPAN,
    FOLLOW_AVG_CHILDREN,
    FOLLOW_AVG_ENERGY;

    public static ChartType fromString(String s) {
        return switch (s) {
            case "followAnimals" -> ChartType.FOLLOW_ANIMALS;
            case "followPlants" -> ChartType.FOLLOW_PLANTS;
            case "followVacantSpaces" -> ChartType.FOLLOW_VACANT_SPACES;
            case "followAvgLifespan" -> ChartType.FOLLOW_AVG_LIFESPAN;
            case "followAvgChildren" -> ChartType.FOLLOW_AVG_CHILDREN;
            case "followAvgEnergy" -> ChartType.FOLLOW_AVG_ENERGY;
            default -> throw new IllegalArgumentException("Unknown chart type: " + s);
        };
    }

}
