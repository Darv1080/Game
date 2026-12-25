package com.example.logic;

import com.example.GamePanel;
import com.example.entity.NPC_OldMan;

/**
 * AssetSetter Class
 * Bertugas menempatkan objek atau entitas yang posisinya TETAP (Fixed).
 * Berguna untuk NPC cerita, Boss Room, atau Item Quest khusus.
 */
public class AssetSetter {

    GamePanel gp;

    public AssetSetter(GamePanel gp) {
        this.gp = gp;
    }

    /**
     * Menempatkan Objek (Kunci, Pintu, Chest).
     * SAAT INI KOSONG karena kita menggunakan Random Spawning di GamePanel.
     * Gunakan method ini jika ingin menaruh "Legendary Chest" di koordinat tertentu.
     */
    public void setObject() {
        // gp.obj[0] = new OBJ_Key();
        // gp.obj[0].worldX = 11 * gp.tileSize;
        // gp.obj[0].worldY = 10 * gp.tileSize;
    }

    /**
     * Menempatkan NPC.
     */
    public void setNPC() {
        gp.npc[0] = new NPC_OldMan(gp);
        // Taruh NPC di dekat posisi awal player (10, 10)
        gp.npc[0].x = gp.tileSize * 10; 
        gp.npc[0].y = gp.tileSize * 12; // 2 blok di bawah player
    }

    /**
     * Menempatkan Monster.
     * SAAT INI KOSONG karena Monster di-spawn random di GamePanel.
     */
    public void setMonster() {
        // gp.monster[0] = new Monster_Bear(gp);
        // gp.monster[0].x = ...
    }
}