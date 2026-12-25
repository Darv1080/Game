package com.example.entity;

import com.example.GamePanel;
import com.example.KeyHandler;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.FileInputStream;
import java.io.IOException;
import javax.imageio.ImageIO;

/**
 * Player Class
 * Mengontrol karakter utama, input keyboard, interaksi objek, dan kamera.
 */
public class Player extends Entity {

    KeyHandler keyH;
    public final int screenX;
    public final int screenY;
    public int hasKey = 0;

    public Player(GamePanel gp, KeyHandler keyH) {
        this.gp = gp;
        this.keyH = keyH;

        // Posisi Player selalu di Tengah Layar (Camera Center)
        screenX = gp.screenWidth / 2 - (gp.tileSize / 2);
        screenY = gp.screenHeight / 2 - (gp.tileSize / 2);
        
        // Setup Hitbox (Lebih kecil dari tile agar bisa lewat celah sempit)
        solidArea = new Rectangle(8, 16, 32, 32); 
        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;
        
        setDefaultValues();
        getPlayerImage();
    }

    public void setDefaultValues() {
        // Spawn di koordinat aman (misal 10, 10)
        x = gp.tileSize * 10; 
        y = gp.tileSize * 10;
        speed = 4;
        direction = "down";
    }
    
    public void getPlayerImage() {
        try {
            String projectPath = System.getProperty("user.dir");
            String path = projectPath + "/src/main/java/com/example/resources/player/";

            idleSheet = ImageIO.read(new FileInputStream(path + "player_idle.png"));
            walkSheet = ImageIO.read(new FileInputStream(path + "player_walk.png"));
            
        } catch (IOException e) {
            System.err.println("Error Loading Player Image: " + e.getMessage());
        }
    }

    @Override
    public void update() {
        isWalking = false; 

        // 1. CEK INPUT KEYBOARD
        if (keyH.upPressed || keyH.downPressed || keyH.leftPressed || keyH.rightPressed) {
            
            isWalking = true; 

            // Tentukan arah (tapi jangan gerak dulu)
            if (keyH.upPressed) direction = "up";
            else if (keyH.downPressed) direction = "down";
            else if (keyH.leftPressed) direction = "left";
            else if (keyH.rightPressed) direction = "right";

            // 2. CEK KOLISI (Collision Detection)
            collisionOn = false; 
            gp.cChecker.checkTile(this); // Cek Tembok

            // Cek Interaksi Objek
            int objIndex = gp.cChecker.checkObject(this, true);
            pickUpObject(objIndex);

            // Cek Interaksi NPC
            int npcIndex = gp.cChecker.checkEntity(this, gp.npc);
            interactNPC(npcIndex);

            // Cek Tabrakan Monster
            int monsterIndex = gp.cChecker.checkEntity(this, gp.monster);
            contactMonster(monsterIndex);

            // 3. GERAKAN (Movement)
            // Hanya gerak jika tidak ada tabrakan
            if (!collisionOn) {
                switch(direction) {
                    case "up":    y -= speed; break;
                    case "down":  y += speed; break;
                    case "left":  x -= speed; break;
                    case "right": x += speed; break;
                }
            }
        }

        // 4. ANIMASI SPRITE
        spriteCounter++;
        if(spriteCounter > 10) { // Ganti frame setiap 10 tick
            spriteNum++;
            if(spriteNum >= 4) spriteNum = 0; // Reset ke frame awal (asumsi 4 frame)
            spriteCounter = 0; 
        }
    }

    public void pickUpObject(int i) {
        if(i != 999) {
            String objectName = gp.obj[i].name;

            switch(objectName) {
                case "Key":
                    gp.obj[i] = null;
                    hasKey++;
                    gp.playSE(1);
                    gp.ui.showMessage("You got a key!");
                    break;
                case "Door":
                    if(hasKey > 0) {
                        gp.obj[i] = null;
                        hasKey--;
                        gp.playSE(2); // Suara pintu
                        gp.ui.showMessage("Door opened!");
                    } else {
                        gp.ui.showMessage("You need a key!");
                    }
                    break;
            }
        }
    }

    public void interactNPC(int i) {
        if(i != 999) {
            if(gp.keyH.enterPressed) {
                gp.gameState = gp.dialogState;
                gp.npc[i].speak(); 
                gp.keyH.enterPressed = false;
            }
        }
    }

    public void contactMonster(int i) {
        if(i != 999) {
            // Logika game over ditangani di GamePanel untuk mencegah glitch suara berulang
            // System.out.println("Hit Monster!"); 
        }
    }

    @Override
    public void draw(Graphics2D g2) {
        BufferedImage sheet = isWalking ? walkSheet : idleSheet;
        if (sheet == null) return;
        
        int frameSize = 72; // Ukuran per-tile di spritesheet
        int row = 0;
        
        // Mapping arah ke baris spritesheet
        switch(direction) {
            case "down":  row = 0; break;
            case "left":  row = 1; break;
            case "right": row = 2; break;
            case "up":    row = 3; break;
        }

        // Crop gambar
        BufferedImage image = sheet.getSubimage(spriteNum * frameSize, row * frameSize, frameSize, frameSize);
        
        // Gambar di tengah layar (screenX, screenY)
        g2.drawImage(image, screenX, screenY, gp.tileSize, gp.tileSize, null);
    }
}