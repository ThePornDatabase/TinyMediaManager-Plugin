package org.tinymediamanager.scraper.tpdb;

import java.text.Normalizer;
import java.time.LocalDate;
import java.time.DateTimeException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;

/** Extracts identities, not arbitrary words containing digits. Never rewrites the user's query. */
final class JavCodeParser {
    record Code(String value, String site) { }
    private record Hit(int start, int end, Code code) { }
    private record Rule(Pattern pattern, Function<Matcher, Code> code) { }

    private static final String LEFT = "(?<![A-Z0-9])";
    private static final String RIGHT = "(?![A-Z0-9])";
    private static final String SEP = "[-_.\\s]*";
    private static final String PAIR_SEP = "[-_.\\s]+";
    private static final String SITES = "1PONDO|1PON|CARIBBEAN|CARIBPR|CARIB|10MUSUME|PACOPACOMAMA";
    private static final Set<String> RESERVED = Set.of("X", "H", "AVC", "HEVC", "AV", "WMV", "MP", "AAC",
        "AC", "DTS", "HDR", "DV", "VR", "HD", "FHD", "UHD", "DVD", "CD", "DISC", "DISK", "PART",
        "VOL", "VOLUME", "BOX", "EP", "PPV", "HEYZO", "HEYDOUGA", "CARIB", "CARIBBEAN", "CARIBPR",
        "PACOPACOMAMA");

    // Specific formats consume the whole code before the generic rule sees inner fragments.
    private static final List<Rule> RULES = List.of(
        rule("FC2" + SEP + "(?:PPV" + SEP + ")?([0-9]{5,10})", m -> plain("FC2-PPV-" + m.group(1))),
        rule("HEYDOUGA" + SEP + "([0-9]{4})" + PAIR_SEP + "([0-9]{3,5})",
            m -> plain("HEYDOUGA-" + m.group(1) + "-" + m.group(2))),
        rule("(" + SITES + ")" + SEP + "([0-9]{6})" + PAIR_SEP + "([0-9]{2,4})",
            m -> site(m.group(1), m.group(2), m.group(3))),
        rule("([0-9]{6})" + PAIR_SEP + "([0-9]{2,4})" + PAIR_SEP + "(" + SITES + ")",
            m -> site(m.group(3), m.group(1), m.group(2))),
        rule("TOKYO[-_\\s]?HOT" + SEP + "((?:N|K|CZ)[0-9]{3,5})", m -> plain("TOKYO-HOT-" + m.group(1))),
        rule("HEYZO" + SEP + "([0-9]{4})", m -> plain("HEYZO-" + m.group(1))),
        rule("(T28|S2MBD|S2M|3DSVR|300MAAN|748SP)" + SEP + "([0-9]{2,6})",
            m -> plain(m.group(1) + "-" + m.group(2))),
        rule("(MKBD|MKD)-?S([0-9]{2,3})", m -> plain(m.group(1) + "-S" + m.group(2)))
    );
    private static final Pattern GENERIC = Pattern.compile(LEFT + "([A-Z]{2,10})" + SEP + "([0-9]{2,6})" + RIGHT);
    private static final Pattern SPLIT_NUMERIC_PREFIX = Pattern.compile("(?:^|[^A-Z0-9-])[0-9]{3,}_$");
    private static final Pattern DATE = Pattern.compile("(?<![0-9])((?:19|20)[0-9]{2})[-_.\\s]([0-9]{1,2})[-_.\\s]([0-9]{1,2})(?![0-9])");

    private JavCodeParser() { }

    static List<Code> extract(String query) {
        if (query == null || query.isBlank()) return List.of();
        List<Hit> hits = collect(normalize(query));
        LinkedHashMap<String, Code> identities = new LinkedHashMap<>();
        for (Hit hit : hits) identities.putIfAbsent(hit.code.value, hit.code);
        return List.copyOf(identities.values());
    }

    /** Full external IDs must parse end-to-end; a title containing a code is not an identity. */
    static boolean matches(Code code, String externalId, String siteName) {
        if (externalId == null || externalId.isBlank()) return false;
        String text = normalize(externalId).strip();
        List<Hit> hits = collect(text);
        if (hits.size() == 1 && hits.get(0).start == 0 && hits.get(0).end == text.length()) {
            Code external = hits.get(0).code;
            String knownSite = siteName(siteName);
            return code.equals(external) && (code.site == null || knownSite == null || code.site.equals(knownSite));
        }
        if (code.site == null || !code.site.equals(siteName(siteName))) return false;
        Matcher pair = Pattern.compile("([0-9]{6})" + PAIR_SEP + "([0-9]{2,4})").matcher(text);
        return pair.matches() && code.equals(site(code.site, pair.group(1), pair.group(2)));
    }

    private static String siteName(String name) {
        if (name == null) return null;
        String text = normalize(name).strip();
        if (text.equals("1PON")) return "1PONDO";
        return Set.of("1PONDO", "CARIB", "CARIBBEAN", "CARIBPR", "10MUSUME", "PACOPACOMAMA").contains(text)
            ? text : null;
    }

    private static List<Hit> collect(String text) {
        List<Hit> hits = new ArrayList<>();
        for (Rule rule : RULES) {
            Matcher matcher = rule.pattern.matcher(text);
            while (matcher.find()) add(hits, matcher, rule.code.apply(matcher));
        }
        List<MatchResult> dates = new ArrayList<>();
        Matcher date = DATE.matcher(text);
        while (date.find()) {
            try {
                LocalDate.of(Integer.parseInt(date.group(1)), Integer.parseInt(date.group(2)), Integer.parseInt(date.group(3)));
                dates.add(date.toMatchResult());
            } catch (DateTimeException ignored) {
                // A digit sequence is not a calendar date merely because its separators resemble one.
            }
        }
        Matcher generic = GENERIC.matcher(text);
        while (generic.find()) {
            if (RESERVED.contains(generic.group(1))) continue;
            if (dates.stream().anyMatch(d -> generic.start(2) < d.end() && generic.end(2) > d.start())) continue;
            // 438_emiri_01 is a split descriptive filename, not the registered prefix 438EMIRI.
            // Do not suppress explicit hyphenated codes or ordinary 01_/02_ file ordinals.
            if (text.substring(generic.end(1), generic.start(2)).contains("_")
                && SPLIT_NUMERIC_PREFIX.matcher(text.substring(0, generic.start())).find()) continue;
            add(hits, generic, plain(generic.group(1) + "-" + generic.group(2)));
        }
        hits.sort(Comparator.comparingInt(Hit::start));
        return hits;
    }

    private static void add(List<Hit> hits, Matcher matcher, Code code) {
        if (hits.stream().anyMatch(h -> matcher.start() >= h.start && matcher.end() <= h.end)) return;
        hits.removeIf(h -> h.start >= matcher.start() && h.end <= matcher.end());
        // Crossing identities are distinct candidates, even when they share a site token or digits.
        hits.add(new Hit(matcher.start(), matcher.end(), code));
    }

    private static Rule rule(String body, Function<Matcher, Code> code) {
        return new Rule(Pattern.compile(LEFT + body + RIGHT), code);
    }

    private static Code plain(String value) {
        return new Code(value, null);
    }

    private static Code site(String prefix, String date, String serial) {
        String canonical = prefix.equals("1PON") ? "1PONDO" : prefix;
        return new Code(canonical + "-" + date + "-" + serial, canonical);
    }

    private static String normalize(String value) {
        return Normalizer.normalize(value, Normalizer.Form.NFKC).toUpperCase(Locale.ROOT)
            .replaceAll("[\\u2010-\\u2015\\u2212]", "-");
    }
}
