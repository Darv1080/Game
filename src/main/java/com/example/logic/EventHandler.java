package com.example.logic;

import com.example.GamePanel;
import java.awt.Rectangle;

/**
 * EventHandler Class
 * Menangani interaksi "Invisible Trigger" di peta.
 * Contoh: Jebakan, Teleport, Area Healing, atau Cutscene.
 */
public class EventHandler {
    
    GamePanel gp;
    Rectangle eventRect;
    int eventRectDefaultX, eventRectDefaultY;

    public EventHandler(GamePanel gp) {
        this.gp = gp;

        // Membuat sensor kecil (2x2 pixel) di tengah tile
        // Agar event hanya aktif jika player benar-benar menginjak tengah ubin
        eventRect = new Rectangle();
        eventRect.x = 23;
        eventRect.y = 23;
        eventRect.width = 2;
        eventRect.height = 2;
        eventRectDefaultX = eventRect.x;
        eventRectDefaultY = eventRect.y;
    }

    public void checkEvent() {
        // Cek apakah player menginjak tile tertentu
        // Parameter: hit(kolom, baris, arah_hadap)
        
        // CONTOH 1: Jebakan (Pit) di koordinat 20, 20
        if(hit(20, 20, "any")) {
            damagePit();
        }

        // CONTOH 2: Teleporter di koordinat 15, 15
        if(hit(15, 15, "any")) {
            teleport();
        }
        
        // CONTOH 3: Healing Pool (Mata Air) di koordinat 12, 12
        // if(hit(12, 12, "any")) { healingPool(); }
    }

    /**
     * Mengecek apakah hitbox player bersentuhan dengan eventRect di peta.
     */
    public boolean hit(int col, int row, String reqDirection) {
        boolean hit = false;

        // 1. Ambil posisi dunia player
        gp.player.solidArea.x = gp.player.x + gp.player.solidArea.x;
        gp.player.solidArea.y = gp.player.y + gp.player.solidArea.y;

        // 2. Ambil posisi dunia event
        eventRect.x = col * gp.tileSize + eventRect.x;
        eventRect.y = row * gp.tileSize + eventRect.y;

        // 3. Cek Intersect (Tabrakan)
        if(gp.player.solidArea.intersects(eventRect)) {
            if(gp.player.direction.contentEquals(reqDirection) || reqDirection.contentEquals("any")) {
                hit = true;
            }
        }

        // 4. Reset Posisi Hitbox (Wajib agar tidak bug fisik)
        gp.player.solidArea.x = gp.player.solidAreaDefaultX;
        gp.player.solidArea.y = gp.player.solidAreaDefaultY;
        eventRect.x = eventRectDefaultX;
        eventRect.y = eventRectDefaultY;

        return hit;
    }

    // --- EVENT ACTIONS ---

    public void damagePit() {
        // Ubah state ke Dialog agar player berhenti sejenak
        gp.gameState = gp.dialogState;
        gp.ui.currentDialogue = "You fell into a pit!";
        
        // Geser player sedikit agar tidak terkena event berulang-ulang (loop)
        gp.player.y += gp.tileSize; 
        
        // Opsional: Kurangi nyawa
        // gp.player.life -= 1; 
    }

    public void teleport() {
        gp.gameState = gp.dialogState;
        gp.ui.currentDialogue = "Teleporting to mysterious place!";
        
        // Pindahkan player ke koordinat aman
        gp.player.x = gp.tileSize * 30; 
        gp.player.y = gp.tileSize * 30;
    }
}