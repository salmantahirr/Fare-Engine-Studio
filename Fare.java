import java.util.List;

public class Fare {
    record Ride(int minute, int zones) {}
    static final int CAP = 700;
    // One rider on a single local service day. Only paid journeys start a window.
    static int total(List<Ride> trips) {
        int anchor = -60, last = -1, sum = 0;
        for (Ride t : trips) {
            if (t.minute < 0 || t.minute >= 1440 || t.minute <= last ||
                    t.zones < 1 || t.zones > 3)
                throw new IllegalArgumentException("Invalid or unordered trip");
            last = t.minute;
            if (last - anchor >= 60) {
                sum = Math.min(CAP, sum + 180 + 60 * (t.zones - 1));
                anchor = last;
            }
        }
        return sum;
    }
    static void check(int expected, Ride... rides) {
        int value = total(List.of(rides));
        if (value != expected) throw new AssertionError(value);
        System.out.println("Expected and charged " + value);
    }
    static void reject(Ride... rides) {
        try { total(List.of(rides)); }
        catch (IllegalArgumentException e) { System.out.println("Rejected invalid trip"); return; }
        throw new AssertionError("Accepted invalid trip");
    }
    public static void main(String[] args) {
        check(0);
        check(180, new Ride(0,1), new Ride(59,1));
        check(420, new Ride(0,1), new Ride(59,1), new Ride(60,2));
        check(700, new Ride(5,3), new Ride(65,3), new Ride(125,3));
        check(240, new Ride(1439,2));
        reject(new Ride(1440,1));
        reject(new Ride(11,0));
        reject(new Ride(5,1), new Ride(4,2));
        reject(new Ride(5,1), new Ride(5,1));
    }
}
