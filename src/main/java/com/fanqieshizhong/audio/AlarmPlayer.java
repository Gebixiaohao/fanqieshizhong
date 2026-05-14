package com.fanqieshizhong.audio;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;

public class AlarmPlayer {

    private static final int SAMPLE_RATE = 44100;
    private static final double[] MELODY = {523.25, 659.25, 783.99, 1046.5}; // C5 E5 G5 C6
    private static final double NOTE_DURATION = 0.20;

    private volatile boolean playing;

    public void playAlarm() {
        if (playing) return;
        new Thread(() -> {
            playing = true;
            try {
                for (int i = 0; i < MELODY.length && playing; i++) {
                    playTone(MELODY[i], NOTE_DURATION);
                    sleepMs(120);
                }
            } finally {
                playing = false;
            }
        }, "alarm-thread").start();
    }

    public void stop() {
        playing = false;
    }

    private void playTone(double freq, double duration) {
        try {
            AudioFormat format = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);
            SourceDataLine line = AudioSystem.getSourceDataLine(format);
            line.open(format);
            line.start();

            int samples = (int) (SAMPLE_RATE * duration);
            byte[] buffer = new byte[samples * 2];

            for (int i = 0; i < samples; i++) {
                double angle = 2.0 * Math.PI * freq * i / SAMPLE_RATE;
                // Smooth envelope to avoid clicks
                double envelope = 1.0 - (double) i / samples;
                double amp = 0.3 * Math.sin(angle) * envelope * envelope;
                short val = (short) (amp * Short.MAX_VALUE);
                buffer[i * 2]     = (byte) (val & 0xFF);
                buffer[i * 2 + 1] = (byte) ((val >> 8) & 0xFF);
            }

            line.write(buffer, 0, buffer.length);
            line.drain();
            line.close();
        } catch (LineUnavailableException e) {
            // Fallback: system beep
            java.awt.Toolkit.getDefaultToolkit().beep();
        }
    }

    private void sleepMs(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
