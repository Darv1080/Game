package com.example;

import javax.swing.JFrame;

/**
 * Main Class
 * Titik awal (Entry Point) dari aplikasi game "Stardew Binus".
 * Bertugas membuat Window (JFrame) dan memuat GamePanel.
 */
public class Main {
    
    public static void main(String[] args) {
        
        // 1. Konfigurasi Window (JFrame)
        JFrame window = new JFrame();
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setResizable(false); // Ukuran layar dikunci agar layout tile tidak berantakan
        window.setTitle("Stardew Binus - Survival RPG");

        // 2. Tambahkan Panel Game
        GamePanel gamePanel = new GamePanel();
        window.add(gamePanel);

        // 3. Finalisasi Tampilan
        window.pack(); // Sesuaikan ukuran window agar pas membungkus gamePanel
        window.setLocationRelativeTo(null); // Munculkan window tepat di tengah layar monitor
        window.setVisible(true);

        // 4. Inisialisasi Game
        gamePanel.setupGame();       // Siapkan objek, map, dan aset
        gamePanel.startGameThread(); // Jalankan Game Loop
    }
}