package examples.java;

import org.w3c.dom.*;
import javax.xml.parsers.*;
import java.io.*;
import java.util.*;

/**
 * Very small SSML parser handling <voice>, <prosody>, and <break> tags.
 */
public class SsmlParser {
    public static class Segment {
        public String text;
        public String voice;
        public Integer pitch;
        public Integer speed;
        public Integer volume;
        public int breakMs;
    }

    public List<Segment> parse(String ssml) throws Exception {
        List<Segment> segments = new ArrayList<>();
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(new ByteArrayInputStream(ssml.getBytes("UTF-8")));
        parseNode(doc.getDocumentElement(), new Segment(), segments);
        return segments;
    }

    private void parseNode(Node node, Segment current, List<Segment> segments) {
        if (node.getNodeType() == Node.TEXT_NODE) {
            String text = node.getTextContent();
            if (!text.isBlank()) {
                Segment seg = cloneSegment(current);
                seg.text = text;
                segments.add(seg);
            }
            return;
        }

        Segment next = cloneSegment(current);
        if (node.getNodeType() == Node.ELEMENT_NODE) {
            Element el = (Element) node;
            switch (el.getTagName()) {
                case "voice":
                    if (el.hasAttribute("name")) {
                        next.voice = el.getAttribute("name");
                    }
                    break;
                case "prosody":
                    if (el.hasAttribute("pitch")) {
                        next.pitch = parseInt(el.getAttribute("pitch"));
                    }
                    if (el.hasAttribute("rate")) {
                        next.speed = parseInt(el.getAttribute("rate"));
                    }
                    if (el.hasAttribute("volume")) {
                        next.volume = parseInt(el.getAttribute("volume"));
                    }
                    break;
                case "break":
                    Segment seg = cloneSegment(next);
                    seg.breakMs = parseTime(el.getAttribute("time"));
                    segments.add(seg);
                    return;
            }
        }

        NodeList children = node.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            parseNode(children.item(i), next, segments);
        }
    }

    private int parseInt(String value) {
        try {
            return Integer.parseInt(value.replaceAll("[^0-9]", ""));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private int parseTime(String value) {
        if (value == null) {
            return 0;
        }
        value = value.trim();
        if (value.endsWith("ms")) {
            return parseInt(value.substring(0, value.length() - 2));
        }
        if (value.endsWith("s")) {
            return parseInt(value.substring(0, value.length() - 1)) * 1000;
        }
        return parseInt(value);
    }

    private Segment cloneSegment(Segment s) {
        Segment c = new Segment();
        c.voice = s.voice;
        c.pitch = s.pitch;
        c.speed = s.speed;
        c.volume = s.volume;
        return c;
    }
}
