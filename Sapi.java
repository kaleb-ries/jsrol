import com.sun.jna.platform.win32.COM.COMLateBindingObject;
import com.sun.jna.platform.win32.COM.COMException;
import com.sun.jna.platform.win32.Ole32;
import com.sun.jna.platform.win32.OleAuto;
import com.sun.jna.platform.win32.Variant.VARIANT;

public class Sapi extends COMLateBindingObject {

    private static final int SPF_ASYNC = 1;
    private static final int SPF_PURGEBEFORESPEAK = 2;

    public Sapi() throws COMException {
        super("SAPI.SpVoice", false);
    }

    public void speak(String text, boolean interrupt) {
        int flags = (interrupt ? SPF_PURGEBEFORESPEAK : 0);
        VARIANT.ByReference result = new VARIANT.ByReference();
        this.oleMethod(OleAuto.DISPATCH_METHOD, result, this.getIDispatch(), "Speak",
                new VARIANT[] { new VARIANT(text), new VARIANT(flags) });
    }

    public void pause() {
        this.oleMethod(OleAuto.DISPATCH_METHOD, null, this.getIDispatch(), "Pause");
    }

    public void resume() {
        this.oleMethod(OleAuto.DISPATCH_METHOD, null, this.getIDispatch(), "Resume");
    }

    public static void main(String[] args) {
        Ole32.INSTANCE.CoInitialize(null);
        try {
            Sapi sapi = new Sapi();
            sapi.speak("Hello from SAPI", true);
            sapi.pause();
            sapi.resume();
        } catch (COMException e) {
            System.out.println("SAPI unavailable.");
        } finally {
            Ole32.INSTANCE.CoUninitialize();
        }
    }
}