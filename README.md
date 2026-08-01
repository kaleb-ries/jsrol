# Java Screen Reader Output Library / JSROL

Currently has support for
* NVDA
* JAWS
* Windows SAPI
* Voice Over (unverified)
* Orca (unverified)

## NVDA Functions
* nvdaController_testIfRunning(): Checks whether NVDA is running
* nvdaController_speakText(WString text): Sends text for NVDA to speak
* nvdaController_cancelSpeech(): Pauses NVDA
* nvdaController_brailleMessage(WString message): Sends a message to NVDA for braille devices
* nvdaController_getProcessId(IntByReference pid) (NVDA 2024.1 and later): Puts the process id for the current instance of NVDA in the provided IntByReference
* nvdaController_speakSsml(WString ssml, symbol_level (default unchanged), priority_level (default normal), asynchronous (default true)) (NVDA 2024.1 and later): Sends text for NVDA to speak with provided symbol_level, priority_level, and asynchronous boolean
* Currently commented out: nvdaController_onSsmlMarkReached(custom callback interface) (NVDA 2024.1 and later): Registers a callback fired for every \<mark /\> tag encountered during synchronous SSML speech (unconfirmed/untested)

> All functions return 0 on success and non-zero windows error code on failure

### Note about onSsmlMarkReached
I am just going to let that code hang there, but I have doubts that it will work. I will update it when I have time.
On the off chance that someone actually does download this small file, they can absolutely edit it if they know what they are doing.
The actual function in the nvdaController interface is commented out for now.

## JAWS Functions
* sayString(String text, boolean interrupt (default false)): Sends text for JAWS to speak with an optional additional argument to interrupt the JAWS speech queue
* stopSpeech(): Stop the JAWS speech queue
* runFunction(String name): Runs a built-in JAWS function by name
* runScript(String name): Runs a custom JAWS script by name
* enable(boolean noDdiHooks): Turns on the JAWS API connection, but I am not entirely certain what that means at this time. I am also uncertain as to what the argument effects at this time.
* disable(): Disables the JAWS API connection. I am uncertain as to what exactly this means.

## Windows SAPI Functions
* speak(String text, boolean interrupt): Sends text for SAPI to speak
* pause(): Pauses SAPI speech
* resume(): Resumes SAPI speech

## Voice Over Functions (unverified)
* announce(String text): Sends text for Voice over to speak

## Orca Functions (unverified)
* say(String text): Sends text for orca to speak
* stop(): Stops orca speech
* pause(): Pauses orca speech
* resume(): Resumes orca speech
* close(): Closes the connection to speech dispatcher