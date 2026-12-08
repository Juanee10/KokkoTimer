import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;
import java.awt.Toolkit;

public class SoundPlayer {
    public static void playKokkoSound() {
        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                int[] freqs = {660, 880, 1046, 1318};
                int[] durations = {110, 110, 140, 320};
                playNotes(freqs, durations);
            }
        });
        thread.start();
    }

    public static void playPhaseSound() {
        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                int[] freqs = {784, 1046};
                int[] durations = {100, 180};
                playNotes(freqs, durations);
            }
        });
        thread.start();
    }

    private static void playNotes(int[] freqs, int[] durations) {
        float sampleRate = 44100f;
        AudioFormat format = new AudioFormat(sampleRate, 8, 1, true, false);
        SourceDataLine line = null;

        try {
            line = AudioSystem.getSourceDataLine(format);
            line.open(format);
            line.start();

            for (int i = 0; i < freqs.length; i++) {
                writeTone(line, freqs[i], durations[i], sampleRate);
                writeSilence(line, 40, sampleRate);
            }

            line.drain();
            line.stop();
        } catch (Exception e) {
            Toolkit.getDefaultToolkit().beep();
        } finally {
            if (line != null) {
                line.close();
            }
        }
    }

    private static void writeTone(SourceDataLine line, int hz, int millis, float sampleRate) {
        int count = (int) (sampleRate * millis / 1000.0);
        byte[] buffer = new byte[count];

        for (int i = 0; i < count; i++) {
            double angle = 2.0 * Math.PI * i * hz / sampleRate;
            double fade = 1.0 - ((double) i / count);
            buffer[i] = (byte) (Math.sin(angle) * 60.0 * fade);
        }
        line.write(buffer, 0, buffer.length);
    }

    private static void writeSilence(SourceDataLine line, int millis, float sampleRate) {
        int count = (int) (sampleRate * millis / 1000.0);
        byte[] buffer = new byte[count];
        line.write(buffer, 0, buffer.length);
    }
}
