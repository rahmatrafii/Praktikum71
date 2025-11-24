package UAS;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.sound.sampled.*;
import java.net.URL;
import java.awt.image.BufferedImage; // Import baru

public class Card extends JComponent {

    public int id;
    public String content;
    public boolean isOpen = false;
    public boolean isMatched = false;

    private final GameManager manager;

    private Image frontImg;
    private Image backImg; 

    // ==== ANIMATION ====
    private Timer animationTimer;
    private double angle = 0; // 0 → 180 derajat
    private boolean flipping = false;
    private boolean showingFront = false;

    public Card(int id, String content, GameManager manager) {
        this.id = id;
        this.content = content;
        this.manager = manager;

        setPreferredSize(new Dimension(100, 100));

        // Panggil loadImage baru
        frontImg = loadImage("images/" + content + ".png");
        backImg = loadImage("images/card_back.png"); 

        enableClick();
    }

    // --- METODE LOADIMAGE YANG DIPERBAIKI (MENGGUNAKAN BUFFEREDIMAGE UNTUK SCALING AMAN) ---
    private Image loadImage(String path) {
        int targetWidth = 100;
        int targetHeight = 100;
        try {
            URL url = getClass().getClassLoader().getResource(path);
            if (url == null) {
                System.out.println("GAMBAR TIDAK DITEMUKAN: " + path);
                return null;
            }
            
            // 1. Muat gambar
            Image sourceImage = new ImageIcon(url).getImage();
            
            // 2. Buat BufferedImage baru untuk penskalaan yang aman
            BufferedImage scaledImage = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_ARGB);
            
            // 3. Gambar ulang gambar asli ke BufferedImage menggunakan Graphics2D
            Graphics2D g2d = scaledImage.createGraphics();
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2d.drawImage(sourceImage, 0, 0, targetWidth, targetHeight, null);
            g2d.dispose();
            
            return scaledImage;
            
        } catch (Exception e) {
            // PENTING: Cetak stack trace agar kita tahu gambar mana yang error
            System.out.println("ERROR saat memuat atau menskala gambar: " + path);
            e.printStackTrace(); 
            return null;
        }
    }


    // ================================
    //         SOUND PLAYER (Tidak Berubah)
    // ================================
    public void playSound(String path) {
        try {
            URL url = getClass().getClassLoader().getResource(path);
            if (url == null) {
                System.out.println("SFX tidak ditemukan: " + path);
                return;
            }

            AudioInputStream audioIn = AudioSystem.getAudioInputStream(url);
            Clip clip = AudioSystem.getClip();
            clip.open(audioIn);
            clip.start();

        } catch (Exception e) {
            System.out.println("Sound error: " + e.getMessage());
        }
    }

    // ================================
    //         MOUSE CLICK HANDLER (Tidak Berubah)
    // ================================
    private void enableClick() {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (!isEnabled() || flipping || isMatched) return;

                playSound("sound/flip.wav");
                manager.handleCardClick(Card.this);
            }
        });
    }

    // ================================
    //         3D FLIP ANIMATION (Tidak Berubah)
    // ================================
    public void flipToFront() {
        if (isOpen || flipping) return;

        flipping = true;
        animationTimer = new Timer(16, e -> {
            angle += 10; 

            if (angle >= 90 && !showingFront) {
                showingFront = true;
            }

            if (angle >= 180) {
                angle = 0;
                isOpen = true;
                flipping = false;
                ((Timer) e.getSource()).stop();
            }

            repaint();
        });

        animationTimer.start();
    }

    public void flipToBack() {
        if (!isOpen || flipping) return;

        flipping = true;
        animationTimer = new Timer(16, e -> {
            angle += 10;

            if (angle >= 90 && showingFront) {
                showingFront = false;
            }

            if (angle >= 180) {
                angle = 0;
                isOpen = false;
                flipping = false;
                ((Timer) e.getSource()).stop();
            }

            repaint();
        });

        animationTimer.start();
    }

    // ================================
    //         DIPANGGIL OLEH MANAGER (Tidak Berubah)
    // ================================
    public void open() {
        flipToFront();
    }

    public void close() {
        playSound("sound/wrong.wav");
        flipToBack();
    }

    public void setMatched() {
        isMatched = true;
        playSound("sound/match.wav");
        flipToFront();
    }

    public void reset(String newContent) {
        this.content = newContent;
        frontImg = loadImage("images/" + content + ".png");
        
        backImg = loadImage("images/card_back.png"); 
        
        isOpen = false;
        isMatched = false;
        showingFront = false;
        angle = 0;
        repaint();
    }

    // ================================
    //             DRAWING (Tidak Berubah)
    // ================================
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;

        // Render quality
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        int w = getWidth();
        int h = getHeight();

        // --- Isi area kartu dengan warna solid (Hitam) SEBELUM TRANSFORM ---
        g2.setColor(Color.BLACK); 
        g2.fillRect(0, 0, w, h);
        setOpaque(true);

        // Outline border
        g2.setColor(isMatched ? Color.GREEN : Color.BLACK);
        g2.setStroke(new BasicStroke(isMatched ? 4 : 2));
        g2.drawRect(0, 0, w - 1, h - 1);

        // 3D Transform
        g2.translate(w / 2, h / 2);
        g2.rotate(Math.toRadians(angle), 0, 1);

        double scaleX = Math.cos(Math.toRadians(angle));
        if (scaleX < 0) scaleX = -scaleX;

        g2.scale(scaleX, 1);
        
        // Pilih gambar untuk digambar
        Image img = (showingFront ? frontImg : backImg);

        // --- Gambar image atau Fallback ---
        if (img != null) {
            g2.drawImage(img, -w / 2, -h / 2, w, h, null);
        } else {
            // Fallback: Jika gambar gagal dimuat, gunakan warna yang jelas (Merah)
            g2.setColor(Color.RED);
            g2.fillRect(-w/2, -h/2, w, h);
            g2.setColor(Color.WHITE);
            g2.drawString("ERROR", -w/2 + 5, -h/2 + 15);
        }
    }
}