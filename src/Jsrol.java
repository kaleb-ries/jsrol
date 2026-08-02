import com.sun.jna.platform.win32.Ole32;

public class Jsrol {

    public static final int ERROR_NO_SCREEN_READER = -1; // returned when no screen reader handled the call

    private enum WindowsBackend { JAWS, NVDA, NARRATOR }

    private Jsrol() { } // static utility class

    private static volatile WindowsBackend activeWindows = null; // currently known-active Windows reader
    private static volatile Nvda cachedNvda;
    private static volatile Jaws cachedJaws;
    private static volatile Sapi cachedSapi;

    private static boolean isWindows() {
        return System.getProperty("os.name").toLowerCase().contains("win");
    }

private static boolean isNarratorRunning() {
    try {
        ProcessBuilder pb = new ProcessBuilder("tasklist", "/FI", "IMAGENAME eq narrator.exe");
        pb.redirectErrorStream(true);
        Process proc = pb.start();
        java.io.BufferedReader reader = new java.io.BufferedReader(
                new java.io.InputStreamReader(proc.getInputStream()));
        boolean found = false;
        String line;
        while ((line = reader.readLine()) != null) {
            if (line.toLowerCase().contains("narrator.exe")) {
                found = true;
            }
        }
        proc.waitFor();
        return found;
    } catch (Throwable t) {
        return false;
    }
}

// escapes text for safe embedding inside SSML
    private static String escapeSsml(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&apos;");
    }

    // COM is initialized once per thread and never torn down mid-session
    private static void ensureCom() {
        Ole32.INSTANCE.CoInitialize(null); // safe to call repeatedly on the same thread
    }

    // real speak attempt through JAWS - checks the actual return value, not just absence of exceptions
    private static boolean trySpeakJaws(String text, boolean interrupt) {
        try {
            ensureCom();
            if (cachedJaws == null) cachedJaws = new Jaws();
            boolean spoke = cachedJaws.sayString(text, interrupt);
            if (!spoke) {
                cachedJaws = null; // object built fine, but JAWS wasn't actually active
            }
            return spoke;
        } catch (Throwable t) {
            cachedJaws = null;
            return false;
        }
    }

    // real speak attempt through NVDA - checks the actual return value
    private static boolean trySpeakNvda(String text, boolean interrupt) {
        try {
            if (cachedNvda == null) cachedNvda = new Nvda();
            boolean spoke;
            if (interrupt) {
                String ssml = "<speak>" + escapeSsml(text) + "</speak>";
                spoke = cachedNvda.speakSsml(ssml, Nvda.SYMBOL_LEVEL_UNCHANGED, Nvda.PRIORITY_NOW, true);
            } else {
                spoke = cachedNvda.say(text);
            }
            if (!spoke) {
                cachedNvda = null;
            }
            return spoke;
        } catch (Throwable t) {
            cachedNvda = null;
            return false;
        }
    }

    // real speak attempt through Narrator/SAPI - gated on Narrator actually running
    private static boolean trySpeakNarrator(String text, boolean interrupt) {
        if (!isNarratorRunning()) return false;
        try {
            ensureCom();
            if (cachedSapi == null) cachedSapi = new Sapi();
            cachedSapi.speak(text, interrupt);
            return true;
        } catch (Throwable t) {
            cachedSapi = null;
            return false;
        }
    }

    private static void clearWindowsBackend() {
        activeWindows = null;
        cachedNvda = null;
        cachedJaws = null;
        cachedSapi = null;
    }

    public static int output(String text) {
        return output(text, false);
    }

    public static int output(String text, boolean interrupt) {
        boolean handled = speakAll(text, interrupt);
        handled |= brailleAll(text);
        return handled ? 0 : ERROR_NO_SCREEN_READER;
    }

    public static int say(String text) {
        return say(text, false);
    }

    public static int say(String text, boolean interrupt) {
        return speakAll(text, interrupt) ? 0 : ERROR_NO_SCREEN_READER;
    }

    public static int braille(String text) {
        return brailleAll(text) ? 0 : ERROR_NO_SCREEN_READER;
    }

    public static void stop() {
        if (isWindows() && activeWindows != null) {
            try {
                if (activeWindows == WindowsBackend.JAWS) {
                    ensureCom();
                    cachedJaws.stopSpeech();
                } else if (activeWindows == WindowsBackend.NVDA) {
                    cachedNvda.stop();
                } else if (activeWindows == WindowsBackend.NARRATOR) {
                    ensureCom();
                    cachedSapi.pause(); // SAPI has no stop, use pause
                }
            } catch (Throwable t) {
                clearWindowsBackend();
            }
        }
        try {
            Orca orca = new Orca();
            orca.stop();
            orca.close();
        } catch (Throwable t) { /* silent */ }
    }

    public static void pause() {
        if (isWindows() && activeWindows == WindowsBackend.NARRATOR) {
            try {
                ensureCom();
                cachedSapi.pause();
            } catch (Throwable t) {
                clearWindowsBackend();
            }
        }
        try {
            Orca orca = new Orca();
            orca.pause();
            orca.close();
        } catch (Throwable t) { /* silent */ }
    }

    public static void resume() {
        if (isWindows() && activeWindows == WindowsBackend.NARRATOR) {
            try {
                ensureCom();
                cachedSapi.resume();
            } catch (Throwable t) {
                clearWindowsBackend();
            }
        }
        try {
            Orca orca = new Orca();
            orca.resume();
            orca.close();
        } catch (Throwable t) { /* silent */ }
    }

    private static boolean speakAll(String text, boolean interrupt) {
        boolean handled = false;

        if (isWindows()) {
            handled |= speakWindows(text, interrupt);
        }

        // VoiceOver: attempted regardless of OS, fails silently elsewhere
        try {
            new VoiceOver().announce(text);
            handled = true;
        } catch (Throwable t) { /* silent */ }

        // Orca: attempted regardless of OS, fails silently elsewhere
        try {
            Orca orca = new Orca();
            if (interrupt) orca.stop();
            orca.say(text);
            orca.close();
            handled = true;
        } catch (Throwable t) { /* silent */ }

        return handled;
    }

    // tries the already-known-active backend first; if that fails, or none is known yet,
    // walks JAWS -> NVDA -> Narrator in order until one actually succeeds
    private static boolean speakWindows(String text, boolean interrupt) {
        if (activeWindows != null) {
            boolean ok = speakViaActive(text, interrupt);
            if (ok) return true;
            clearWindowsBackend(); // known backend stopped working, fall through to full re-check
        }

        if (trySpeakJaws(text, interrupt)) { activeWindows = WindowsBackend.JAWS; return true; }
        if (trySpeakNvda(text, interrupt)) { activeWindows = WindowsBackend.NVDA; return true; }
        if (trySpeakNarrator(text, interrupt)) { activeWindows = WindowsBackend.NARRATOR; return true; }

        return false;
    }

    private static boolean speakViaActive(String text, boolean interrupt) {
        switch (activeWindows) {
            case JAWS: return trySpeakJaws(text, interrupt);
            case NVDA: return trySpeakNvda(text, interrupt);
            case NARRATOR: return trySpeakNarrator(text, interrupt);
            default: return false;
        }
    }

    // braille currently only implemented for NVDA
    private static boolean brailleAll(String text) {
        if (isWindows() && activeWindows == WindowsBackend.NVDA) {
            try {
                boolean ok = cachedNvda.braille(text);
                if (!ok) clearWindowsBackend();
                return ok;
            } catch (Throwable t) {
                clearWindowsBackend();
            }
        }
        return false;
    }

    public static void main(String[] args) {
        int result = Jsrol.output("Hello and welcome to JSROL");
        System.out.println("output() returned: " + result);
    }
}