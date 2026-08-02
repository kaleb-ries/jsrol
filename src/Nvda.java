import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.Platform;
import com.sun.jna.WString;
import com.sun.jna.ptr.IntByReference;
import java.io.File;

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
        File dllDir = new File(System.getProperty("user.dir"), "../natives/" + arch);
        System.setProperty("jna.library.path", dllDir.getAbsolutePath());

        lib = Native.load("nvdaControllerClient", NvdaController.class);

        if (!isRunning()) {
            throw new RuntimeException("NVDA is not running");
        }
    }

    /** True if NVDA is currently running and reachable. */
    public boolean isRunning() {
        return lib.nvdaController_testIfRunning() == 0;
    }

    /** Speaks plain text. Returns true if NVDA accepted it. */
    public boolean say(String text) {
        return lib.nvdaController_speakText(new WString(text)) == 0;
    }

    /** Immediately stops any speech NVDA is currently producing. Returns true on success. */
    public boolean stop() {
        return lib.nvdaController_cancelSpeech() == 0;
    }

    /** Sends a message to the connected braille display. Returns true on success. */
    public boolean braille(String message) {
        return lib.nvdaController_brailleMessage(new WString(message)) == 0;
    }

    /** Speaks SSML markup with default symbol level, normal priority, asynchronously. */
    public boolean speakSsml(String ssml) {
        return speakSsml(ssml, SYMBOL_LEVEL_UNCHANGED, PRIORITY_NORMAL, true);
    }

    /** Speaks SSML markup with a specific symbol level. */
    public boolean speakSsml(String ssml, int symbolLevel) {
        return speakSsml(ssml, symbolLevel, PRIORITY_NORMAL, true);
    }

    /** Speaks SSML markup with a specific symbol level and priority. */
    public boolean speakSsml(String ssml, int symbolLevel, int priority) {
        return speakSsml(ssml, symbolLevel, priority, true);
    }

    /** Speaks SSML markup with full control over all options. Returns true if NVDA accepted it. */
    public boolean speakSsml(String ssml, int symbolLevel, int priority, boolean asynchronous) {
        return lib.nvdaController_speakSsml(new WString(ssml), symbolLevel, priority, asynchronous) == 0;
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