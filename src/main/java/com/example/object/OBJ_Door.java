package com.example.object;

import java.io.FileInputStream;
import java.io.IOException;
import javax.imageio.ImageIO;

/**
 * OBJ_Door Class
 * Objek penghalang yang hanya bisa hilang jika pemain memiliki kunci.
 * Memiliki properti collision = true (padat).
 */
public class OBJ_Door extends SuperObject {

    public OBJ_Door() {
        name = "Door";
        try {
            // Menggunakan path absolut proyek (User Directory)
            String projectPath = System.getProperty("user.dir");
            String imagePath = projectPath + "/src/main/java/com/example/resources/objects/door.png";
            
            image = ImageIO.read(new FileInputStream(imagePath));
            
            // PENTING: Pintu adalah benda padat, tidak bisa ditembus tanpa kunci
            collision = true; 
            
        } catch (IOException e) {
            System.err.println("❌ Error Loading Door Image!");
            e.printStackTrace();
        }
    }
}