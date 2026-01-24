package main.view;

import javafx.scene.chart.XYChart;
import javafx.scene.paint.Color;
import main.model.Simulation;
import main.view.colors.ColorConfig;
import main.view.colors.ColorKey;

public class GraphManager {

    private XYChart.Series<Number,Number> series;
    public GraphManager(int startDay, int endDay, Simulation simulation,String type){
       this.series = new XYChart.Series<>();
        for(int i=startDay; i<endDay+1;i++){
            if(simulation.getStatsSnapshot().get(i)!=null){
                Number value=0;
                switch (type){
                    case "followAnimals":
                        value=simulation.getStatsSnapshot().get(i).animalNumber();
                        break;
                    case "followPlants":
                        value=simulation.getStatsSnapshot().get(i).plantsNumber();
                        break;
                    case "followVacantSpaces":
                        value=simulation.getStatsSnapshot().get(i).emptySpaces();
                        break;
                    case "followAvgLifespan":
                        value=simulation.getStatsSnapshot().get(i).averageDaysLived();
                        break;
                    case "followAvgChildren":
                        value=simulation.getStatsSnapshot().get(i).averageChildren();
                        break;
                    case "followAvgEnergy":
                        value=simulation.getStatsSnapshot().get(i).averageEnergy();
                        break;
                    default:
                        IO.println("ERROR");
                        break;
                }


                series.getData().add(new XYChart.Data<Number,Number>(i, value));


            }

        }
    }

    public XYChart.Series<Number, Number> getSeries() {
        return series;
    }
}
