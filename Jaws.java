import com.sun.jna.platform.win32.COM.COMLateBindingObject;
import com.sun.jna.platform.win32.COM.COMException;
import com.sun.jna.platform.win32.Ole32;
import com.sun.jna.platform.win32.OleAuto;
import com.sun.jna.platform.win32.Variant.VARIANT;

public class Jaws extends COMLateBindingObject {

    public Jaws() throws COMException {
        super("FreedomSci.JAWSAPI", false); // false = don't reuse a running instance
    }

    /**
     * Tells JAWS to speak text.
     * @param text the text to speak
     * @param interrupt true = stop current speech and speak this now,
     *                  false = queue this after current speech
     * @return true if JAWS was running and the text was scheduled to be spoken
     */
    public boolean sayString(String text, boolean interrupt) {
        VARIANT.ByReference result = new VARIANT.ByReference();
        this.oleMethod(OleAuto.DISPATCH_METHOD, result, this.getIDispatch(), "SayString",
                new VARIANT[] { new VARIANT(text), new VARIANT(interrupt) });
        return result.booleanValue();
    }

    /**
     * Immediately stops any speech JAWS is currently producing.
     * JAWS defines this as a "sub" with no return value.
     */
    public void stopSpeech() {
        this.oleMethod(OleAuto.DISPATCH_METHOD, null, this.getIDispatch(), "StopSpeech");
    }

    public static void main(String[] args) {
        Ole32.INSTANCE.CoInitialize(null); // set up COM on this thread, once

        try {
            Jaws jaws = new Jaws();

            // Speak text, interrupting anything currently being said
            jaws.sayString("Hello from my library", true);

            // Speak more text, queued after the above instead of interrupting it
            jaws.sayString("This is queued", false);

            // Stop whatever is currently being spoken
            jaws.stopSpeech();

        } catch (COMException e) {
            System.out.println("JAWS is not installed or not running.");
        } finally {
            Ole32.INSTANCE.CoUninitialize(); // clean up COM on this thread
        }
    }
}