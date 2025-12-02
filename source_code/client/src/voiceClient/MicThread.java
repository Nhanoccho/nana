

package voiceClient;

import Utils.Utils;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.util.zip.GZIPOutputStream;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.TargetDataLine;

public class MicThread extends Thread{
   public static double amplification = 1.0;
    private ObjectOutputStream toServer;
    private TargetDataLine mic;
    private volatile boolean running = true;

    public MicThread(ObjectOutputStream toServer) throws LineUnavailableException {
        this.toServer = toServer;
        AudioFormat af = SoundPacket.defaultFormat;
        DataLine.Info info = new DataLine.Info(TargetDataLine.class, af);
        mic = (TargetDataLine) AudioSystem.getLine(info);
        mic.open(af);
        mic.start();
    }

    @Override
    public void run() {
        try {
            while (running) {
                if (mic.available() >= SoundPacket.defaultDataLenght) {
                    byte[] buff = new byte[SoundPacket.defaultDataLenght];
                    while (mic.available() >= SoundPacket.defaultDataLenght) {
                        mic.read(buff, 0, buff.length);
                    }
                    long tot = 0;
                    for (int i = 0; i < buff.length; i++) {
                        buff[i] *= amplification;
                        tot += Math.abs(buff[i]);
                    }
                    tot *= 2.5;
                    tot /= buff.length;
                    VoiceMessage m;
                    if (tot == 0) {
                        m = new VoiceMessage(-1, -1, new SoundPacket(null));
                    } else {
                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                        try (GZIPOutputStream go = new GZIPOutputStream(baos)) {
                            go.write(buff);
                        }
                        m = new VoiceMessage(-1, -1, new SoundPacket(baos.toByteArray()));
                    }
                    toServer.writeObject(m);
                    toServer.flush();
                } else {
                    Utils.sleep(10);
                }
            }
        } catch (IOException e) {
            if (running) {
                System.out.println("MicThread IO error: " + e.getMessage());
            }
        } catch (Exception e) {
            if (running) {
                System.out.println("MicThread error: " + e.getMessage());
            }
        } finally {
            close();
        }
    }

    public void close() {
        running = false;
        if (mic != null) {
            mic.stop();
            mic.close();
            mic = null;
        }
        interrupt();
    }
}