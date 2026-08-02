import com.sun.jna.*;
import java.lang.reflect.Proxy;
import java.util.Collections;

public class VoiceOver {

    public interface FoundationLib extends Library {
        ID objc_getClass(String className);
        Pointer sel_registerName(String selectorName);
    }

    public static final class ID extends NativeLong {
        public ID() { }
        public ID(long peer) { super(peer); }
        public static final ID NIL = new ID(0L);
    }

    private final FoundationLib lib;
    private final Function objcMsgSend;
    private final NativeLibrary appKit;

    public VoiceOver() {
        lib = Native.load("Foundation", FoundationLib.class,
                Collections.singletonMap("jna.encoding", "UTF8"));
        NativeLibrary foundation =
                ((Library.Handler) Proxy.getInvocationHandler(lib)).getNativeLibrary();
        objcMsgSend = foundation.getFunction("objc_msgSend");
        appKit = NativeLibrary.getInstance("AppKit");
    }

    // safe, non-variadic objc_msgSend call, per the confirmed IntelliJ-derived pattern
    private ID invoke(ID id, Pointer selector, Object... args) {
        Object[] full = new Object[args.length + 2];
        full[0] = id;
        full[1] = selector;
        System.arraycopy(args, 0, full, 2, args.length);
        return new ID(objcMsgSend.invokeLong(full));
    }

    private ID nsString(String text) {
        ID cls = lib.objc_getClass("NSString");
        Pointer sel = lib.sel_registerName("stringWithUTF8String:");
        return invoke(cls, sel, text);
    }

    private Pointer globalStringConstant(String symbolName) {
        Pointer addr = appKit.getGlobalVariableAddress(symbolName);
        return addr.getPointer(0); // dereference: the symbol holds a pointer to the NSString
    }

    /**
     * Attempts a VoiceOver announcement.
     * CONFIRMED LIMITATION: only reliably heard if the calling process is a real,
     * frontmost AppKit application with a focused window. A plain command-line
     * Java program has neither, and this will likely produce no audible output.
     */
    public boolean announce(String text) {
        ID nsAppClass = lib.objc_getClass("NSApplication");
        ID nsApp = invoke(nsAppClass, lib.sel_registerName("sharedApplication"));
        ID mainWindow = invoke(nsApp, lib.sel_registerName("mainWindow"));

        if (mainWindow.longValue() == 0) {
            return false; // no window to target - matches the confirmed focus requirement
        }

        ID dictClass = lib.objc_getClass("NSMutableDictionary");
        ID dict = invoke(invoke(dictClass, lib.sel_registerName("alloc")), lib.sel_registerName("init"));

        ID announcementKey = new ID(Pointer.nativeValue(globalStringConstant("NSAccessibilityAnnouncementKey")));
        ID announcementValue = nsString(text);
        invoke(dict, lib.sel_registerName("setObject:forKey:"), announcementValue, announcementKey);

        ID notificationName = new ID(Pointer.nativeValue(globalStringConstant("NSAccessibilityAnnouncementRequestedNotification")));

        Function postNotification = appKit.getFunction("NSAccessibilityPostNotificationWithUserInfo");
        postNotification.invoke(void.class, new Object[]{ mainWindow, notificationName, dict });

        return true;
    }

    public static void main(String[] args) {
        VoiceOver vo = new VoiceOver();
        boolean ok = vo.announce("Hello from Jsrol");
        System.out.println("Announced: " + ok);
    }
}