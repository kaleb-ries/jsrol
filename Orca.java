import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.Pointer;

public class Orca {

    public interface SpeechD extends Library {
        SpeechD INSTANCE = Native.load("speechd", SpeechD.class);
        Pointer spd_open(String clientName, String connectionName, String userName, int mode);
        int spd_say(Pointer connection, int priority, String text);
        int spd_stop(Pointer connection);
        int spd_pause(Pointer connection);
        int spd_resume(Pointer connection);
        void spd_close(Pointer connection);
    }

    private static final int SPD_MODE_SINGLE = 0;
    private static final int SPD_MESSAGE = 2;

    private Pointer connection;

    public Orca() {
        connection = SpeechD.INSTANCE.spd_open("myapp", null, null, SPD_MODE_SINGLE);
        if (connection == null) {
            throw new RuntimeException("speech-dispatcher not available");
        }
    }

    public void say(String text) {
        SpeechD.INSTANCE.spd_say(connection, SPD_MESSAGE, text);
    }

    public void stop() {
        SpeechD.INSTANCE.spd_stop(connection);
    }

    public void pause() {
        SpeechD.INSTANCE.spd_pause(connection);
    }

    public void resume() {
        SpeechD.INSTANCE.spd_resume(connection);
    }

    public void close() {
        SpeechD.INSTANCE.spd_close(connection);
    }

    public static void main(String[] args) {
        Orca orca = new Orca();
        orca.say("Hello from speech dispatcher");
        orca.close();
    }
}