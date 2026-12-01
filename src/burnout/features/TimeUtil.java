package burnout.features;

import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// Helpers for times. Times are saved in 24-hour "HH:mm" format, so the data file and the
// conflict checking still work the same, but the user always sees 12-hour AM/PM times.
public final class TimeUtil {
    private static final DateTimeFormatter STORED = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter SHOWN = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);
    // Accepts "9", "9:30", "9:30 PM", "9pm", "9:30 p.m." and 24-hour times like "14:05".
    private static final Pattern INPUT = Pattern.compile("^(\\d{1,2})(?::(\\d{1,2}))?\\s*(AM|PM)?$");

    private TimeUtil() { }

    // Reads the time typed by the user. Returns null if it is not a valid time.
    public static LocalTime parse(String text) {
        if (text == null) {
            return null;
        }
        String t = text.trim().toUpperCase().replace(".", "");
        Matcher m = INPUT.matcher(t);
        if (!m.matches()) {
            return null;
        }
        int hour = Integer.parseInt(m.group(1));
        int minute = m.group(2) == null ? 0 : Integer.parseInt(m.group(2));
        String marker = m.group(3);
        if (minute > 59) {
            return null;
        }
        if (marker == null) {
            if (hour > 23) {
                return null;
            }
        } else {
            if (hour < 1 || hour > 12) {
                return null;
            }
            hour = hour % 12;               // 12 AM becomes 00, 12 PM stays 12
            if (marker.equals("PM")) {
                hour += 12;
            }
        }
        return LocalTime.of(hour, minute);
    }

    // The 24-hour text saved in the data file, for example "14:30".
    public static String toStored(LocalTime time) {
        return time.format(STORED);
    }

    // Changes a saved time ("14:30") into what the user sees ("2:30 PM").
    // If the text is damaged, it is returned as it is.
    public static String display(String stored) {
        LocalTime time = parse(stored);
        return time == null ? stored : time.format(SHOWN);
    }

    // Examples of the result: "1h 30m", "45m" or "2h".
    public static String length(String start, String end) {
        LocalTime a = parse(start);
        LocalTime b = parse(end);
        if (a == null || b == null || !b.isAfter(a)) {
            return "-";
        }
        long minutes = Duration.between(a, b).toMinutes();
        long h = minutes / 60;
        long m = minutes % 60;
        if (h == 0) {
            return m + "m";
        }
        return m == 0 ? h + "h" : h + "h " + m + "m";
    }
}
