#  Darwin World – Evolution Simulation

Darwin World is a JavaFX-based simulation of an evolving ecosystem inspired by evolutionary biology and genetic algorithms.  
Instead of controlling a player, the user observes a dynamic world in which animals move, eat, reproduce, mutate, and evolve over time.

The project was developed as part of the Object Oriented Programming course in and carried out by two-person teams.

<img width="1288" height="983" alt="simulationScreenshot2" src="https://github.com/user-attachments/assets/cdec5de3-af85-468b-ad32-c0a96e823492" />

---

##  Simulation start

All simulation parameters can be adjusted at startup using a configuration panel, allowing the user to customize the world settings and choose the simulation variant before launching the simulation.

<p align="center">
  <img src="https://github.com/user-attachments/assets/4f195942-9cfe-4f33-8063-52447cf4408e" width="498"/>
</p>
---

##  World Overview

The simulated world is a rectangular grid divided into square tiles representing:

- **Steppes** – areas with slower plant growth
- **Jungle** – preferred areas where plants grow more frequently

Plants appear daily at random positions, with a higher probability inside preferred regions.  
Animals roam the map in search of food, lose energy every day, and die if their energy reaches zero.

---

##  Animals and Genetics

Each animal is defined by:

- Position (`x`, `y`)
- Energy level
- Facing direction (8 possible directions)
- Genome – a cyclic sequence of genes (`0–7`) determining rotation and movement

Each day an animal:
1. Rotates according to the active gene
2. Moves one tile in the resulting direction
3. Activates the next gene cyclically

### Reproduction

- Requires sufficient energy from both parents
- Parents transfer part of their energy to the offspring
- The offspring’s genome is created by energy-weighted crossover
- A random number of mutations may occur

---

##  Plants

- Plants grow every day if free space is available
- Growth follows the Pareto principle:
    - ~80% chance to grow in preferred areas (jungle)
    - ~20% elsewhere
- Animals gain energy by eating plants when entering their tile

---

##  Daily Simulation Cycle

Each simulation day consists of:

1. Removing dead animals
2. Rotating and moving all animals
3. Consuming plants
4. Reproduction of well-fed animals on the same tile
5. Growing new plants

---

## Project Variant:  🔥 Fires

This implementation includes **Variant D – Fires**:

- Animals may accidentally start fires while eating plants
- Fires spread daily to adjacent tiles containing plants
- Burning plants disappear after several days
- Animals standing on burning tiles catch fire and lose additional energy for a fixed duration

---

##  Statistics Tracked

The simulation continuously tracks and displays:

- Total number of animals
- Total number of plants
- Number of free tiles
- Most common genotypes
- Average energy of living animals
- Average lifespan of dead animals
- Average number of children per living animal

<img width="1297" height="989" alt="simulationScreenshot1" src="https://github.com/user-attachments/assets/342d7f0b-6b5e-4f39-b771-4babb2949df0" />

---

##  Implemented Extensions 

- Energy visualization for animals (live color-based indicators)
- Saving and loading simulation configurations with a preset list
- Detailed statistics view for a selected animal
- Visual highlighting of dominant genotypes and preferred plant areas
- Exporting daily statistics to CSV files
- Live chart visualization of selected statistics
- Automatic map scaling based on world size
- **Custom extension – Graphic Settings**

###  Custom Extension: Graphic Settings

- User-defined map colors
- Light mode and dark mode
- Settings persist between sessions
- Separate saved preferences for light and dark themes

---

##  User Interface

- Built with **JavaFX**
- Simulation can be paused and resumed at any time
- Parameters are configurable via the UI with safe value ranges

---

##  Running the Application

To start the program, run the `main` method in the class:

```java
Run
