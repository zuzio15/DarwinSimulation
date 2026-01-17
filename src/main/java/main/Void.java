package main;

public class Void {
    public static void main(String[] args) {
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
