package com.example;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import com.example.object.OBJ_Key;

/**
 * UI Class
 * Menangani tampilan antarmuka (HUD, Menu, Dialog, Notifikasi).
 * Menggunakan Graphics2D untuk menggambar teks dan bentuk di layar.
 */
public class UI {
    
    GamePanel gp;
    Graphics2D g2;
    
    // Fonts & Images
    Font arial_40, arial_80B; 
    BufferedImage keyImage;
    
    // Notification System
    public boolean messageOn = false;
    public String message = "";
    int messageCounter = 0; 
    
    // Dialog System
    public String currentDialogue = "";
    
    // Menu Navigation
    public int commandNum = 0; 

    public UI(GamePanel gp) {
        this.gp = gp;
        
        // Inisialisasi Font & Gambar di awal untuk performa
        arial_40 = new Font("Arial", Font.PLAIN, 40);
        arial_80B = new Font("Arial", Font.BOLD, 80);
        
        OBJ_Key key = new OBJ_Key();
        keyImage = key.image;
    }

    public void showMessage(String text) {
        message = text;
        messageOn = true;
    }

    public void draw(Graphics2D g2) {
        this.g2 = g2; // Simpan context graphics
        
        g2.setFont(arial_40);
        g2.setColor(Color.white);

        // Routing tampilan berdasarkan Game State
        if(gp.gameState == gp.titleState) {
            drawTitleScreen();
        }
        else if(gp.gameState == gp.playState) {
            drawPlayerStatus();
            drawMessage();
        }
        else if(gp.gameState == gp.dialogState) {
            drawPlayerStatus(); 
            drawDialogScreen();
        }
        else if(gp.gameState == gp.gameOverState) {
            drawEndScreen("GAME OVER", "You were eaten by the bear!");
        }
        else if(gp.gameState == gp.winState) {
            drawEndScreen("VICTORY!", "You escaped with all keys!");
        }
    }

    // --- HUD: STATUS PLAYER ---
    public void drawPlayerStatus() {
        // Icon Kunci
        g2.drawImage(keyImage, gp.tileSize/2, gp.tileSize/2, gp.tileSize, gp.tileSize, null);
        
        // Counter Kunci
        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 40F));
        g2.drawString("x " + gp.currentKeys, 74, 65); 
        
        // Info Sisa Pintu
        g2.setFont(g2.getFont().deriveFont(20F));
        g2.drawString("Doors left: " + gp.countRemainingDoors(), 20, 100);

        drawScoreboard();
    }

    // --- HUD: PESAN SEMENTARA (Pop-up) ---
    public void drawMessage() {
        if(messageOn) {
            g2.setFont(g2.getFont().deriveFont(30F));
            g2.drawString(message, gp.tileSize/2, gp.tileSize * 5);

            // Timer agar pesan hilang setelah 2 detik (120 frames)
            messageCounter++;
            if(messageCounter > 120) { 
                messageCounter = 0;
                messageOn = false;
            }
        }
    }

    // --- SCREEN: MAIN MENU ---
    public void drawTitleScreen() {
        // 1. Background
        g2.setColor(new Color(70, 120, 80)); 
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
        
        // 2. Judul Game
        g2.setFont(arial_80B);
        String text = "Stardew Binus";
        int x = getXforCenteredText(text);
        int y = gp.tileSize * 3;
        
        // Efek Bayangan Teks
        g2.setColor(Color.black);
        g2.drawString(text, x+5, y+5);
        
        // Teks Utama
        g2.setColor(Color.white);
        g2.drawString(text, x, y);
        
        // 3. Ilustrasi Karakter (Ambil dari sprite player)
        x = gp.screenWidth / 2 - (gp.tileSize);
        y += gp.tileSize * 2;
        if (gp.player.walkSheet != null) {
             g2.drawImage(gp.player.walkSheet.getSubimage(0, 0, 72, 72), x, y, gp.tileSize*2, gp.tileSize*2, null);
        }

        // 4. Pilihan Menu
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 40F));
        
        text = "START GAME";
        x = getXforCenteredText(text);
        y += gp.tileSize * 3.5;
        g2.drawString(text, x, y);
        if(commandNum == 0) {
            g2.drawString(">", x-gp.tileSize, y); // Kursor
        }
        
        text = "QUIT";
        x = getXforCenteredText(text);
        y += gp.tileSize;
        g2.drawString(text, x, y);
        if(commandNum == 1) {
            g2.drawString(">", x-gp.tileSize, y); // Kursor
        }
    }

    // --- SCREEN: DIALOG NPC ---
    public void drawDialogScreen() {
        // Buat Window di bagian bawah layar
        int x = gp.tileSize * 2;
        int y = gp.tileSize / 2;
        int width = gp.screenWidth - (gp.tileSize * 4);
        int height = gp.tileSize * 4;
        
        drawSubWindow(x, y, width, height);
        
        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 28F));
        x += gp.tileSize;
        y += gp.tileSize;
        
        // Render teks per baris (mendukung multi-line)
        for(String line : currentDialogue.split("\n")) {
            g2.drawString(line, x, y);
            y += 40;
        }
    }

    // --- SCREEN: WIN / LOSE ---
    public void drawEndScreen(String title, String subtitle) {
        // Gelapkan layar (overlay hitam transparan)
        g2.setColor(new Color(0, 0, 0, 150));
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

        int x;
        int y;
        String text;
        g2.setColor(Color.white);

        // Judul Utama
        g2.setFont(arial_80B);
        text = title;
        x = getXforCenteredText(text);
        y = gp.screenHeight / 2 - (gp.tileSize * 2);
        g2.drawString(text, x, y);

        // Sub-judul
        g2.setFont(arial_40);
        text = subtitle;
        x = getXforCenteredText(text);
        y = gp.screenHeight / 2 + (gp.tileSize);
        g2.drawString(text, x, y);
        
        // Instruksi
        g2.setFont(g2.getFont().deriveFont(20F));
        text = "Press 'R' to Restart";
        x = getXforCenteredText(text);
        y = gp.screenHeight / 2 + (gp.tileSize * 3);
        g2.drawString(text, x, y);
    }

    // Helper: Gambar kotak dialog dengan border rounded
    public void drawSubWindow(int x, int y, int width, int height) {
        Color c = new Color(0, 0, 0, 210); // Background Hitam Transparan
        g2.setColor(c);
        g2.fillRoundRect(x, y, width, height, 35, 35);
        
        c = new Color(255, 255, 255); // Border Putih
        g2.setColor(c);
        g2.setStroke(new BasicStroke(5));
        g2.drawRoundRect(x+5, y+5, width-10, height-10, 25, 25);
    }

    // Helper: Hitung koordinat X agar teks rata tengah
    public int getXforCenteredText(String text) {
        int length = (int)g2.getFontMetrics().getStringBounds(text, g2).getWidth();
        int x = gp.screenWidth/2 - length/2;
        return x;
    }

    public void drawScoreboard() {
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 20F));
        g2.setColor(Color.white);

        String textWin = "Wins: " + gp.historyM.totalWins;
        String textLose = "Loses: " + gp.historyM.totalLoses;

        // Hitung Lebar Teks agar bisa Rata Kanan
        int lengthWin = (int)g2.getFontMetrics().getStringBounds(textWin, g2).getWidth();
        int lengthLose = (int)g2.getFontMetrics().getStringBounds(textLose, g2).getWidth();

        // Koordinat X (Lebar Layar - Lebar Teks - Padding)
        int xWin = gp.screenWidth - lengthWin - 20;
        int xLose = gp.screenWidth - lengthLose - 20;

        // Gambar Teks (Y agak ke bawah dikit)
        g2.drawString(textWin, xWin, 40);
        g2.drawString(textLose, xLose, 70);
    }
}