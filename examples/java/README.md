# Java Examples for eSpeak NG

These examples show how to control the `espeak-ng` command-line synthesizer from Java.

## Build

Download the required libraries:

```bash
curl -L -o picocli.jar https://repo1.maven.org/maven2/info/picocli/picocli/4.7.5/picocli-4.7.5.jar
curl -L -o json.jar https://repo1.maven.org/maven2/org/json/json/20231013/json-20231013.jar
```

Compile all examples:

```bash
javac -cp picocli.jar:json.jar examples/java/*.java
```

### Quick CLI run

To try the command-line example without manually downloading dependencies, use the
helper script:

```bash
examples/java/run-cli.sh --text "Hello"
```

It fetches the required jars into `examples/java/lib`, compiles the sources and
runs `EspeakCli` with the provided arguments. If `espeak-ng` is not available,
the script will try to install it via `apt-get` before running.

## Desktop GUI

Runs a small Swing application with controls for voice, pitch, speed and volume.
Requires a graphical environment and the `espeak-ng` binary. If no display is
available, the program exits with a warning instead of throwing a
`HeadlessException`.

```bash
java -cp .:picocli.jar:json.jar examples.java.EspeakDesktop
```

## Command-line demo

Provides advanced options using [picocli](https://picocli.info/), basic SSML parsing, and
language rules loaded from `languages.json`.

```bash
java -cp .:picocli.jar:json.jar examples.java.EspeakCli --text "Hello"
```

Useful options:
- `--lang` to choose a language code (mapped to voices via `languages.json`)
- `--ssml` to parse `<voice>`, `<prosody>`, and `<break>` tags
- `--phonemes` to output phoneme translation instead of speech (runs `espeak-ng -q` so no audio device is needed)
- `--wav output.wav` to save audio to a file
