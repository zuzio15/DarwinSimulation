package main;

import main.model.Config;
import main.model.Simulation;
import main.model.WorldMap;

public class Void {
    static void main(String[] args) {

        IO.println("Hello World");
        Config config =new Config();
        WorldMap map=new WorldMap(config.mapHeight(), config.mapWidth(), config);
        Simulation simulation=new Simulation(map,config);
        //testowe odpalenie symulacji
        for(int i=0; i<20;i++){
            simulation.run();
            IO.println(map.toString());
            IO.println("dzien: "+ i);


        }
    }



}
