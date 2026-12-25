package com.example;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.Random;
import javax.swing.JPanel;

// Import Logic Modules
import com.example.logic.AssetSetter;
import com.example.logic.CollisionChecker;
import com.example.logic.EventHandler;
import com.example.logic.HistoryManager;
import com.example.tile.TileManager;

// Import Entities & Objects
import com.example.entity.Entity;
import com.example.entity.Monster_Bear; // Import spesifik agar kode rapi
import com.example.entity.Player;
import com.example.object.OBJ_Door;
import com.example.object.OBJ_Key;
import com.example.object.SuperObject;

/**
 * GamePanel Class
 * Berfungsi sebagai "Engine" utama game. 
 * Mengatur Game Loop, Rendering, Update Logika, dan Manajemen State.
 */
public class GamePanel extends JPanel implements Runnable {

    // --- SCREEN SETTINGS ---
    final int originalTileSize = 16; // Ukuran asli sprite (16x16 pixel)
    final int scale = 3; // Skala pembesaran untuk monitor modern

    public final int tileSize = originalTileSize * scale; // Hasil: 48x48 pixel
    public final int maxScreenCol = 16;
    public final int maxScreenRow = 12;

    // Resolusi Layar: 768 x 576 pixels
    public final int screenWidth = tileSize * maxScreenCol;
    public final int screenHeight = tileSize * maxScreenRow;

    // --- WORLD SETTINGS (Peta Luas) ---
    public final int maxWorldCol = 50; 
    public final int maxWorldRow = 50;
    public final int worldWidth = tileSize * maxWorldCol;
    public final int worldHeight = tileSize * maxWorldRow;
    
    // --- GAME STATE MANAGEMENT ---
    public int gameState;
    public final int titleState = 0;
    public final int playState = 1;
    public final int dialogState = 2;
    public final int gameOverState = 3;
    public final int winState = 4; 

    // --- SYSTEM COMPONENTS ---
    public TileManager tileM = new TileManager(this);
    public CollisionChecker cChecker = new CollisionChecker(this);
    public EventHandler eHandler = new EventHandler(this);
    public AssetSetter aSetter = new AssetSetter(this);
    public KeyHandler keyH = new KeyHandler(this);
    public UI ui = new UI(this);
    public Sound music = new Sound();
    public Sound se = new Sound();
    public HistoryManager historyM = new HistoryManager();
    boolean dataSaved = false;
    Thread gameThread; 

    // --- ENTITIES & OBJECTS ---
    public Player player = new Player(this, keyH);
    public SuperObject obj[] = new SuperObject[50]; // Kapasitas objek (Key/Door)
    public Entity npc[] = new Entity[10];           // Kapasitas NPC
    public Entity monster[] = new Entity[20];       // Kapasitas Monster

    // --- GAMEPLAY VARIABLES ---
    public int currentKeys = 0; 
    public int initialDoorCount = 10; 

    public GamePanel() {
        this.setPreferredSize(new Dimension(screenWidth, screenHeight));
        this.setBackground(Color.BLACK);
        this.setDoubleBuffered(true); // Optimasi rendering grafik
        this.addKeyListener(keyH);
        this.setFocusable(true); 
    }

    /**
     * setupGame
     * Dipanggil saat game pertama kali dijalankan atau saat Restart.
     * Mereset posisi player, generate map baru, dan spawn objek.
     */
    public void setupGame() {
        gameState = titleState; 
        
        // 1. Procedural Map Generation
        generateRandomMap();

        // 2. Reset Player & Inventory
        player.setDefaultValues(); 
        currentKeys = 0;
        dataSaved = false;
        
        // 3. Bersihkan Memory Lama
        for(int i = 0; i < obj.length; i++) obj[i] = null;
        for(int i = 0; i < monster.length; i++) monster[i] = null;

        // 4. Spawn Elements
        spawnRandomObjects();
        spawnEnemy();
        aSetter.setNPC();  

        // 5. Start Music
        playMusic(0);
        historyM.loadAndShowHistory();
    }

    /**
     * Generate Random Map
     * Algoritma sederhana untuk membuat tembok acak (Random Noise).
     * Mencegah tembok muncul di area spawn player (Safe Zone).
     */
    public void generateRandomMap() {
        int wallChance = 5; // Probabilitas muncul tembok (5%)

        for(int col = 0; col < maxWorldCol; col++) {
            for(int row = 0; row < maxWorldRow; row++) {
                
                // Reset ke Rumput
                tileM.mapTileNum[col][row] = 0; 

                // Border Map (Tembok Keliling)
                if(col == 0 || col == maxWorldCol - 1 || row == 0 || row == maxWorldRow - 1) {
                    tileM.mapTileNum[col][row] = 1; 
                    continue;
                }

                // Safe Zone (Area Tengah Aman untuk Spawn)
                if(Math.abs(col - 25) < 3 && Math.abs(row - 25) < 3) {
                    continue;
                }

                // Random Wall Generation
                int roll = new Random().nextInt(100) + 1; 
                if(roll <= wallChance) {
                    tileM.mapTileNum[col][row] = 1; 
                }
            }
        }
    }

    public void spawnRandomObjects() {
        // Spawn 10 Pintu
        for (int i = 0; i < initialDoorCount; i++) {
            placeObjectRandomly(new OBJ_Door(), i);
        }
        // Spawn 10 Kunci (Offset index +10 agar tidak menimpa pintu)
        for (int i = 0; i < 10; i++) {
            placeObjectRandomly(new OBJ_Key(), i + 10); 
        }
    }

    public void spawnEnemy() {
        // Spawn Monster Beruang
        monster[0] = new Monster_Bear(this); 
        monster[0].x = tileSize * 25; // Spawn di tengah map (hardcoded sementara)
        monster[0].y = tileSize * 25;
    }

    /**
     * placeObjectRandomly
     * Algoritma "Safe Spawn" untuk memastikan objek tidak muncul di:
     * 1. Dalam Tembok
     * 2. Di atas Player
     * 3. Di atas Objek lain
     */
    public void placeObjectRandomly(SuperObject item, int index) {
        Random random = new Random();
        boolean placed = false;
        
        while (!placed) {
            int col = random.nextInt(maxWorldCol - 2) + 1; 
            int row = random.nextInt(maxWorldRow - 2) + 1;

            // Cek Collision Tembok
            if (!tileM.tile[tileM.mapTileNum[col][row]].collision) {
                
                int worldX = col * tileSize;
                int worldY = row * tileSize;
                
                // Cek Jarak Aman dari Player
                if (Math.abs(worldX - player.x) > tileSize * 3 && 
                    Math.abs(worldY - player.y) > tileSize * 3) {
                    
                    // Cek Overlap dengan Objek Lain
                    boolean occupied = false;
                    for(SuperObject o : obj) {
                        if(o != null && o.worldX == worldX && o.worldY == worldY) {
                            occupied = true;
                            break;
                        }
                    }

                    if (!occupied) {
                        item.worldX = worldX;
                        item.worldY = worldY;
                        obj[index] = item;
                        placed = true;
                    }
                }
            }
        }
    }

    public void startGameThread() {
        gameThread = new Thread(this);
        gameThread.start(); 
    }

    /**
     * Game Loop
     * Menggunakan metode "Delta Time / Accumulator" untuk menjaga 
     * performa game tetap stabil di 60 FPS pada komputer berbeda.
     */
    @Override
    public void run() {
        double drawInterval = 1000000000 / 60; 
        double delta = 0;
        long lastTime = System.nanoTime();
        long currentTime;

        while (gameThread != null) {
            currentTime = System.nanoTime();
            delta += (currentTime - lastTime) / drawInterval;
            lastTime = currentTime;

            if (delta >= 1) {
                update(); 
                repaint(); 
                delta--;
            }
        }
    }

    public void update() {
        if(gameState == playState) {
            // 1. Update Player
            player.update();
            
            // 2. Cek Interaksi Objek
            int objIndex = cChecker.checkObject(player, true);
            interactObject(objIndex);

            // 3. Update NPC
            for(int i = 0; i < npc.length; i++) {
                if(npc[i] != null) npc[i].update();
            }

            // 4. Update Monster
            for(int i = 0; i < monster.length; i++) {
                if(monster[i] != null) {
                    monster[i].update();
                    checkMonsterCollision(i);
                }
            }

            // 5. Cek Event Tile (Trap/Teleport)
            eHandler.checkEvent();
            
            // 6. Cek Win Condition
            if (countRemainingDoors() == 0) {
                gameState = winState;
                stopMusic();
                playSE(4); // Win Sound

                // History Logging
                if (!dataSaved) {
                    historyM.saveHistory("WIN (Escaped!)", currentKeys);
                    dataSaved = true; 
                }
            }
        }
    }

    private void checkMonsterCollision(int i) {
        int dx = Math.abs(player.x - monster[i].x);
        int dy = Math.abs(player.y - monster[i].y);
        
        if(dx < tileSize/2 && dy < tileSize/2) {
            gameState = gameOverState;
            stopMusic();
            playSE(3); // Game Over Sound

            // History Logging
            if (!dataSaved) {
                historyM.saveHistory("LOSE (Eaten by Bear)", currentKeys);
                dataSaved = true; 
            }
        }
    }

    public void interactObject(int i) {
        if (i != 999) { 
            String objectName = obj[i].name;

            switch (objectName) {
                case "Key":
                    playSE(1); 
                    currentKeys++;
                    obj[i] = null; 
                    ui.showMessage("You got a key!");
                    break;
                    
                case "Door":
                    if (currentKeys > 0) {
                        playSE(2); 
                        obj[i] = null; 
                        currentKeys--;
                        ui.showMessage("Door opened!");
                    } else {
                        ui.showMessage("You need a key!");
                    }
                    break;
            }
        }
    }
    
    public int countRemainingDoors() {
        int count = 0;
        for (SuperObject o : obj) {
            if (o != null && o.name.equals("Door")) {
                count++;
            }
        }
        return count;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        // TITLE SCREEN
        if (gameState == titleState) {
             ui.draw(g2); 
        } 
        // GAMEPLAY SCREEN
        else {
            // Layer 1: Tiles (Background)
            tileM.draw(g2); 

            // Layer 2: Objects (Key, Door)
            for(int i = 0; i < obj.length; i++) {
                if(obj[i] != null) obj[i].draw(g2, this);
            }

            // Layer 3: Entities (NPC, Monster)
            for(int i = 0; i < npc.length; i++) {
                if(npc[i] != null) npc[i].draw(g2);
            }
            for(int i = 0; i < monster.length; i++) {
                if(monster[i] != null) monster[i].draw(g2);
            }

            // Layer 4: Player
            player.draw(g2);

            // Layer 5: UI (HUD, Messages)
            ui.draw(g2);
        }

        g2.dispose();
    }

    // --- AUDIO METHODS ---
    public void playMusic(int i) {
        music.setFile(i);
        music.play();
        music.loop();
    }
    public void stopMusic() {
        music.stop();
    }
    public void playSE(int i) {
        se.setFile(i);
        se.play();
    }
}