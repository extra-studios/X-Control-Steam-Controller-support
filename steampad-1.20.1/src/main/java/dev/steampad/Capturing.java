package dev.steampad;

/** A screen that sometimes reads the controller itself to set a new binding. */
public interface Capturing {
    /** Called every frame. Returns true while the screen is waiting for a button. */
    boolean capture();
}
