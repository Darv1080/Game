package com.example.object;

import com.example.GamePanel;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

/**
 * SuperObject Class
 * Kelas induk (Parent Class) untuk semua objek dalam game (Kunci, Pintu, Peti, dll).
 * Menangani properti dasar seperti gambar, posisi, hitbox, dan logika rendering kamera.
 */
public class SuperObject {
    
    public BufferedImage image;
    public String name;
    public boolean collision = false; // Default false (bisa dilewati)
    public int worldX, worldY;
    
    // Hitbox Solid Area (Untuk deteksi tabrakan)
    // Default ukuran 48x48 (Satu ubin penuh)
    public Rectangle solidArea = new Rectangle(0, 0, 48, 48); 
    public int solidAreaDefaultX = 0;
    public int solidAreaDefaultY = 0;

    /**
     * Menggambar objek ke layar dengan memperhitungkan posisi kamera Player.
     */
    public void draw(Graphics2D g2, GamePanel gp) {
        
        // Konversi Koordinat Dunia (World) ke Koordinat Layar (Screen)
        int screenX = worldX - gp.player.x + gp.player.screenX;
        int screenY = worldY - gp.player.y + gp.player.screenY;

        // Culling / Optimization:
        // Hanya gambar objek jika berada di dalam area pandang kamera (+ margin 1 tile)
        if(worldX + gp.tileSize > gp.player.x - gp.player.screenX &&
           worldX - gp.tileSize < gp.player.x + gp.player.screenX &&
           worldY + gp.tileSize > gp.player.y - gp.player.screenY &&
           worldY - gp.tileSize < gp.player.y + gp.player.screenY) {
            
            g2.drawImage(image, screenX, screenY, gp.tileSize, gp.tileSize, null);
        }
    }
}