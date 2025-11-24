package UAS;

import javax.sound.sampled.*;
import javax.swing.*;
import java.util.*;
import java.net.URL;

public class GameManager {

    private final MemoryGame game;
    private String[] PAIRS;

    public Stack<Card> history = new Stack<>();
    public boolean lock = false;
    public int score = 0;
    public int moves = 0;

    private Clip winClip; // untuk sound win

    private final String[] animals = {
        "burung-cendrawasih",
        "burung-garuda",
        "jerapah",
        "gorila",
        "harimau",
        "macan-kumbang",
        "ular-kobra",
        "buaya"
    };

    public GameManager(MemoryGame game) {
        this.game = game;
        this.PAIRS = generatePairs(game.TOTAL);
    }

    private String[] generatePairs(int totalCards) {
        int need = totalCards / 2;
        ArrayList<String> list = new ArrayList<>();

        for (int i = 0; i < need; i++) {
            String name = animals[i % animals.length];
            list.add(name);
            list.add(name);
        }

        Collections.shuffle(list);
        return list.toArray(new String[0]);
    }

    public void generateCards() {
        for (int i = 0; i < game.TOTAL; i++) {
            game.cards[i] = new Card(i, PAIRS[i], this);
        }
    }

    public void resetGame() {
        PAIRS = generatePairs(game.TOTAL);

        for (int i = 0; i < game.cards.length; i++) {
            game.cards[i].reset(PAIRS[i]);
        }

        history.clear();
        lock = false;
        score = 0;
        moves = 0;

        game.updateLabels();
    }

    public void handleCardClick(Card c) {
        if (lock || c.isOpen || c.isMatched) return;

        c.open();
        history.push(c);

        if (history.size() == 1) return;

        moves++;
        game.updateLabels();

        Card a = history.pop();
        Card b = history.peek();

        // ==== Jika Cocok ====
        if (a.content.equals(b.content)) {
            a.setMatched();
            b.setMatched();
            history.clear();
            score += 10;
            game.updateLabels();

            // cek apakah semua kartu matched → MENANG
            checkWin();

            return;
        }

        // ==== Jika Tidak Cocok ====
        lock = true;
        javax.swing.Timer t = new javax.swing.Timer(700, e -> {
            a.close();
            b.close();
            history.clear();
            lock = false;
            ((javax.swing.Timer) e.getSource()).stop();
        });

        t.setRepeats(false);
        t.start();
    }


    // ===================================================
    //                  CHECK WIN + PLAY SFX
    // ===================================================
    private void checkWin() {
        for (Card c : game.cards) {
            if (!c.isMatched) return;
        }

        playWinSound();
    }


    // ===================================================
    //                  WIN SOUND + STOP BGM
    // ===================================================
    private void playWinSound() {
        try {
            // STOP BGM dulu
            game.stopBGM();

            URL url = getClass().getClassLoader().getResource("sound/win.wav");
            if (url == null) {
                System.out.println("win.wav tidak ditemukan!");
                return;
            }

            AudioInputStream audioIn = AudioSystem.getAudioInputStream(url);
            winClip = AudioSystem.getClip();
            winClip.open(audioIn);
            winClip.start();

            // ketika selesai → BGM nyala lagi
            winClip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    winClip.close();
                    game.startBGM(); // hidupkan kembali BGM
                }
            });

        } catch (Exception e) {
            System.out.println("Error win sound: " + e.getMessage());
        }
    }
}
