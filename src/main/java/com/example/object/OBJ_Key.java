package com.example.object;

import java.io.FileInputStream;
import java.io.IOException;
import javax.imageio.ImageIO;

/**
 * OBJ_Key Class
 * Objek yang bisa diambil oleh pemain untuk membuka pintu.
 */
public class OBJ_Key extends SuperObject {

    public OBJ_Key() {
        name = "Key";
        try {
            // Menggunakan path absolut proyek (User Directory)
            String projectPath = System.getProperty("user.dir");
            String imagePath = projectPath + "/src/main/java/com/example/resources/objects/key.png";
            
            image = ImageIO.read(new FileInputStream(imagePath));
            
        } catch (IOException e) {
            System.err.println("❌ Error Loading Key Image!");
            e.printStackTrace();
        }
        // collision tetap false (default), karena kunci bisa diinjak/diambil
    }
}