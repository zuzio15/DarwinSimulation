package main.view.sprites;

import javafx.scene.image.Image;

import java.util.HashMap;

public class SpriteKit {

    private final HashMap<SpriteKey, Image> sprites = new HashMap<>();

    public SpriteKit() {
        sprites.put(SpriteKey.ANIMAL, load("sprites/animal.png"));
        sprites.put(SpriteKey.GRASS, load("sprites/grass.png"));
        sprites.put(SpriteKey.FIRE, load("sprites/fire.png"));
        sprites.put(SpriteKey.DOMINANT_OVERLAY, load("sprites/dominant_overlay.png"));
        sprites.put(SpriteKey.SELECTED_OUTLINE, load("sprites/selected_outline.png"));
        sprites.put(SpriteKey.HEALTH_BAR, load("sprites/healthbar_full.png"));
        sprites.put(SpriteKey.HEALTH_BAR_EMPTY, load("sprites/healthbar_empty.png"));
    }

    private Image load(String path) {
        return new Image(path);
    }

    public Image pick(SpriteKey key) {
        return sprites.get(key);
    }
}
