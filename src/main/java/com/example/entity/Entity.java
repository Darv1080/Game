package com.example.entity;

import com.example.GamePanel;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

/**
 * Entity Class (Abstract)
 * Kelas induk untuk semua makhluk hidup (Player, NPC, Monster).
 * Menyimpan properti dasar seperti posisi, kecepatan, gambar, dan hitbox.
 */
public abstract class Entity {

    public GamePanel gp;
    
    // --- POSITION & STATS ---
    public int x, y;
    public int speed;
    public String name;
    
    // --- TYPE CONSTANTS ---
    public int type; 
    public static final int TYPE_PLAYER = 0;
    public static final int TYPE_NPC = 1;
    public static final int TYPE_MONSTER = 2;

    // --- SPRITES & ANIMATION ---
    public BufferedImage idleSheet, walkSheet;
    public String direction = "down"; // Arah hadap default
    public int spriteCounter = 0;
    public int spriteNum = 0; // Frame animasi saat ini
    public boolean isWalking = false;

    // --- COLLISION (HITBOX) ---
    public Rectangle solidArea = new Rectangle(0, 0, 48, 48); // Area default
    public int solidAreaDefaultX, solidAreaDefaultY;
    public boolean collisionOn = false;

    // --- AI & DIALOGUE ---
    public int actionLockCounter = 0; // Timer untuk jeda aksi AI
    String dialogues[] = new String[20];
    int dialogueIndex = 0;

    // Abstract Methods (Wajib diisi oleh anak class)
    public abstract void update();
    public abstract void draw(Graphics2D g2);

    /**
     * Mengatur logika percakapan.
     * Mengirim teks ke UI dan memutar arah NPC menghadap Player.
     */
    public void speak() {
        // 1. Kirim teks ke UI
        if(dialogues[dialogueIndex] == null) {
            dialogueIndex = 0; // Reset ke kalimat awal jika habis
        }
        gp.ui.currentDialogue = dialogues[dialogueIndex];
        dialogueIndex++;

        // 2. Face Player (Menghadap lawan bicara)
        switch(gp.player.direction) {
            case "up":    direction = "down"; break;
            case "down":  direction = "up"; break;
            case "left":  direction = "right"; break;
            case "right": direction = "left"; break;
        }
    }
}