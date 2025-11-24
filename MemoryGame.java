package UAS;

import javax.sound.sampled.*;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.net.URL;
import javax.swing.SwingUtilities; 

public class MemoryGame extends JFrame {

    public final int TOTAL = 16;
    public Card[] cards = new Card[TOTAL];

    private JLabel scoreLabel, movesLabel;
    private JPanel cardGridPanel;

    private final GameManager manager;

    private CardLayout layout;
    private JPanel container;
    
    private MainMenuPanel menuPanel;

    // ==== SOUND ====
    public SoundManager sound = new SoundManager();
    private Clip bgmClip;
    public boolean isBgmPlaying = false;

    public MemoryGame() {

        setTitle("Memory Game Hewan");
        setSize(500, 550);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        layout = new CardLayout();
        container = new JPanel(layout);

        manager = new GameManager(this);

        menuPanel = new MainMenuPanel(this); 
        JPanel gamePanel = createGamePanel(); 

        container.add(menuPanel, "menu");
        container.add(gamePanel, "game");

        add(container);

        startBGM();

        setVisible(true);
    }

    // ======================
    // PANEL GAME
    // ======================
    private JPanel createGamePanel() {
        BackgroundPanel gamePanel = new BackgroundPanel("game_bg.jpg");

        // STYLE LABEL SCORE
        scoreLabel = new JLabel("Score: 0");
        scoreLabel.setBounds(20, 20, 200, 30);
        scoreLabel.setForeground(Color.WHITE);
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 18));
        gamePanel.add(scoreLabel);

        // STYLE LABEL MOVES
        movesLabel = new JLabel("Moves: 0");
        movesLabel.setBounds(150, 20, 200, 30);
        movesLabel.setForeground(Color.WHITE);
        movesLabel.setFont(new Font("Arial", Font.BOLD, 18));
        gamePanel.add(movesLabel);

        // STYLE TOMBOL RESET
        JButton resetBtn = new JButton("Reset");
        resetBtn.setBounds(350, 20, 100, 30);
        resetBtn.setBackground(new Color(150, 75, 0));
        resetBtn.setForeground(Color.WHITE);
        resetBtn.setFocusPainted(false);
        resetBtn.addActionListener(e -> manager.resetGame());
        gamePanel.add(resetBtn);

        // GRID KARTU
        cardGridPanel = new JPanel();
        cardGridPanel.setLayout(new GridLayout(0, 4, 10, 10));
        cardGridPanel.setBounds(20, 70, 440, 420);
        
        cardGridPanel.setOpaque(false); 
        gamePanel.add(cardGridPanel);

        manager.generateCards();
        fillCardsToGrid();

        return gamePanel;
    }

    private void fillCardsToGrid() {
        for (Card c : cards) {
            cardGridPanel.add(c);
        }
        // Repaint dipindahkan ke showGamePanel()
    }

    public void updateLabels() {
        scoreLabel.setText("Score: " + manager.score);
        movesLabel.setText("Moves: " + manager.moves);
    }

    public void showGamePanel() {
        // 1. Ganti tampilan ke panel game
        layout.show(container, "game");
        
        // 2. --- PERBAIKAN KRITIS: Paksa repaint pada setiap komponen ---
        // Ini adalah cara yang paling agresif dan andal untuk mengatasi masalah timing.
        SwingUtilities.invokeLater(() -> {
            cardGridPanel.revalidate(); 
            
            // Repaint setiap kartu secara individual
            for (Component comp : cardGridPanel.getComponents()) {
                comp.repaint();
            }
        });
    }

    // ======================
    // SOUND
    // ======================
    public void toggleSound() { 
        sound.toggle();
        
        if (sound.soundOn) {
            startBGM();
        } else {
            stopBGM();
        }
    }
    
    public void startBGM() {
        try {
            if (!sound.soundOn) return;

            if (bgmClip != null && bgmClip.isRunning()) return;

            URL url = getClass().getClassLoader().getResource("sound/bgm.wav");
            if (url == null) {
                System.out.println("BGM tidak ditemukan!");
                return;
            }

            AudioInputStream audioIn = AudioSystem.getAudioInputStream(url);
            bgmClip = AudioSystem.getClip();
            bgmClip.open(audioIn);
            bgmClip.loop(Clip.LOOP_CONTINUOUSLY);
            bgmClip.start();

            isBgmPlaying = true;

        } catch (Exception e) {
            System.out.println("BGM Error: " + e.getMessage());
        }
    }

    public void stopBGM() {
        try {
            if (bgmClip != null && bgmClip.isRunning()) {
                bgmClip.stop();
            }
            isBgmPlaying = false;
        } catch (Exception e) {
            System.out.println("Stop BGM Error: " + e.getMessage());
        }
    }
}

// File: MemoryGame.java (Di bagian paling bawah, ganti seluruh kelas BackgroundPanel)

// --- KELAS BARU UNTUK LATAR BELAKANG GAMBAR ---
class BackgroundPanel extends JPanel {
    private Image bgImage;

    public BackgroundPanel(String path) {
        setLayout(null); // Gunakan null layout agar komponen bisa diatur bebas
        int targetWidth = 500;
        int targetHeight = 550;
        
        try {
            URL url = getClass().getClassLoader().getResource(path);
            if (url == null) {
                System.out.println("Background game tidak ditemukan: " + path);
                setBackground(Color.DARK_GRAY); 
                return;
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
            
            this.bgImage = scaledImage;

        } catch (Exception e) {
            System.out.println("ERROR saat memuat atau menskala background: " + path);
            e.printStackTrace();
            setBackground(Color.DARK_GRAY);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (bgImage != null) {
            // Gambar gambar agar mengisi seluruh panel
            g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
        }
    }
}