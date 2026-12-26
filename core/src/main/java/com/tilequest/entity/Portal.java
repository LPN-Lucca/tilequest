package com.tilequest.entity;

import com.tilequest.world.World;

/** Un passage vers une autre carte : le héros voyage dès qu'il le touche. */
public class Portal extends Entity {

    // Destination
    private final String targetMap;
    private final String targetSpawn;

    /** Crée un portail vers un point d'apparition d'une autre carte. */
    public Portal(String type, String sprite, float x, float y, float width, float height, String targetMap,
                  String targetSpawn) {
        super(type, sprite, x, y, width, height);
        if (targetMap == null || targetSpawn == null) {
            throw new IllegalArgumentException("Un portail a besoin d'une carte et d'un point d'apparition");
        }
        this.targetMap = targetMap;
        this.targetSpawn = targetSpawn;
    }

    /** Demande à la partie de changer de carte. */
    @Override
    public void onTouchHero(World world) {
        world.requestTravel(targetMap, targetSpawn);
    }
}
