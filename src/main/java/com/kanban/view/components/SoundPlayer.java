package com.kanban.view.components;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;

/**
 * Utility to play a synthesized telephone-style ringing sound.
 * Uses javax.sound.sampled for pure Java audio generation.
 */
public class SoundPlayer {

    /**
     * Plays a synthesized "rengreng" warning bell sound in a background thread.
     */
    public static void playRingingSound() {
        new Thread(() -> {
            try {
                float sampleRate = 8000f;
                AudioFormat af = new AudioFormat(sampleRate, 8, 1, true, false);
                SourceDataLine sdl = AudioSystem.getSourceDataLine(af);
                sdl.open(af);
                sdl.start();

                // Play "reng reng" (two distinct warbling ring sequences)
                for (int r = 0; r < 2; r++) {
                    int durationMs = 700; // 0.7 seconds per ring
                    int samples = (int) (sampleRate * durationMs / 1000);
                    byte[] buf = new byte[samples];

                    for (int s = 0; s < samples; s++) {
                        double time = s / sampleRate;
                        // Fast alternating frequency warble (28Hz modulation rate)
                        double freq = ((int)(time / 0.035) % 2 == 0) ? 850.0 : 1000.0;

                        // Soft volume fade envelope at the end of each ring (smooth stop)
                        double volume = 1.0;
                        if (time > 0.55) {
                            volume = 1.0 - (time - 0.55) / 0.15;
                        }

                        double angle = 2.0 * Math.PI * freq * time;
                        buf[s] = (byte) (Math.sin(angle) * 127.0 * volume);
                    }

                    sdl.write(buf, 0, buf.length);

                    // Break between rings
                    if (r < 1) {
                        Thread.sleep(350);
                    }
                }
                sdl.drain();
                sdl.stop();
                sdl.close();
            } catch (Exception ex) {
                System.err.println("Audio playback not supported or device busy: " + ex.getMessage());
            }
        }).start();
    }
}
