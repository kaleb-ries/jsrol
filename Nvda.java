import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.Platform;
import com.sun.jna.WString;
import com.sun.jna.Callback;
import com.sun.jna.ptr.IntByReference;

public class Nvda {

	public interface NvdaController extends Library {
		NvdaController INSTANCE = (NvdaController) Native.load("nvdaControllerClient", NvdaController.class);

		int SYMBOL_LEVEL_NONE = 0;
		int SYMBOL_LEVEL_SOME = 100;
		int SYMBOL_LEVEL_MOST = 200;
		int SYMBOL_LEVEL_ALL = 300;
		int SYMBOL_LEVEL_CHAR = 1000;
		int SYMBOL_LEVEL_UNCHANGED	= -1;

		int PRIORITY_NORMAL = 0;
		int PRIORITY_NEXT = 1;
		int PRIORITY_NOW = 2;

		int nvdaController_testIfRunning();
		int nvdaController_speakText(WString text);
		int nvdaController_cancelSpeech();
		int nvdaController_brailleMessage(WString message);

		int nvdaController_getProcessId(IntByReference pid);

		int nvdaController_speakSsml(WString ssml, int symbolLevel, int priority, boolean asynchronous);

		// Unconfirmed usage
		// int nvdaController_onSsmlMarkReached(OnSsmlMarkReachedCallback callback);

		default int nvdaController_speakSsml(WString ssml) {
			return nvdaController_speakSsml(ssml, SYMBOL_LEVEL_UNCHANGED, PRIORITY_NORMAL, true);
		}

		default int nvdaController_speakSsml(WString ssml, int symbolLevel) {
			return nvdaController_speakSsml(ssml, symbolLevel, PRIORITY_NORMAL, true);
		}

		default int nvdaController_speakSsml(WString ssml, int symbolLevel, int priority) {
			return nvdaController_speakSsml(ssml, symbolLevel, priority, true);
		}

		default int nvdaController_speakSsml(WString ssml, boolean asynchronous) {
			return nvdaController_speakSsml(ssml, SYMBOL_LEVEL_UNCHANGED, PRIORITY_NORMAL, asynchronous);
		}
	}

	public interface OnSsmlMarkReachedCallback extends Callback {
		void invoke(WString mark);
	}

	public static void main(String[] args) {
		String arch =  Platform.is64Bit() ? "x64" : "x86";
		String dllPath = System.getProperty("user.dir") + "/natives/" + arch;
		System.setProperty("jna.library.path", dllPath);
		NvdaController.INSTANCE.nvdaController_speakText(new WString("Hello and welcome to JSOL"));
	}
}