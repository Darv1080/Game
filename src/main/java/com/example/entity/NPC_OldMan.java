package com.example.entity;

import com.example.GamePanel;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Random;
import javax.imageio.ImageIO;

public class NPC_OldMan extends Entity {

    public NPC_OldMan(GamePanel gp) {
        this.gp = gp;
        
        type = TYPE_NPC;
        direction = "down";
        speed = 1; // NPC jalan santai
        
        solidArea = new Rectangle(8, 16, 32, 32);
        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;

        getImage();
        setDialogue();
    }

    public void getImage() {
        try {
            String projectPath = System.getProperty("user.dir");
            String path = projectPath + "/src/main/java/com/example/resources/npc/";
            
            walkSheet = ImageIO.read(new FileInputStream(path + "oldman_walk.png"));
            idleSheet = ImageIO.read(new FileInputStream(path + "oldman_idle.png")); 

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void setDialogue() {
        dialogues[0] = "Halo, petualang muda.";
        dialogues[1] = "Desa ini sudah lama ditinggalkan.";
        dialogues[2] = "Hati-hati dengan beruang di hutan!";
        dialogues[3] = "Kumpulkan 10 kunci untuk kabur.";
        dialogues[4] = "Semoga beruntung!";
    }

    public void setAction() {
        actionLockCounter++;
        
        // Ganti arah setiap 2 detik (120 frame)
        if(actionLockCounter == 120) {
            Random random = new Random();
            int i = random.nextInt(100) + 1; // Random 1-100

            if(i <= 25) direction = "up";
            else if(i <= 50) direction = "down";
            else if(i <= 75) direction = "left";
            else direction = "right";
            
            actionLockCounter = 0;
        }
    }

    @Override
    public void update() {
        setAction();
        
        collisionOn = false;
        gp.cChecker.checkTile(this);
        gp.cChecker.checkObject(this, false);
        // gp.cChecker.checkPlayer(this); // Opsional: Agar NPC tidak tembus player

        if(!collisionOn) {
            switch(direction) {
                case "up":    y -= speed; break;
                case "down":  y += speed; break;
                case "left":  x -= speed; break;
                case "right": x += speed; break;
            }
        }

        spriteCounter++;
        if(spriteCounter > 12) {
            spriteNum++;
            if(spriteNum >= 4) spriteNum = 0;
            spriteCounter = 0;
        }
    }
    
    @Override
    public void draw(Graphics2D g2) {
        // Logika draw relatif kamera (Sama seperti Monster)
        int screenX = x - gp.player.x + gp.player.screenX;
        int screenY = y - gp.player.y + gp.player.screenY;

        if(x + gp.tileSize > gp.player.x - gp.player.screenX &&
           x - gp.tileSize < gp.player.x + gp.player.screenX &&
           y + gp.tileSize > gp.player.y - gp.player.screenY &&
           y - gp.tileSize < gp.player.y + gp.player.screenY) {

            int row = 0;
            switch(direction) {
                case "down":  row = 0; break;
                case "left":  row = 1; break;
                case "right": row = 2; break;
                case "up":    row = 3; break;
            }
            
            if(walkSheet != null) {
                int frameSize = 72; 
                BufferedImage image = walkSheet.getSubimage(spriteNum * frameSize, row * frameSize, frameSize, frameSize);
                g2.drawImage(image, screenX, screenY, gp.tileSize, gp.tileSize, null);
            }
        }
    }
}