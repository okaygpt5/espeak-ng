package examples.java;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Paths;

/**
 * Simple desktop front-end for the espeak-ng command-line synthesizer.
 * Features:
 *  - Choose voice/language
 *  - Adjust pitch, speed, and volume
 *  - Speak text or save it to a WAV file
 */
public class EspeakDesktop {
    public static void main(String[] args) {
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println("EspeakDesktop requires a graphical environment.");
            return;
        }
        SwingUtilities.invokeLater(() -> new EspeakDesktop().createAndShow());
    }

    private void createAndShow() {
        JFrame frame = new JFrame("eSpeak NG Java Demo");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JTextArea textArea = new JTextArea("Hello world");
        LanguageRules rules;
        try {
            rules = new LanguageRules(Paths.get("examples/java/languages.json"));
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(frame, "Failed to load languages.json: " + ex.getMessage());
            return;
        }
        JComboBox<String> voiceBox = new JComboBox<>(rules.languages());
        JSlider pitch = new JSlider(0, 99, 50);
        pitch.setBorder(BorderFactory.createTitledBorder("Pitch"));
        JSlider speed = new JSlider(80, 450, 175);
        speed.setBorder(BorderFactory.createTitledBorder("Speed"));
        JSlider volume = new JSlider(0, 200, 100);
        volume.setBorder(BorderFactory.createTitledBorder("Volume"));

        JButton speakBtn = new JButton("Speak");
        speakBtn.addActionListener(e -> runEspeak(textArea.getText(),
                rules.voiceFor((String) voiceBox.getSelectedItem()), pitch.getValue(),
                speed.getValue(), volume.getValue(), null));

        JButton saveBtn = new JButton("Save WAV");
        saveBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showSaveDialog(frame) == JFileChooser.APPROVE_OPTION) {
                runEspeak(textArea.getText(), rules.voiceFor((String) voiceBox.getSelectedItem()),
                        pitch.getValue(), speed.getValue(), volume.getValue(),
                        chooser.getSelectedFile().getAbsolutePath());
            }
        });

        JPanel controls = new JPanel();
        controls.setLayout(new BoxLayout(controls, BoxLayout.LINE_AXIS));
        controls.add(new JLabel("Voice:"));
        controls.add(voiceBox);
        controls.add(pitch);
        controls.add(speed);
        controls.add(volume);
        controls.add(speakBtn);
        controls.add(saveBtn);

        frame.getContentPane().add(new JScrollPane(textArea), BorderLayout.CENTER);
        frame.getContentPane().add(controls, BorderLayout.SOUTH);
        frame.setSize(600, 400);
        frame.setVisible(true);
    }

    private void runEspeak(String text, String voice, int pitch, int speed, int volume, String wav) {
        try {
            ProcessBuilder pb = new ProcessBuilder();
            if (wav != null) {
                pb.command("espeak-ng", "-v", voice, "-p", String.valueOf(pitch),
                        "-s", String.valueOf(speed), "-a", String.valueOf(volume),
                        "-w", wav, text);
            } else {
                pb.command("espeak-ng", "-v", voice, "-p", String.valueOf(pitch),
                        "-s", String.valueOf(speed), "-a", String.valueOf(volume), text);
            }
            pb.inheritIO();
            Process p = pb.start();
            p.waitFor();
        } catch (IOException | InterruptedException ex) {
            JOptionPane.showMessageDialog(null, "Failed to run espeak-ng: " + ex.getMessage());
        }
    }
}

