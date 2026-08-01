# Java Screen Reader Output Library / JSROL

Currently has support for
* NVDA

## NVDA functions
* nvdaController_testIfRunning(): Checks whether NVDA is running
* nvdaController_speakText(WString text): Sends text for NVDA to speak
* nvdaController_cancelSpeech(): Pauses NVDA
* nvdaController_brailleMessage(WString message): Sends a message to NVDA for braille devices
* nvdaController_getProcessId(IntByReference pid) (NVDA 2024.1 and later): Puts the process id for the current instance of NVDA in the provided IntByReference
* nvdaController_speakSsml(WString ssml, symbol_level (default unchanged), priority_level (default normal), asynchronous (default true)) (NVDA 2024.1 and later): Sends text for NVDA to speak with provided symbol_level, priority_level, and asynchronous boolean
* Currently commented out: nvdaController_onSsmlMarkReached(custom callback interface) (NVDA 2024.1 and later): Registers a callback fired for every <mark /> tag encountered during synchronous SSML speech (unconfirmed/tested)
All functions return 0 on success and non-zero windows error code on failure
## Note about onSsmlMarkReached
I am just going to let that code hang there, but I have doubts that it will work. I will update it when I have time.
On the off chance that someone actually does download this small file, they can absolutely edit it if they know what they are doing.
The actual function in the nvdaController interface is commented out for now.
## Coming soon
* JAWS support
* Narrator support
* Voice over support
* Orca support
