package main.view.charts;

import javafx.scene.chart.XYChart;
import main.Simulation;
/**
 * creates data for charts based on simulation snapshots
 */
public class ChartManager {

    private final XYChart.Series<Number, Number> series;

    public ChartManager(int startDay, int endDay, Simulation simulation, ChartType type) {
        this.series = new XYChart.Series<>();

        for (int i = startDay - 1; i < endDay - 1; i++) {
            var snapshot = simulation.getStatsSnapshot().get(i);
            if (snapshot == null) continue;

            Number value = switch (type) {
                case FOLLOW_ANIMALS -> snapshot.animalNumber();
                case FOLLOW_PLANTS -> snapshot.plantsNumber();
                case FOLLOW_VACANT_SPACES -> snapshot.emptySpaces();
                case FOLLOW_AVG_LIFESPAN -> snapshot.averageDaysLived();
                case FOLLOW_AVG_CHILDREN -> snapshot.averageChildren();
                case FOLLOW_AVG_ENERGY -> snapshot.averageEnergy();
            };

            series.getData().add(new XYChart.Data<>(i, value));
        }
    }

    public XYChart.Series<Number, Number> getSeries() {
        return series;
    }
}
