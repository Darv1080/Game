package com.example.entity;

import com.example.GamePanel;
import java.awt.Rectangle;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.FileInputStream;
import java.io.IOException;
import javax.imageio.ImageIO;

/**
 * Monster_Bear Class
 * Musuh utama yang mengejar pemain.
 * Menggunakan algoritma "Axis-Independent Sliding" untuk navigasi rintangan.
 */
public class Monster_Bear extends Entity {

    public Monster_Bear(GamePanel gp) {
        this.gp = gp; 
        
        type = TYPE_MONSTER;
        name = "Bear";
        speed = 2; // Kecepatan monster (sedikit lebih lambat dari player)
        
        // Hitbox
        solidArea = new Rectangle(8, 16, 32, 32);
        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;

        getImage();
    }

    public void getImage() {
        try {
            String projectPath = System.getProperty("user.dir");
            String path = projectPath + "/src/main/java/com/example/resources/monsters/bear_walk.png";
            walkSheet = ImageIO.read(new FileInputStream(path));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void update() {
        // --- LOGIKA AI PENGEJAR (CHASING) ---
        
        int xDist = gp.player.x - this.x;
        int yDist = gp.player.y - this.y;
        String nextDirection = "down"; 

        // 1. Tentukan Prioritas Sumbu (Kejar sumbu yang lebih jauh)
        if (Math.abs(xDist) > Math.abs(yDist)) { 
            if (xDist > 0) nextDirection = "right";
            else nextDirection = "left";
        } else { 
            if (yDist > 0) nextDirection = "down";
            else nextDirection = "up";
        }

        this.direction = nextDirection;

        // 2. Cek Tabrakan
        collisionOn = false;
        gp.cChecker.checkTile(this);
        gp.cChecker.checkObject(this, false);

        // 3. JIKA JALAN AMAN -> MAJU
        if (!collisionOn) {
            switch(direction) {
                case "up": y -= speed; break;
                case "down": y += speed; break;
                case "left": x -= speed; break;
                case "right": x += speed; break;
            }
        } 
        // 4. JIKA NABRAK -> SLIDING (GESER KE ARAH LAIN)
        // Ini mencegah monster 'bodoh' yang diam saat nabrak tembok
        else {
            if (direction.equals("up") || direction.equals("down")) {
                // Jika mentok vertikal, coba geser horizontal
                if (xDist > 0) { 
                    direction = "right"; 
                    checkCollisionAndMove();
                } else { 
                    direction = "left";
                    checkCollisionAndMove();
                }
            }
            else if (direction.equals("left") || direction.equals("right")) {
                // Jika mentok horizontal, coba geser vertikal
                if (yDist > 0) { 
                    direction = "down";
                    checkCollisionAndMove();
                } else { 
                    direction = "up";
                    checkCollisionAndMove();
                }
            }
        }
        
        // Animasi (Sprite Looping)
        spriteCounter++;
        if(spriteCounter > 10) {
            spriteNum++;
            if(spriteNum >= 4) spriteNum = 0;
            spriteCounter = 0;
        }
    }

    // Helper untuk Sliding Move
    private void checkCollisionAndMove() {
        collisionOn = false;
        gp.cChecker.checkTile(this);
        if(!collisionOn) {
            switch(direction) {
                case "up": y -= speed; break;
                case "down": y += speed; break;
                case "left": x -= speed; break;
                case "right": x += speed; break;
            }
        }
    }

    @Override
    public void draw(Graphics2D g2) {
        // Logika Draw Monster mengikuti posisi relatif kamera Player
        int screenX = x - gp.player.x + gp.player.screenX;
        int screenY = y - gp.player.y + gp.player.screenY;

        // Culling (Hanya gambar jika terlihat di layar)
        if(x + gp.tileSize > gp.player.x - gp.player.screenX &&
           x - gp.tileSize < gp.player.x + gp.player.screenX &&
           y + gp.tileSize > gp.player.y - gp.player.screenY &&
           y - gp.tileSize < gp.player.y + gp.player.screenY) {

            int row = 0;
            switch(direction) {
                case "down": row = 0; break;
                case "left": row = 1; break;
                case "right": row = 2; break;
                case "up": row = 3; break;
            }
            
            if(walkSheet != null) {
                int frameSize = 16; // Asumsi ukuran frame
                BufferedImage image = walkSheet.getSubimage(spriteNum * frameSize, row * frameSize, frameSize, frameSize);
                g2.drawImage(image, screenX, screenY, gp.tileSize, gp.tileSize, null);
            }
        }
    }
}