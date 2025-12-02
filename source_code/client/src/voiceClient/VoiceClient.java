
package voiceClient;

import Utils.Utils;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.ArrayList;

public class VoiceClient extends Thread {
    private Socket s;
    private ArrayList<AudioChannel> chs = new ArrayList<>();
    private MicThread st;
    private volatile boolean running = true;

    public VoiceClient(String serverIp, int serverPort) throws IOException {
        s = new Socket(serverIp, serverPort);
    }

    @Override
    public void run() {
        ObjectInputStream fromServer = null;
        ObjectOutputStream toServer = null;
        try {
            fromServer = new ObjectInputStream(s.getInputStream());
            toServer = new ObjectOutputStream(s.getOutputStream());
            try {
                Utils.sleep(100);
                st = new MicThread(toServer);
                st.start();
            } catch (Exception e) {
                System.out.println("mic unavailable " + e);
            }
            while (running) {
                if (s.getInputStream().available() > 0) {
                    VoiceMessage in = (VoiceMessage) fromServer.readObject();
                    AudioChannel sendTo = null;
                    for (AudioChannel ch : chs) {
                        if (ch.getChId() == in.getChId()) {
                            sendTo = ch;
                        }
                    }
                    if (sendTo != null) {
                        sendTo.addToQueue(in);
                    } else {
                        AudioChannel ch = new AudioChannel(in.getChId());
                        ch.addToQueue(in);
                        ch.start();
                        chs.add(ch);
                    }
                } else {
                    ArrayList<AudioChannel> killMe = new ArrayList<>();
                    for (AudioChannel c : chs) {
                        if (c.canKill()) killMe.add(c);
                    }
                    for (AudioChannel c : killMe) {
                        c.closeAndKill();
                        chs.remove(c);
                    }
                    Utils.sleep(1);
                }
            }
        } catch (Exception e) {
            if (running) {
                System.out.println("client err " + e.toString());
            }
        } finally {
            close();
        }
    }

    public void close() {
        running = false;
        if (st != null) {
            st.close();
        }
        for (AudioChannel ch : chs) {
            ch.closeAndKill();
        }
        chs.clear();
        try {
            if (s != null && !s.isClosed()) {
                s.close();
            }
        } catch (IOException e) {
            // Ignore
        }
        interrupt();
    }
}