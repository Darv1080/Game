package com.example.tile;

import java.awt.image.BufferedImage;

/**
 * Tile Class
 * Merepresentasikan satu jenis ubin di dalam game (misal: Rumput, Tembok, Air).
 * Menyimpan gambar dan status collision (bisa ditabrak atau tidak).
 */
public class Tile {
    public BufferedImage image;
    public boolean collision = false; // Default false (bisa dilewati)
}