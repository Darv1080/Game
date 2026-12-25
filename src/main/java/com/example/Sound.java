package com.example;

import java.io.File;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

/**
 * Sound Class
 * Mengelola sistem audio game (Musik Background & Sound Effect).
 * Menggunakan java.io.File untuk membaca aset audio secara langsung dari direktori proyek.
 */
public class Sound {

    Clip clip;
    File[] soundFiles = new File[30];

    public Sound() {
        // 1. Ambil path root project secara dinamis
        String projectPath = System.getProperty("user.dir");
        
        // 2. Tentukan lokasi folder sound (Hardcoded path ke src/main/resources)
        // NOTE: Pastikan struktur folder Anda sesuai dengan path ini
        String soundFolder = projectPath + "/src/main/java/com/example/resources/sound/";

        // 3. Registrasi File Audio
        // Pastikan nama file di folder komputer SAMA PERSIS (termasuk huruf besar/kecil)
        
        // Index 0: Background Music
        soundFiles[0] = new File(soundFolder + "music.wav"); 
        
        // Index 1: Coin / Key Pickup
        soundFiles[1] = new File(soundFolder + "coin.wav");
        
        // Index 2: Door Unlock
        soundFiles[2] = new File(soundFolder + "door.wav"); 
        
        // Index 3: Game Over
        soundFiles[3] = new File(soundFolder + "gameover.wav");
        
        // Index 4: Victory
        soundFiles[4] = new File(soundFolder + "win.wav");
    }

    /**
     * Memuat file audio ke dalam memori (Clip) berdasarkan index.
     * @param i Index file audio yang ingin diputar.
     */
    public void setFile(int i) {
        try {
            // Validasi: Cek apakah file ada di disk
            if (soundFiles[i] != null && soundFiles[i].exists()) {
                
                AudioInputStream ais = AudioSystem.getAudioInputStream(soundFiles[i]);
                clip = AudioSystem.getClip();
                clip.open(ais);
                
                // Opsional: Turunkan volume sedikit jika terlalu keras
                // FloatControl gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                // gainControl.setValue(-10.0f); // -10 decibels
                
            } else {
                System.err.println("❌ ERROR: File audio tidak ditemukan pada index: " + i);
                if(soundFiles[i] != null) {
                    System.err.println("   Path: " + soundFiles[i].getAbsolutePath());
                }
            }
        } catch (Exception e) {
            System.err.println("❌ EXCEPTION: Gagal memuat audio index " + i);
            e.printStackTrace();
        }
    }

    /**
     * Memainkan audio sekali (untuk Sound Effect).
     */
    public void play() {
        if(clip != null) {
            clip.setFramePosition(0); // Reset durasi ke detik ke-0
            clip.start();
        }
    }

    /**
     * Memainkan audio secara berulang (untuk Background Music).
     */
    public void loop() {
        if(clip != null) {
            clip.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    /**
     * Menghentikan audio yang sedang berjalan.
     */
    public void stop() {
        if(clip != null) {
            clip.stop();
        }
    }
}