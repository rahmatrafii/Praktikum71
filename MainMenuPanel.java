package UAS;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

public class MainMenuPanel extends JPanel {

    private final MemoryGame game;

    // --- Variabel untuk Kedua Gambar Latar Belakang ---
    private Image bgSoundOn;
    private Image bgSoundOff;
    private Image currentBgImage;

    private JButton soundBtn; 

    public MainMenuPanel(MemoryGame game) {
        this.game = game;
        setLayout(null);

        // 1. MEMUAT DAN SKALA KEDUA GAMBAR
        loadBackgroundImages();
        currentBgImage = game.sound.soundOn ? bgSoundOn : bgSoundOff;


        // --- 2. REPOSITION DAN STYLE TOMBOL ---
        // Tombol disetel sepenuhnya transparan karena tulisan sudah ada di gambar latar
        
        // Tombol PLAY
        JButton playBtn = new JButton(); // Tanpa teks
        // Koordinat banner kayu PLAY yang disesuaikan
        playBtn.setBounds(170, 280, 160, 40); 
        setButtonStyle(playBtn);
        playBtn.addActionListener(e -> game.showGamePanel());
        add(playBtn);

        // Tombol Sound: ON/OFF
        soundBtn = new JButton(); // Tanpa teks
        // Koordinat banner kayu Sound yang disesuaikan
        soundBtn.setBounds(170, 325, 160, 40); 
        setButtonStyle(soundBtn);
        
        // Panggilan ke toggleSound tanpa argumen (MEMPERBAIKI ERROR SEBELUMNYA)
        soundBtn.addActionListener(e -> toggleSound());
        add(soundBtn);

        // Tombol EXIT
        JButton exitBtn = new JButton(); // Tanpa teks
        // Koordinat banner kayu EXIT yang disesuaikan
        exitBtn.setBounds(170, 375, 160, 40); 
        setButtonStyle(exitBtn);
        
        exitBtn.addActionListener(e -> System.exit(0));
        add(exitBtn);
    }
    
    // Metode untuk memuat dan memaksa skala kedua gambar
    private void loadBackgroundImages() {
        try {
            int W = 500;
            int H = 550;
            
            // Menggunakan .jpg (sesuai file yang Anda unggah)
            URL urlOn = getClass().getClassLoader().getResource("sound_on.jpg");
            if (urlOn != null) {
                bgSoundOn = new ImageIcon(urlOn).getImage().getScaledInstance(W, H, Image.SCALE_SMOOTH);
            } else {
                System.out.println("Latar belakang sound_on.jpg tidak ditemukan!");
            }
            
            URL urlOff = getClass().getClassLoader().getResource("sound_off.jpg");
            if (urlOff != null) {
                bgSoundOff = new ImageIcon(urlOff).getImage().getScaledInstance(W, H, Image.SCALE_SMOOTH);
            } else {
                System.out.println("Latar belakang sound_off.jpg tidak ditemukan!");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Metode KRUSIAL: Membuat tombol sepenuhnya tidak terlihat
    private void setButtonStyle(JButton button) {
        button.setText(""); // Hapus teks
        
        // Buat tombol benar-benar transparan
        button.setOpaque(false);
        button.setContentAreaFilled(false); // Hilangkan isian area tombol
        button.setBorderPainted(false);     // Hilangkan border
        button.setFocusPainted(false);      // Hilangkan kotak fokus
        
        button.setCursor(new Cursor(Cursor.HAND_CURSOR)); 
    }
    
    // Metode yang dipanggil saat tombol suara di-klik
    public void toggleSound() { 
        // Panggilan ke MemoryGame tanpa argumen (MEMPERBAIKI ERROR)
        game.toggleSound(); 
        
        // Perbarui gambar latar belakang
        currentBgImage = game.sound.soundOn ? bgSoundOn : bgSoundOff;
        repaint(); 
    }

    // --- OVERRIDE paintComponent UNTUK MENGGAMBAR LATAR BELAKANG ---
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        if (currentBgImage != null) {
            g.drawImage(currentBgImage, 0, 0, getWidth(), getHeight(), this);
        } else {
            g.setColor(new Color(240, 240, 240));
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    }
}