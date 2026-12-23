package de.walli.essentials;

/** Ein gespeicherter Wegpunkt (wird in der Config abgelegt). */
public class Waypoint {
    public String name = "Wegpunkt";
    public String world = "";
    public String dimension = "minecraft:overworld";
    public int x, y, z;
    public int color = 0xFFFFC83D;
    public boolean visible = true;
    public boolean death = false;
}
