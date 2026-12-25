package com.example.logic;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class HistoryManager {

    private final String fileName = "game_history.txt";
    
    // --- TAMBAHAN VARIABEL SCORE ---
    public int totalWins = 0;
    public int totalLoses = 0;

    public void saveHistory(String result, int keysCollected) {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String timestamp = now.format(formatter);

        String record = String.format("[%s] RESULT: %s | Keys Found: %d", timestamp, result, keysCollected);

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName, true))) { 
            writer.write(record);
            writer.newLine(); 
            System.out.println("✅ History saved: " + record);
            
            // --- UPDATE SCORE LANGSUNG (Supaya UI berubah tanpa restart) ---
            if(result.contains("WIN")) {
                totalWins++;
            } else {
                totalLoses++;
            }
            
        } catch (IOException e) {
            System.err.println("❌ Gagal menyimpan history: " + e.getMessage());
        }
    }

    public void loadAndShowHistory() {
        ArrayList<String> historyList = new ArrayList<>();
        File file = new File(fileName);

        // Reset dulu sebelum hitung ulang
        totalWins = 0;
        totalLoses = 0;

        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                historyList.add(line);
                
                // --- LOGIKA HITUNG SCORE DARI FILE ---
                if(line.contains("WIN")) {
                    totalWins++;
                } else if (line.contains("LOSE")) {
                    totalLoses++;
                }
            }

            // Print ke terminal (Opsional)
            System.out.println("\n=== RIWAYAT ===");
            System.out.println("Total Wins: " + totalWins);
            System.out.println("Total Loses: " + totalLoses);
            System.out.println("===============\n");

        } catch (IOException e) {
            System.err.println("❌ Gagal membaca history.");
        }
    }
}