Stardew Binus - Survival adalah aplikasi permainan 2D berbasis desktop yang dikembangkan menggunakan bahasa pemrograman Java dan library Java Swing. Game ini mengusung genre survival dengan sudut pandang top-down.

Pemain berperan sebagai karakter yang terjebak di dalam hutan misterius. Tujuan utamanya adalah mengumpulkan kunci yang tersebar secara acak untuk membuka pintu keluar, sambil menghindari kejaran beruang buas. Game ini dilengkapi dengan fitur peta acak (random generated map), sistem skor, dan penyimpanan riwayat permainan (history) yang persisten.
🚀 Cara Menjalankan

Prasyarat:

    Java Development Kit (JDK) versi 21 atau lebih baru.

    Visual Studio Code (disarankan) atau IDE Java lainnya.

Langkah-langkah:

    Download/Clone Repository: Unduh source code atau clone repository ini ke komputer Anda.

    Buka di VS Code: Buka aplikasi VS Code, pilih menu File > Open Folder, dan pilih folder utama project ini (folder Stardew-Binus-RPG).

    Bersihkan Cache (Opsional): Jika terjadi error versi Java, hapus folder bin atau target jika ada, lalu restart VS Code.

    Jalankan Aplikasi: Buka file src/main/java/com/example/Main.java, lalu tekan tombol Run atau F5.

📂 Daftar Class dan Fungsinya (Total: 16 Class)

Aplikasi ini dibagi menjadi beberapa package untuk modularitas yang lebih baik:

1. Package Main & Engine

    Main.java: Entry point aplikasi yang membuat window JFrame.

    GamePanel.java: Jantung permainan yang mengatur Game Loop, Random Map Generation, dan me-render grafik ke layar.

    KeyHandler.java: Menangani input keyboard pengguna (gerak, interaksi, restart).

    Sound.java: Mengelola pemutaran musik latar (BGM) dan efek suara (SE).

2. Package Entity (Makhluk Hidup)

    Entity.java (Abstract): Class induk untuk semua karakter, menyimpan atribut dasar seperti posisi (x,y), kecepatan, dan hitbox.

    Player.java: Mengatur logika pemain utama, pergerakan kamera, dan interaksi objek.

    Monster_Bear.java: Mengatur AI musuh yang mengejar pemain dengan algoritma axis-independent sliding.

    NPC_OldMan.java: Mengatur NPC yang bergerak acak dan memiliki sistem dialog.

3. Package Object (Item In-Game)

    SuperObject.java: Class induk untuk semua item, menangani rendering objek relatif terhadap kamera.

    OBJ_Key.java: Item kunci yang dapat diambil pemain (Collectible).

    OBJ_Door.java: Item pintu yang bersifat solid (padat) dan hanya bisa dibuka jika pemain memiliki kunci.

4. Package Logic & Map

    TileManager.java: Membaca dan menggambar peta ubin (tiles) ke layar.

    Tile.java: Struktur data untuk properti ubin (gambar & status tabrakan).

    CollisionChecker.java: Menangani fisika permainan dan deteksi tabrakan antar entity/objek.

    AssetSetter.java: Bertugas menempatkan NPC di posisi awal peta.

    EventHandler.java: Menangani trigger area tak terlihat (seperti jebakan atau teleportasi).

    HistoryManager.java: Menangani penyimpanan data ke file (game_history.txt) dan memuatnya kembali menggunakan ArrayList.

5. Package UI

    UI.java: Menangani tampilan antarmuka (HUD, Dialog Box, Scoreboard, Layar Menang/Kalah).

💡 Penjelasan Konsep OOP yang Dipakai

Proyek ini menerapkan 4 pilar utama Object-Oriented Programming:

1. Encapsulation (Enkapsulasi)

    Data dibungkus dalam class masing-masing. Contohnya, GamePanel tidak mengakses variabel internal Player secara langsung sembarangan, melainkan melalui interaksi object yang terstruktur. Logika penyimpanan file juga diisolasi sepenuhnya di dalam HistoryManager.

2. Inheritance (Pewarisan)

    Class Player, Monster_Bear, dan NPC_OldMan mewarisi (extends) class Entity. Hal ini mencegah duplikasi kode untuk atribut umum seperti koordinat x, y, speed, dan method draw().

    Class OBJ_Key dan OBJ_Door mewarisi class SuperObject.

3. Polymorphism (Polimorfisme)

    Game memperlakukan berbagai jenis objek secara seragam. Contohnya, array Entity[] di GamePanel dapat menyimpan objek Monster maupun NPC. Saat method .draw() dipanggil dalam loop, setiap objek merespons sesuai perilaku spesifiknya masing-masing (Overriding method).

4. Abstraction (Abstraksi)

    Class Entity dideklarasikan sebagai abstract class. Kita tidak bisa membuat objek Entity mentah, melainkan harus membuat bentuk konkretnya (seperti Player atau Monster). Class ini menyediakan kerangka kerja (blueprint) yang wajib diikuti oleh class turunannya.

💾 Fitur Tambahan (File Handling & Collections)

    File I/O & Exception Handling: Game menggunakan FileWriter dan BufferedReader dalam blok try-catch-resources untuk menyimpan dan membaca riwayat kemenangan/kekalahan ke file game_history.txt.

    Java Collections: Menggunakan ArrayList<String> pada class HistoryManager untuk menampung data riwayat permainan secara dinamis sebelum ditampilkan ke layar atau terminal.