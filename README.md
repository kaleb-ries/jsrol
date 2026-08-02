# Java Screen Reader Output Library / JSROL

Currently has support for
* NVDA
* JAWS
* Windows SAPI
* Voice Over (unverified)
* Orca (unverified)

## Note
This code is very messy. One day I will have to clean it up. For now, it will work in a pinch if anyone needs it.

## Jsrol (uses the active screen reader)
### Functions
* output(String text, boolean interrupt=false): sends text for the active screen reader to speak and send to braille devices with an optional argument for interrupting speech which defaults to false
* say(String text, boolean interrupt=false): sends text for the active screen reader to speak with an optional argument for interrupt which defaults to false
* braille(String text): Sends text for the active screen reader to send to braille devices for screen readers that support it
* stop(): Stops speech for screen readers that support it
* pause(): Pauses speech for screen readers that support it
* resume(): Resumes speech for screen readers that support it

### Example
```java
Jsrol.output("Hello World");
```

## NVDA
### Functions
* isRunning(): Checks whether NVDA is running
* say(String text): Sends text for NVDA to speak
* stop(): Pauses NVDA
* braille(String message): Sends a message to NVDA for braille devices
* getProcessId() (NVDA 2024.1 and later): Returns the process id for the current instance of NVDA or -1 if not found
* speakSsml(String ssml, symbol_level (default unchanged), priority_level (default normal), asynchronous (default true)) (NVDA 2024.1 and later): Sends text for NVDA to speak with provided symbol_level, priority_level, and asynchronous boolean

### Example
```java
Nvda nvda = new Nvda();
nvda.say("Hello World");
```

## JAWS
### Functions
* sayString(String text, boolean interrupt (default false)): Sends text for JAWS to speak with an optional additional argument to interrupt the JAWS speech queue
* stopSpeech(): Stop the JAWS speech queue
* runFunction(String name): Runs a built-in JAWS function by name
* runScript(String name): Runs a custom JAWS script by name
* enable(boolean noDdiHooks): Turns on the JAWS API connection, but I am not entirely certain what that means at this time. I am also uncertain as to what the argument effects at this time.
* disable(): Disables the JAWS API connection. I am uncertain as to what exactly this means.

### Example
```java
Ole32.INSTANCE.CoInitialize(null); // set up COM on this thread, once

try {
	Jaws jaws = new Jaws();
	jaws.sayString("Hello World", false);
} catch (COMException e) {
	System.out.println("JAWS is not installed or not running.");
} finally {
	Ole32.INSTANCE.CoUninitialize(); // clean up COM on this thread
}
```

## Windows SAPI
### Functions
* speak(String text, boolean interrupt): Sends text for SAPI to speak
* pause(): Pauses SAPI speech
* resume(): Resumes SAPI speech

### Example
```java
Ole32.INSTANCE.CoInitialize(null);
try {
	Sapi sapi = new Sapi();
	sapi.speak("Hello World", false);
} catch (COMException e) {
	System.out.println("SAPI unavailable.");
} finally {
	Ole32.INSTANCE.CoUninitialize();
}
```

## Voice Over (unverified)
### Functions
* announce(String text): Sends text for Voice over to speak

### Example
```java
VoiceOver vo = new VoiceOver();
vo.announce("Hello World");
```

## Orca (unverified)
### Functions
* say(String text): Sends text for orca to speak
* stop(): Stops orca speech
* pause(): Pauses orca speech
* resume(): Resumes orca speech
* close(): Closes the connection to speech dispatcher

### Example
```java
Orca orca = new Orca();
orca.say("Hello World");
orca.close();
```