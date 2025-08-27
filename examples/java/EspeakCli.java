package examples.java;

import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;

/**
 * Command-line demo for controlling espeak-ng with language rules and SSML support.
 */
@Command(name = "espeak-cli", mixinStandardHelpOptions = true,
        description = "Java front-end for espeak-ng with JSON language rules and SSML.")
public class EspeakCli implements Callable<Integer> {

    @Option(names = {"-t", "--text"}, description = "Text or SSML input")
    private String text;

    @Option(names = {"-f", "--file"}, description = "Read text or SSML from file")
    private File file;

    @Option(names = {"--ssml"}, description = "Input is SSML")
    private boolean ssml;

    @Option(names = {"-l", "--lang"}, description = "Language code", defaultValue = "en")
    private String lang;

    @Option(names = {"-v", "--voice"}, description = "Voice name")
    private String voice;

    @Option(names = {"-p", "--pitch"}, description = "Pitch 0-99", defaultValue = "50")
    private int pitch;

    @Option(names = {"-s", "--speed"}, description = "Speed in words per minute", defaultValue = "175")
    private int speed;

    @Option(names = {"-a", "--volume"}, description = "Volume 0-200", defaultValue = "100")
    private int volume;

    @Option(names = {"-w", "--wav"}, description = "Write output to WAV file")
    private File wav;

    @Option(names = {"-x", "--phonemes"}, description = "Print phoneme translation")
    private boolean phonemes;

    @Option(names = {"-r", "--rules"}, description = "Language rules JSON file",
            defaultValue = "examples/java/languages.json")
    private File rulesFile;

    public static void main(String[] args) {
        int exit = new CommandLine(new EspeakCli()).execute(args);
        System.exit(exit);
    }

    @Override
    public Integer call() throws Exception {
        String input = readInput();
        LanguageRules rules = new LanguageRules(rulesFile.toPath());
        String v = voice != null ? voice : rules.voiceFor(lang);

        if (phonemes) {
            return runPhonemes(input, v);
        }

        if (ssml) {
            if (wav != null) {
                System.err.println("WAV output not supported with SSML in this demo");
                return 1;
            }
            SsmlParser parser = new SsmlParser();
            List<SsmlParser.Segment> segments = parser.parse(input);
            for (SsmlParser.Segment seg : segments) {
                if (seg.breakMs > 0) {
                    Thread.sleep(seg.breakMs);
                } else if (seg.text != null) {
                    int rc = runEspeak(seg.text,
                            seg.voice != null ? seg.voice : v,
                            seg.pitch != null ? seg.pitch : pitch,
                            seg.speed != null ? seg.speed : speed,
                            seg.volume != null ? seg.volume : volume,
                            null);
                    if (rc != 0) {
                        return rc;
                    }
                }
            }
        } else {
            return runEspeak(input, v, pitch, speed, volume, wav);
        }
        return 0;
    }

    private String readInput() throws IOException {
        if (text != null) {
            return text;
        }
        if (file != null) {
            return Files.readString(file.toPath());
        }
        throw new IOException("No input provided");
    }

    private int runPhonemes(String text, String voice) throws InterruptedException {
        List<String> cmd = Arrays.asList("espeak-ng", "-q", "-v", voice, "-x", text);
        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.inheritIO();
        try {
            Process p = pb.start();
            return p.waitFor();
        } catch (IOException e) {
            System.err.println("Error: espeak-ng executable not found. Please install espeak-ng and ensure it is on the PATH.");
            return 1;
        }
    }

    private int runEspeak(String text, String voice, int pitch, int speed, int volume, File wav)
            throws InterruptedException {
        List<String> cmd = new ArrayList<>();
        cmd.add("espeak-ng");
        cmd.add("-v");
        cmd.add(voice);
        cmd.add("-p");
        cmd.add(String.valueOf(pitch));
        cmd.add("-s");
        cmd.add(String.valueOf(speed));
        cmd.add("-a");
        cmd.add(String.valueOf(volume));
        if (wav != null) {
            cmd.add("-w");
            cmd.add(wav.getAbsolutePath());
        }
        cmd.add(text);
        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.inheritIO();
        try {
            Process p = pb.start();
            return p.waitFor();
        } catch (IOException e) {
            System.err.println("Error: espeak-ng executable not found. Please install espeak-ng and ensure it is on the PATH.");
            return 1;
        }
    }
}
