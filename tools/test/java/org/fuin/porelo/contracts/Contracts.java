package org.fuin.porelo.contracts;

import org.fuin.porelo.contracts.base.Json;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * What the 3.1 files in this module's jar say, read without the generator, beside the classes made
 * from them.
 */
final class Contracts {

    /** Stands in every text of a made-up document, so that a text that gets out is seen. */
    static final String SECRET = "s3cret";

    private static final String REF = "#/components/schemas/";

    private static final String COMMON = "Porelo.Common.";

    private static final Map<String, Object> JAR = jar();

    private Contracts() {}

    /** One contract's file. */
    record Api(String file, Map<String, Object> document) {

        String contract() {
            return (String) object(document.get("x-porelo-contract")).get("contract");
        }

        Map<String, Object> schemas() {
            return object(object(document.get("components")).get("schemas"));
        }

        Map<String, Object> schema(final String ref) {
            return object(schemas().get(ref.substring(REF.length())));
        }

        Class<?> type(final String schema) {
            if (schema.startsWith(COMMON)
                    || object(schemas().get(schema)).containsKey("x-porelo-common")) {
                return Contracts.type(JAR.get("package") + ".common." + plain(schema));
            }
            return type("", schema);
        }

        Class<?> type(final String prefix, final String name) {
            final String base = (String) JAR.get("package");
            final String own =
                    Boolean.TRUE.equals(JAR.get("flat"))
                            ? base
                            : base + "." + contract().toLowerCase();
            return Contracts.type(own + "." + prefix + name);
        }

        /** Every object the file names, but for the errors. */
        List<String> objects() {
            return schemas().keySet().stream()
                    .filter(
                            name -> {
                                final Map<String, Object> schema = object(schemas().get(name));
                                return "object".equals(schema.get("type"))
                                        && !schema.containsKey("x-porelo-kind")
                                        && !(schema.get("additionalProperties")
                                                        instanceof final Map<?, ?> values
                                                && !values.containsKey("not"));
                            })
                    .toList();
        }

        /** Every error the file names, but for those the HTTP library itself answers. */
        List<String> errors() {
            return schemas().keySet().stream()
                    .filter(name -> object(schemas().get(name)).containsKey("x-porelo-kind"))
                    .filter(
                            name ->
                                    !List.of("InvalidParameter", "MethodNotFound", "StreamRequired")
                                            .contains(plain(name)))
                    .toList();
        }

        /** Every call, by its path. */
        Map<String, Map<String, Object>> calls() {
            final Map<String, Map<String, Object>> calls = new LinkedHashMap<>();
            object(document.get("paths"))
                    .forEach(
                            (path, item) ->
                                    object(item)
                                            .forEach(
                                                    (method, call) -> {
                                                        if (path.startsWith(
                                                                "/" + contract() + "/")) {
                                                            calls.put(path, object(call));
                                                        }
                                                    }));
            return calls;
        }

        /** A document of a schema: with every member, or with none that may be left out. */
        Map<String, Object> made(final Map<String, Object> schema, final boolean whole) {
            return object(new Maker(this, whole).make(schema));
        }
    }

    /** Makes a value up from its schema. */
    private static final class Maker {

        /** Says that a model stands inside itself and ends here. */
        private static final Object END = new Object();

        private final Api api;

        private final boolean whole;

        private final Deque<String> inside = new ArrayDeque<>();

        private long next;

        Maker(final Api api, final boolean whole) {
            this.api = api;
            this.whole = whole;
        }

        Object make(final Map<String, Object> sent) {
            final Map<String, Object> schema = withoutNull(sent);
            if (schema.get("$ref") instanceof final String ref) {
                if (inside.contains(ref)) {
                    return END;
                }
                inside.push(ref);
                final Object made = make(api.schema(ref));
                inside.pop();
                return made;
            }
            if (schema.get("enum") instanceof final List<?> words) {
                return words.get((int) (next++ % words.size()));
            }
            if (schema.isEmpty()) {
                return List.of(SECRET, 1L);
            }
            return switch ((String) schema.get("type")) {
                case "string" -> SECRET + next++;
                case "integer" -> 1000 + next++;
                case "number" -> 0.5 + next++;
                case "boolean" -> next++ % 2 == 0;
                case "array" -> list(object(schema.get("items")));
                case "object" -> members(schema);
                default -> throw new IllegalStateException("No value for " + schema);
            };
        }

        private List<Object> list(final Map<String, Object> items) {
            final List<Object> made = new ArrayList<>();
            final Object one = make(items);
            if (one == END) {
                return made;
            }
            made.add(one);
            if (nullable(items)) {
                made.add(null);
            }
            if (!(one instanceof Map)) {
                made.add(make(items));
            }
            return made;
        }

        private Map<String, Object> members(final Map<String, Object> schema) {
            final Map<String, Object> made = new LinkedHashMap<>();
            if (schema.get("additionalProperties") instanceof final Map<?, ?> values
                    && !values.containsKey("not")) {
                // The later key first: a map keeps the order it was sent in.
                for (final String key : List.of(SECRET + "z", SECRET + "a")) {
                    final Object one = make(object(values));
                    if (one != END) {
                        made.put(key, one);
                    }
                }
                return made;
            }
            object(schema.getOrDefault("properties", Map.of()))
                    .forEach(
                            (name, member) -> {
                                // What is written always says such a member, left out or not.
                                if (whole || required(schema, name) || filled(object(member))) {
                                    final Object one =
                                            whole || !nullable(object(member))
                                                    ? make(object(member))
                                                    : null;
                                    if (one != END) {
                                        made.put(name, one);
                                    } else if (required(schema, name)) {
                                        made.put(name, null);
                                    }
                                }
                            });
            return made;
        }
    }

    static String plain(final String schema) {
        return schema.startsWith(COMMON) ? schema.substring(COMMON.length()) : schema;
    }

    static boolean recordsOnly() {
        return Boolean.TRUE.equals(JAR.get("recordsOnly"));
    }

    static boolean required(final Map<String, Object> schema, final String member) {
        return schema.get("required") instanceof final List<?> names && names.contains(member);
    }

    /** Whether a reader takes the member's default where it is left out. */
    static boolean filled(final Map<String, Object> schema) {
        return "default".equals(schema.get("x-porelo-absent"));
    }

    static boolean nullable(final Map<String, Object> schema) {
        return schema.isEmpty()
                || choices(schema).stream().anyMatch(each -> "null".equals(each.get("type")));
    }

    /** The schema of what stands there when it is not null. */
    static Map<String, Object> withoutNull(final Map<String, Object> schema) {
        return choices(schema).stream()
                .filter(each -> !"null".equals(each.get("type")))
                .findFirst()
                .orElse(schema);
    }

    private static List<Map<String, Object>> choices(final Map<String, Object> schema) {
        return schema.get("anyOf") instanceof final List<?> choices
                ? choices.stream().map(Contracts::object).toList()
                : List.of();
    }

    @SuppressWarnings("unchecked") // Json gives every object as a map with texts as its keys.
    static Map<String, Object> object(final Object value) {
        return (Map<String, Object>) value;
    }

    /**
     * Every contract the generator puts into this module, each of whose files must be in its jar.
     */
    static Stream<Api> all() {
        return ((List<?>) JAR.get("contracts"))
                .stream()
                        .map(
                                name -> {
                                    final String file = "/porelo-contracts/" + name + ".json";
                                    try (InputStream in =
                                            Contracts.class.getResourceAsStream(file)) {
                                        if (in == null) {
                                            throw new IllegalStateException(
                                                    "The jar has no " + file);
                                        }
                                        final byte[] utf8 = in.readAllBytes();
                                        return new Api(
                                                (String) name,
                                                object(Json.parseExact(utf8, utf8.length)));
                                    } catch (final IOException ex) {
                                        throw new IllegalStateException(ex);
                                    }
                                });
    }

    private static Map<String, Object> jar() {
        final Path module = Path.of("").toAbsolutePath();
        try {
            final String all =
                    Files.readString(module.resolveSibling("tools").resolve("contracts.json"));
            return object(object(Json.parse(all)).get(module.getFileName().toString()));
        } catch (final IOException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static Class<?> type(final String name) {
        try {
            return Class.forName(name);
        } catch (final ClassNotFoundException ex) {
            throw new AssertionError("The contract's " + name + " has no class", ex);
        }
    }
}
