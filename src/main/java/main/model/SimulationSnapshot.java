package main.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

public record SimulationSnapshot(int day, List<Animal> animals, HashMap<Vector2d,Animal> strongestAnimals ,List<Vector2d> grasses, List<Vector2d> fires) {

}
