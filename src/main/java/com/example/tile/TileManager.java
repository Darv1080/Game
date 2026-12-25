package com.example.tile;

import com.example.GamePanel;
import java.awt.Graphics2D;
import java.io.FileInputStream;
import java.io.IOException;
import javax.imageio.ImageIO;

/**
 * TileManager Class
 * Bertanggung jawab memanajemen peta (Map), memuat gambar tile,
 * dan menggambar (render) latar belakang dunia game.
 */
public class TileManager {
    
    GamePanel gp;
    public Tile[] tile;
    public int mapTileNum[][]; 

    public TileManager(GamePanel gp) {
        this.gp = gp;
        
        // Siapkan slot untuk 10 jenis tile
        tile = new Tile[10]; 
        
        // Siapkan array 2D untuk peta dunia (50x50)
        mapTileNum = new int[gp.maxWorldCol][gp.maxWorldRow];

        getTileImage();
        loadMap(); // Inisialisasi peta kosong (semua rumput)
    }

    /**
     * Memuat gambar tile dari folder resources.
     * Menggunakan path absolut proyek (User Directory) untuk menghindari error path.
     */
    public void getTileImage() {
        try {
            String projectPath = System.getProperty("user.dir");
            String tilesFolder = projectPath + "/src/main/java/com/example/resources/tiles/";
            
            // --- INDEX 0: RUMPUT ---
            tile[0] = new Tile();
            tile[0].image = ImageIO.read(new FileInputStream(tilesFolder + "grass.png"));
            tile[0].collision = false;

            // --- INDEX 1: TEMBOK ---
            tile[1] = new Tile();
            tile[1].image = ImageIO.read(new FileInputStream(tilesFolder + "wall.png"));
            tile[1].collision = true; // Solid (Tidak bisa ditembus)

            // --- INDEX 2: AIR ---
            tile[2] = new Tile();
            tile[2].image = ImageIO.read(new FileInputStream(tilesFolder + "water.png"));
            tile[2].collision = true; // Solid

            // Tambahkan tile lain di sini jika perlu (Index 3, 4, dst)

        } catch (IOException e) {
            System.err.println("❌ ERROR: Gagal memuat gambar Tile!");
            System.err.println("   Cek folder: src/main/java/com/example/resources/tiles/");
            e.printStackTrace();
        }
    }

    /**
     * Menginisialisasi peta awal.
     * Mengisi seluruh dunia dengan Rumput (0).
     * Peta sesungguhnya nanti akan di-generate ulang oleh GamePanel.generateRandomMap().
     */
    public void loadMap() {
        for(int col = 0; col < gp.maxWorldCol; col++) {
            for(int row = 0; row < gp.maxWorldRow; row++) {
                mapTileNum[col][row] = 0; 
            }
        }
    }

    /**
     * Menggambar peta ke layar.
     * Menggunakan logika "Camera Culling" agar hanya menggambar tile yang terlihat di layar.
     */
    public void draw(Graphics2D g2) {
        int worldCol = 0;
        int worldRow = 0;

        while(worldCol < gp.maxWorldCol && worldRow < gp.maxWorldRow) {
            
            int tileNum = mapTileNum[worldCol][worldRow];

            // 1. Hitung Posisi Asli di Dunia
            int worldX = worldCol * gp.tileSize;
            int worldY = worldRow * gp.tileSize;

            // 2. Hitung Posisi Relatif terhadap Kamera Player
            int screenX = worldX - gp.player.x + gp.player.screenX;
            int screenY = worldY - gp.player.y + gp.player.screenY;

            // 3. Rendering Optimization (Culling)
            // Hanya gambar jika tile berada dalam jangkauan kamera (+ margin 1 tile)
            if(worldX + gp.tileSize > gp.player.x - gp.player.screenX &&
               worldX - gp.tileSize < gp.player.x + gp.player.screenX &&
               worldY + gp.tileSize > gp.player.y - gp.player.screenY &&
               worldY - gp.tileSize < gp.player.y + gp.player.screenY) {
                
                g2.drawImage(tile[tileNum].image, screenX, screenY, gp.tileSize, gp.tileSize, null);
            }
            
            worldCol++;
            if(worldCol == gp.maxWorldCol) {
                worldCol = 0;
                worldRow++;
            }
        }
    }
}