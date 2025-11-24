package UAS;

import javax.sound.sampled.*;

public class SoundManager {

    public boolean soundOn = true;
    private Clip bgmClip;

    // ---- PLAY SOUND EFFECT (.wav) ----
    public void playSFX(String filename) {
        if (!soundOn) return;

        try {
            AudioInputStream audio = AudioSystem.getAudioInputStream(
                    getClass().getResource("/sound/" + filename)
            );
            Clip clip = AudioSystem.getClip();
            clip.open(audio);
            clip.start();
        } catch (Exception e) {
            System.out.println("Gagal memutar SFX: " + filename);
        }
    }

    // ---- PLAY BACKGROUND MUSIC (.wav) ----
    public void playBGM(String filename) {
        if (!soundOn) return;

        try {
            AudioInputStream audio = AudioSystem.getAudioInputStream(
                    getClass().getResource("/sound/" + filename)
            );
            bgmClip = AudioSystem.getClip();
            bgmClip.open(audio);
            bgmClip.loop(Clip.LOOP_CONTINUOUSLY);
        } catch (Exception e) {
            System.out.println("Gagal memutar BGM");
        }
    }

    public void stopBGM() {
        if (bgmClip != null) bgmClip.stop();
    }

    // ---- TOGGLE SUARA ----
    public void toggle() {
        soundOn = !soundOn;
        if (!soundOn) stopBGM();
    }
}
