import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.Platform;
import com.sun.jna.WString;
import com.sun.jna.win32.StdCallLibrary;

public class Nvda {

	public interface NvdaController extends Library {
		NvdaController INSTANCE = (NvdaController) Native.load("nvdaControllerClient", NvdaController.class);
		int nvdaController_speakText(WString text);
		int nvdaController_brailleMessage(WString message);
		int nvdaController_cancelSpeech();
		int nvdaController_getProcessId(int pid);
		int nvdaController_speakSsml(WString ssml);
	}
	public static void main(String[] args) {
		String arch =  Platform.is64Bit() ? "x64" : "x86";
		String dllPath = System.getProperty("user.dir") + "/natives/" + arch;
		System.setProperty("jna.library.path", dllPath);
		NvdaController.INSTANCE.nvdaController_speakText(new WString("Hello and welcome to JSOL"));
	}
}