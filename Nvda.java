import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.Platform;
import com.sun.jna.WString;
import com.sun.jna.ptr.IntByReference;

public class Nvda {

    private interface NvdaController extends Library {
        int nvdaController_testIfRunning();
        int nvdaController_speakText(WString text);
        int nvdaController_cancelSpeech();
        int nvdaController_brailleMessage(WString message);
        int nvdaController_getProcessId(IntByReference pid);
        int nvdaController_speakSsml(WString ssml, int symbolLevel, int priority, boolean asynchronous);
    }

    public static final int SYMBOL_LEVEL_NONE = 0;
    public static final int SYMBOL_LEVEL_SOME = 100;
    public static final int SYMBOL_LEVEL_MOST = 200;
    public static final int SYMBOL_LEVEL_ALL = 300;
    public static final int SYMBOL_LEVEL_CHAR = 1000;
    public static final int SYMBOL_LEVEL_UNCHANGED = -1;

    public static final int PRIORITY_NORMAL = 0;
    public static final int PRIORITY_NEXT = 1;
    public static final int PRIORITY_NOW = 2;

    private final NvdaController lib;

    public Nvda() {
        String arch = Platform.is64Bit() ? "x64" : "x86";
        String dllPath = System.getProperty("user.dir") + "/natives/" + arch;
        System.setProperty("jna.library.path", dllPath);

        lib = Native.load("nvdaControllerClient", NvdaController.class);

        if (!isRunning()) {
            throw new RuntimeException("NVDA is not running");
        }
    }

    /** True if NVDA is currently running and reachable. */
    public boolean isRunning() {
        return lib.nvdaController_testIfRunning() == 0;
    }

    /** Speaks plain text. */
    public void say(String text) {
        lib.nvdaController_speakText(new WString(text));
    }

    /** Immediately stops any speech NVDA is currently producing. */
    public void stop() {
        lib.nvdaController_cancelSpeech();
    }

    /** Sends a message to the connected braille display. */
    public void braille(String message) {
        lib.nvdaController_brailleMessage(new WString(message));
    }

    /** Speaks SSML markup with default symbol level, normal priority, asynchronously. */
    public void speakSsml(String ssml) {
        speakSsml(ssml, SYMBOL_LEVEL_UNCHANGED, PRIORITY_NORMAL, true);
    }

    /** Speaks SSML markup with a specific symbol level. */
    public void speakSsml(String ssml, int symbolLevel) {
        speakSsml(ssml, symbolLevel, PRIORITY_NORMAL, true);
    }

    /** Speaks SSML markup with a specific symbol level and priority. */
    public void speakSsml(String ssml, int symbolLevel, int priority) {
        speakSsml(ssml, symbolLevel, priority, true);
    }

    /** Speaks SSML markup with full control over all options. */
    public void speakSsml(String ssml, int symbolLevel, int priority, boolean asynchronous) {
        lib.nvdaController_speakSsml(new WString(ssml), symbolLevel, priority, asynchronous);
    }

    /** Gets the process ID of the running NVDA instance, or -1 if unavailable. */
    public int getProcessId() {
        IntByReference pid = new IntByReference();
        int result = lib.nvdaController_getProcessId(pid);
        return result == 0 ? pid.getValue() : -1;
    }

    public static void main(String[] args) {
        Nvda nvda = new Nvda();
        nvda.say("Hello and welcome to JSOL");
        nvda.braille("Hello");
    }
}