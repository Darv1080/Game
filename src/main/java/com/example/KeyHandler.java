package com.example;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

/**
 * KeyHandler Class
 * Bertugas menangani semua input keyboard dari pengguna.
 * Logika input dipisahkan berdasarkan Game State (Menu, Play, Dialog, GameOver).
 */
public class KeyHandler implements KeyListener {
    
    GamePanel gp;
    
    // Movement Flags
    public boolean upPressed, downPressed, leftPressed, rightPressed, enterPressed;

    public KeyHandler(GamePanel gp) {
        this.gp = gp;
    }

    @Override
    public void keyTyped(KeyEvent e) {
        // Tidak digunakan dalam game ini
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();

        // --------------------------
        // STATE: TITLE (MENU AWAL)
        // --------------------------
        if(gp.gameState == gp.titleState) {
            
            // Navigasi Menu (Naik/Turun)
            if(code == KeyEvent.VK_W) {
                gp.ui.commandNum--;
                if(gp.ui.commandNum < 0) {
                    gp.ui.commandNum = 1; // Wrap around ke bawah
                }
            }
            if(code == KeyEvent.VK_S) {
                gp.ui.commandNum++;
                if(gp.ui.commandNum > 1) {
                    gp.ui.commandNum = 0; // Wrap around ke atas
                }
            }
            
            // Eksekusi Pilihan
            if(code == KeyEvent.VK_ENTER) {
                if(gp.ui.commandNum == 0) {
                    gp.gameState = gp.playState; // START GAME
                }
                if(gp.ui.commandNum == 1) {
                    System.exit(0); // QUIT GAME
                }
            }
        }

        // --------------------------
        // STATE: PLAY (GAMEPLAY)
        // --------------------------
        else if(gp.gameState == gp.playState) {
            if(code == KeyEvent.VK_W) upPressed = true;
            if(code == KeyEvent.VK_S) downPressed = true;
            if(code == KeyEvent.VK_A) leftPressed = true;
            if(code == KeyEvent.VK_D) rightPressed = true;
            if(code == KeyEvent.VK_ENTER) enterPressed = true; 

            // Debug: Cek Koordinat (Opsional, bisa dihapus saat rilis)
            if (code == KeyEvent.VK_T) {
                System.out.println("Posisi Player: " + gp.player.x/gp.tileSize + ", " + gp.player.y/gp.tileSize);
            }
        }
        
        // --------------------------
        // STATE: DIALOG (NPC)
        // --------------------------
        else if(gp.gameState == gp.dialogState) {
            if(code == KeyEvent.VK_ENTER) {
                gp.gameState = gp.playState; // Tutup dialog, kembali main
            }
        }

        // --------------------------
        // STATE: GAME OVER / WIN
        // --------------------------
        else if (gp.gameState == gp.gameOverState || gp.gameState == gp.winState) {
            if (code == KeyEvent.VK_R) {
                gp.setupGame(); // Restart Game
            }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();

        if (code == KeyEvent.VK_W) upPressed = false;
        if (code == KeyEvent.VK_S) downPressed = false;
        if (code == KeyEvent.VK_A) leftPressed = false;
        if (code == KeyEvent.VK_D) rightPressed = false;
        if (code == KeyEvent.VK_ENTER) enterPressed = false;
    }
}