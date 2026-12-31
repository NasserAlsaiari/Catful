import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Posts 30 made-up lost/found pairs to a running Catful, then checks how high
 * each correct match ranks. Everything it adds is deleted at the end.
 *
 * Start Catful first, then run: java AccuracyTest.java
 */
public class AccuracyTest {

    static final String BASE = "http://localhost:8080/catcentral/cats";
    static final long DELAY_MS = 4500;   // stay under the free Gemini and Nominatim limits

    // lost: name, age, date, town, description  |  found: age, date, town, description
    record Pair(String name, Integer lostAge, String lostDate, String lostTown, String lostText,
                Integer foundAge, String foundDate, String foundTown, String foundText) {}

    static final List<Pair> PAIRS = List.of(
        new Pair("Milo", 3, "2026-12-01", "Sterling, VA", "Orange tabby with a white chest, very friendly",
                 null, "2026-12-03", "Sterling, VA", "ginger striped cat, white bib, came right up to me"),
        new Pair("Shadow", 7, "2026-12-02", "Ashburn, VA", "All black, tip of his left ear is torn",
                 5, "2026-12-06", "Ashburn, VA", "black cat with a ripped ear hanging around the parking lot"),
        new Pair("Pepper", 5, "2026-11-28", "Herndon, VA", "Gray with white paws and a red collar",
                 null, "2026-12-02", "Reston, VA", "grey kitty, looks like it has socks on, red collar"),
        new Pair("Bella", 2, "2026-12-05", "Reston, VA", "Calico, mostly white face",
                 2, "2026-12-06", "Reston, VA", "patchy orange black and white cat with a white face"),
        new Pair("Tigger", 9, "2026-11-20", "Leesburg, VA", "Brown tabby, he is missing one eye",
                 null, "2026-11-29", "Leesburg, VA", "one eyed striped brown cat sleeping on my porch"),
        new Pair("Snowball", 4, "2026-12-08", "Fairfax, VA", "Pure white with a pink collar",
                 null, "2026-12-09", "Fairfax, VA", "white cat, pink collar, no tag"),
        new Pair("Oscar", 6, "2026-12-03", "Vienna, VA", "Tuxedo cat, black with white chest and paws",
                 7, "2026-12-10", "Vienna, VA", "black and white cat, looks like he is wearing a suit"),
        new Pair("Coco", 3, "2026-12-07", "Chantilly, VA", "Siamese with dark face and ears",
                 null, "2026-12-08", "Chantilly, VA", "cream colored cat with a dark face and dark ears, very loud"),
        new Pair("Smokey", 10, "2026-11-25", "Manassas, VA", "Older gray cat, short tail, no collar",
                 8, "2026-12-01", "Manassas, VA", "blue-gray cat with a stubby tail"),
        new Pair("Ginger", 1, "2026-12-10", "Centreville, VA", "Small orange kitten with a white tail tip",
                 1, "2026-12-11", "Centreville, VA", "tiny orange kitten, end of the tail is white"),
        new Pair("Jasper", 5, "2026-12-04", "Sterling, VA", "Black cat, white paws, blue collar",
                 null, "2026-12-05", "Sterling, VA", "black cat with little white mittens"),
        new Pair("Willow", 4, "2026-12-06", "Arlington, VA", "Tortoiseshell, a bit shy, green collar",
                 4, "2026-12-12", "Falls Church, VA", "tortie with a green collar, would not let me near"),
        new Pair("Max", 8, "2026-11-30", "Alexandria, VA", "Maine Coon, brown tabby, very fluffy",
                 null, "2026-12-04", "Alexandria, VA", "huge fluffy brown striped cat"),
        new Pair("Daisy", 2, "2026-12-09", "Herndon, VA", "White cat with gray patches",
                 null, "2026-12-10", "Herndon, VA", "white and grey cat, very sweet"),
        new Pair("Felix", 6, "2026-12-02", "Leesburg, VA", "Black with a white chin and white belly",
                 5, "2026-12-03", "Leesburg, VA", "mostly black cat, white under the chin and on the tummy"),
        new Pair("Nala", 3, "2026-12-11", "Ashburn, VA", "Cream colored, long hair, purple collar",
                 null, "2026-12-13", "Ashburn, VA", "light tan fluffy cat, purple collar"),
        new Pair("Ziggy", 4, "2026-12-01", "Reston, VA", "Bengal with spots",
                 null, "2026-12-05", "Herndon, VA", "looks like a tiny leopard, spots all over"),
        new Pair("Ruby", 7, "2026-11-22", "Fairfax, VA", "Orange with white paws, torn right ear",
                 6, "2026-12-02", "Vienna, VA", "orange cat, white feet, chunk missing from one ear"),
        new Pair("Ash", 2, "2026-12-08", "Sterling, VA", "Solid gray, yellow collar",
                 null, "2026-12-08", "Sterling, VA", "gray cat"),
        new Pair("Mocha", 5, "2026-12-05", "Manassas, VA", "Dark brown, no markings, no collar",
                 null, "2026-12-07", "Manassas, VA", "chocolate brown cat behind the grocery store"),
        new Pair("Pumpkin", 11, "2026-11-27", "Centreville, VA", "Senior orange tabby, scar on his face",
                 12, "2026-12-01", "Chantilly, VA", "old orange striped cat with a scar"),
        new Pair("Salem", 3, "2026-12-07", "Ashburn, VA", "Black cat, orange collar",
                 null, "2026-12-09", "Sterling, VA", "small black cat wearing an orange collar"),
        new Pair("Misty", 6, "2026-12-03", "Arlington, VA", "Russian Blue, slim",
                 null, "2026-12-04", "Arlington, VA", "skinny gray cat with short fur"),
        new Pair("Boots", 4, "2026-12-10", "Reston, VA", "Brown tabby with four white paws",
                 3, "2026-12-14", "Reston, VA", "striped brownish cat, all white feet"),
        new Pair("Cleo", 9, "2026-12-01", "Falls Church, VA", "Sphynx, hairless, has a sweater",
                 null, "2026-12-02", "Falls Church, VA", "hairless cat, please come get it, it is cold"),
        new Pair("Patches", 5, "2026-12-06", "Chantilly, VA", "Calico with a black spot on her nose",
                 null, "2026-12-07", "Centreville, VA", "three color cat, spot on the nose"),
        new Pair("Leo", 2, "2026-12-09", "Alexandria, VA", "Orange, white belly, no collar",
                 null, "2026-12-15", "Arlington, VA", "orange cat"),
        new Pair("Dusty", 8, "2026-11-29", "Herndon, VA", "Gray tabby, tipped ear",
                 null, "2026-12-03", "Herndon, VA", "grey striped stray, one ear cut straight across the top"),
        new Pair("Mittens", 3, "2026-12-04", "Fairfax, VA", "Gray and white, white paws and chest",
                 3, "2026-12-06", "Fairfax, VA", "silver cat with white on the chest and feet"),
        new Pair("Raven", 6, "2026-12-12", "Leesburg, VA", "Black, long hair, three legs",
                 null, "2026-12-14", "Leesburg, VA", "fluffy black cat missing a back leg")
    );

    static final HttpClient http = HttpClient.newHttpClient();

    public static void main(String[] args) throws Exception {
        List<Integer> added = new ArrayList<>();
        int[] lostIds = new int[PAIRS.size()];
        int[] foundIds = new int[PAIRS.size()];
        int unparsed = 0;

        try {
            for (int i = 0; i < PAIRS.size(); i++) {
                Pair p = PAIRS.get(i);
                System.out.println("Adding " + (i + 1) + "/" + PAIRS.size() + ": " + p.name());

                String lost = add("LOST", p.name(), p.lostAge(), p.lostDate(), p.lostTown(), p.lostText());
                added.add(lostIds[i] = id(lost));
                String found = add("FOUND", null, p.foundAge(), p.foundDate(), p.foundTown(), p.foundText());
                added.add(foundIds[i] = id(found));

                if (lost.contains("\"color\":null")) unparsed++;
                if (found.contains("\"color\":null")) unparsed++;
            }

            int first = 0, topThree = 0;
            System.out.println("\nNot in first place:");
            for (int i = 0; i < PAIRS.size(); i++) {
                int place = place(lostIds[i], foundIds[i]);
                if (place == 1) first++;
                if (place >= 1 && place <= 3) topThree++;
                if (place != 1) {
                    System.out.printf("  %-9s %s%n", PAIRS.get(i).name(), place == 0 ? "not in the top 10" : "place " + place);
                }
            }

            System.out.printf("%n1st place: %d/%d (%.0f%%)%n", first, PAIRS.size(), 100.0 * first / PAIRS.size());
            System.out.printf("Top 3:     %d/%d (%.0f%%)%n", topThree, PAIRS.size(), 100.0 * topThree / PAIRS.size());
            if (unparsed > 5) {
                System.out.println("\nWARNING: " + unparsed + " descriptions came back with no color."
                        + " Gemini probably failed, so don't trust these numbers.");
            }
        } finally {
            for (int catId : added) {
                send(HttpRequest.newBuilder(URI.create(BASE + "/" + catId)).DELETE().build());
            }
            System.out.println("\nDeleted the " + added.size() + " test cats.");
        }
    }

    static String add(String type, String name, Integer age, String date, String town, String text) throws Exception {
        Thread.sleep(DELAY_MS);
        String json = """
                {"catType":"%s","name":%s,"age":%s,"lastSeen":"%s","lastLocation":"%s","description":"%s"}
                """.formatted(type, name == null ? "null" : "\"" + name + "\"", age, date, town, text);
        return send(HttpRequest.newBuilder(URI.create(BASE))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json)).build());
    }

    static int place(int lostId, int foundId) throws Exception {
        String matches = send(HttpRequest.newBuilder(URI.create(BASE + "/" + lostId + "/matches")).build());
        Matcher m = Pattern.compile("\"id\":(\\d+)").matcher(matches);
        for (int place = 1; m.find(); place++) {
            if (Integer.parseInt(m.group(1)) == foundId) return place;
        }
        return 0;
    }

    static int id(String catJson) {
        Matcher m = Pattern.compile("\"id\":(\\d+)").matcher(catJson);
        if (!m.find()) throw new IllegalStateException("No id in: " + catJson);
        return Integer.parseInt(m.group(1));
    }

    static String send(HttpRequest request) throws Exception {
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() >= 300) {
            throw new IllegalStateException(request.method() + " " + request.uri() + " returned "
                    + response.statusCode() + ": " + response.body());
        }
        return response.body();
    }
}

