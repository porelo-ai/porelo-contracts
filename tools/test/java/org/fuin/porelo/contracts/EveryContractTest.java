package org.fuin.porelo.contracts;

import static org.assertj.core.api.Assertions.assertThat;
import static org.fuin.porelo.contracts.Contracts.SECRET;
import static org.fuin.porelo.contracts.Contracts.filled;
import static org.fuin.porelo.contracts.Contracts.nullable;
import static org.fuin.porelo.contracts.Contracts.object;
import static org.fuin.porelo.contracts.Contracts.required;
import static org.fuin.porelo.contracts.Contracts.withoutNull;

import org.fuin.porelo.contracts.Contracts.Api;
import org.fuin.porelo.contracts.base.Contract;
import org.fuin.porelo.contracts.base.DraftReading;
import org.fuin.porelo.contracts.base.Fault;
import org.fuin.porelo.contracts.base.Json;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.WireRecord;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

/**
 * Holds the generated Java of this module to the contracts' own files, so that no contract is
 * missed.
 */
class EveryContractTest {

    private static final String LEAVE_OUT = "x-porelo-unreadable";

    static Stream<Api> contracts() {
        return Contracts.all();
    }

    @ParameterizedTest
    @MethodSource("contracts")
    void theContractNamesItsVersionAndFunctions(final Api api)
            throws IllegalAccessException, NoSuchFieldException {
        final Contract made =
                (Contract) api.type(api.contract(), "Contract").getField("CONTRACT").get(null);
        final Map<String, Object> said = object(api.document().get("x-porelo-contract"));

        assertThat(made.contract()).as("name").isEqualTo(said.get("contract"));
        assertThat(made.service()).as("service").isEqualTo(said.get("service"));
        assertThat(made.version())
                .as("version")
                .isEqualTo(object(api.document().get("info")).get("version"));
        assertThat(
                        made.functions().stream()
                                .map(
                                        each ->
                                                each.name()
                                                        + " "
                                                        + each.mandatory()
                                                        + " "
                                                        + each.since()))
                .as("functions")
                .isEqualTo(
                        ((List<?>) said.get("functions"))
                                .stream()
                                        .map(Contracts::object)
                                        .map(
                                                each ->
                                                        each.get("name")
                                                                + " "
                                                                + each.get("mandatory")
                                                                + " "
                                                                + each.getOrDefault("since", 0))
                                        .toList());
    }

    @ParameterizedTest
    @MethodSource("contracts")
    void everyCallHasItsOperation(final Api api) {
        if (Contracts.recordsOnly() || api.calls().isEmpty()) {
            return;
        }
        final List<String> said = new ArrayList<>();
        api.calls()
                .values()
                .forEach(
                        call -> {
                            final Map<String, Object> body =
                                    object(
                                            object(object(call.get("requestBody")).get("content"))
                                                    .get("application/json"));
                            final Map<String, Object> request =
                                    api.schema((String) object(body.get("schema")).get("$ref"));
                            said.add(
                                    String.join(
                                            " ",
                                            api.contract(),
                                            (String) call.get("operationId"),
                                            (String) call.getOrDefault("x-porelo-function", ""),
                                            "streams=" + call.containsKey("x-porelo-stream"),
                                            "only=" + "only".equals(call.get("x-porelo-stream")),
                                            object(request.getOrDefault("properties", Map.of()))
                                                    .keySet()
                                                    .toString()));
                        });

        assertThat(
                        Stream.of(api.type("", "Operation").getEnumConstants())
                                .map(
                                        each ->
                                                String.join(
                                                        " ",
                                                        (String) call(each, "contract"),
                                                        (String) call(each, "call"),
                                                        (String) call(each, "function"),
                                                        "streams=" + call(each, "streams"),
                                                        "only=" + call(each, "streamsOnly"),
                                                        call(each, "members").toString())))
                .as(
                        "a call without its operation is never served, one with another function"
                            + " never cut")
                .isEqualTo(said);
    }

    @ParameterizedTest
    @MethodSource("contracts")
    void everyErrorComesBackAsItsTypeUnderTheStatusTheContractAnswersItWith(final Api api)
            throws Exception {
        if (Contracts.recordsOnly() || api.calls().isEmpty()) {
            return;
        }
        final Map<String, Set<Integer>> answered = statuses(api);
        final Class<?> errors = api.type(api.contract(), "Errors");
        final Class<?> any = Class.forName("org.fuin.porelo.contracts.http.ContractException");
        for (final String name : api.errors()) {
            final Map<String, Object> schema =
                    object(object(api.schemas().get(name)).get("properties"));
            final String word =
                    (String) ((List<?>) object(schema.get("error")).get("enum")).getFirst();
            final Map<String, Object> parameters = api.made(object(schema.get("parameters")), true);
            final Object plain =
                    any.getConstructor(String.class, int.class, Map.class)
                            .newInstance(word, 0, parameters);

            final Object typed = errors.getMethod("typed", any).invoke(null, plain);

            assertThat(typed).as("%s", name).isExactlyInstanceOf(api.type(name));
            assertThat(call(typed, "error")).as("%s's name", name).isEqualTo(word);
            assertThat(answered.get(name))
                    .as("%s's status", name)
                    .containsExactly((Integer) call(typed, "status"));
            assertThat(Json.write(call(typed, "parameters")))
                    .as("%s's parameters", name)
                    .isEqualTo(Json.write(parameters));
            assertThat(typed.toString()).as("%s in a log", name).doesNotContain(SECRET);
            for (final String parameter : parameters.keySet()) {
                if (required(object(schema.get("parameters")), parameter)) {
                    final Map<String, Object> less = without(parameters, parameter);
                    final Object broken =
                            any.getConstructor(String.class, int.class, Map.class)
                                    .newInstance(word, 0, less);
                    assertThat(errors.getMethod("typed", any).invoke(null, broken))
                            .as("%s without %s is handed on as it came", name, parameter)
                            .isSameAs(broken);
                }
            }
        }
    }

    @ParameterizedTest
    @MethodSource("contracts")
    void everyObjectIsReadAndWrittenBackEqual(final Api api) {
        assertThat(api.objects()).as("the contract's objects").isNotEmpty();
        for (final String name : api.objects()) {
            for (final boolean whole : new boolean[] {true, false}) {
                final String sent = Json.write(api.made(object(api.schemas().get(name)), whole));
                final WireRecord read = (WireRecord) read(api, name, sent).orThrow();

                assertThat(read.toJson()).as("%s, whole: %s", name, whole).isEqualTo(sent);
                assertThat(call(call(read, "toBuilder"), "build"))
                        .as("%s from its builder", name)
                        .isEqualTo(read);
                assertThat(read.toString()).as("%s in a log", name).doesNotContain(SECRET);
            }
        }
    }

    @ParameterizedTest
    @MethodSource("contracts")
    void aMemberThatIsWrongIsNamedAndNothingElseIs(final Api api) {
        each(
                api,
                (name, member, sent, required, schema) -> {
                    final Object wrong =
                            sent.get(member) instanceof Boolean ? "text" : Boolean.TRUE;
                    if (withoutNull(schema).isEmpty()) {
                        return;
                    }
                    final String place = name + "." + member;
                    final Reading<?> reading =
                            read(api, name, Json.write(with(sent, member, wrong)));
                    if (leftOut(schema)) {
                        assertThat(reading.faults()).as("%s is left out alone", place).isEmpty();
                        assertThat(written(reading))
                                .as("%s left out", place)
                                .isEqualTo(Json.write(without(sent, member)));
                    } else {
                        assertThat(reading.faults())
                                .as("%s of a wrong type", place)
                                .containsExactly(new Fault(member, Fault.Kind.WRONG_TYPE));
                    }
                });
    }

    @ParameterizedTest
    @MethodSource("contracts")
    void aMemberThatIsMissingIsToldFromOneThatMayBe(final Api api) {
        each(
                api,
                (name, member, sent, required, schema) -> {
                    final Reading<?> reading = read(api, name, Json.write(without(sent, member)));
                    if (required) {
                        assertThat(reading.faults())
                                .as("%s.%s missing", name, member)
                                .containsExactly(new Fault(member, Fault.Kind.MISSING));
                    } else {
                        assertThat(written(reading))
                                .as("%s.%s left out", name, member)
                                .isEqualTo(Json.write(absent(sent, member, schema)));
                    }
                });
    }

    @ParameterizedTest
    @MethodSource("contracts")
    void nullIsTakenOnlyWhereTheContractSaysSo(final Api api) {
        each(
                api,
                (name, member, sent, required, schema) -> {
                    final String place = name + "." + member;
                    final Map<String, Object> cleared = with(sent, member, null);
                    final Reading<?> reading = read(api, name, Json.write(cleared));
                    // A reader of such a member takes null as left out, though the contract allows it.
                    final boolean absent = "left-out".equals(schema.get("x-porelo-null"));
                    if (nullable(schema) && !absent) {
                        assertThat(written(reading))
                                .as("%s: null kept", place)
                                .isEqualTo(Json.write(cleared));
                        assertThat(reading.nulls()).as("%s: null is no slip", place).isEmpty();
                    } else if (required) {
                        assertThat(reading.faults())
                                .as("%s: null for a value that must be there", place)
                                .containsExactly(new Fault(member, Fault.Kind.WRONG_TYPE));
                    } else {
                        assertThat(written(reading))
                                .as("%s: null is left out", place)
                                .isEqualTo(Json.write(absent(sent, member, schema)));
                        assertThat(reading.nulls())
                                .as("%s: and named", place)
                                .containsExactly(member);
                    }
                });
    }

    @ParameterizedTest
    @MethodSource("contracts")
    void aWordAClosedListDoesNotHaveIsRefused(final Api api) {
        each(
                api,
                (name, member, sent, required, schema) -> {
                    if (!(withoutNull(schema).get("$ref") instanceof final String ref)
                            || !api.schema(ref).containsKey("enum")) {
                        return;
                    }
                    final Reading<?> reading =
                            read(api, name, Json.write(with(sent, member, SECRET)));
                    if (leftOut(schema)) {
                        assertThat(written(reading))
                                .as("%s.%s left out", name, member)
                                .isEqualTo(Json.write(without(sent, member)));
                    } else {
                        assertThat(reading.faults())
                                .as("%s.%s with a word of nobody's", name, member)
                                .containsExactly(new Fault(member, Fault.Kind.NO_SUCH_VALUE));
                    }
                });
    }

    @ParameterizedTest
    @MethodSource("contracts")
    void everyListOfWordsHoldsTheContractsWords(final Api api) throws IllegalAccessException {
        for (final String name : api.schemas().keySet()) {
            final Map<String, Object> schema = object(api.schemas().get(name));
            if (schema.get("enum") instanceof final List<?> words) {
                assertThat(
                                Stream.of(api.type(name).getEnumConstants())
                                        .map(each -> call(each, "text")))
                        .as("%s", name)
                        .isEqualTo(words);
            } else if (schema.get("x-porelo-words") instanceof final List<?> words) {
                assertThat(constants(api.type(name)))
                        .as("%s", name)
                        .isEqualTo(new TreeSet<>(words));
            }
        }
        each(
                api,
                (name, member, sent, required, schema) -> {
                    if (schema.get("x-porelo-words") instanceof final List<?> words) {
                        final String nested =
                                member.substring(0, 1).toUpperCase()
                                        + member.substring(1)
                                        + "Words";
                        assertThat(
                                        Stream.of(api.type(name).getDeclaredClasses())
                                                .filter(each -> each.getSimpleName().equals(nested))
                                                .map(EveryContractTest::constants))
                                .as("%s.%s", name, member)
                                .containsExactly(new TreeSet<>(words));
                    }
                });
    }

    @ParameterizedTest
    @MethodSource("contracts")
    void anUnknownMemberIsPassedOverAndNeverNamed(final Api api) {
        for (final String name : api.objects()) {
            final Map<String, Object> sent = api.made(object(api.schemas().get(name)), true);
            final Reading<?> reading = read(api, name, Json.write(with(sent, SECRET, SECRET)));

            assertThat(written(reading)).as("%s without it", name).isEqualTo(Json.write(sent));
            assertThat(reading.unknown()).as("%s names the object alone", name).containsExactly("");
        }
    }

    @ParameterizedTest
    @MethodSource("contracts")
    void aDraftKeepsEveryMemberButTheOneThatIsWrong(final Api api) {
        each(
                api,
                (name, member, sent, required, schema) -> {
                    if (!object(api.schemas().get(name)).containsKey("x-porelo-request")) {
                        return;
                    }
                    final Object wrong =
                            sent.get(member) instanceof Boolean ? "text" : Boolean.TRUE;
                    final Object document = Json.parseExact(Json.write(with(sent, member, wrong)));
                    final DraftReading<?> reading =
                            (DraftReading<?>) invoke(api.type(name), "readDraft", document);

                    assertThat(reading.faults())
                            .as("%s.%s: as the record's", name, member)
                            .isEqualTo(read(api, name, Json.write(document)).faults());
                    assertThat(reading.draft().toString())
                            .as("%s's draft in a log", name)
                            .doesNotContain(SECRET);
                    final List<String> names =
                            List.copyOf(
                                    object(object(api.schemas().get(name)).get("properties"))
                                            .keySet());
                    final RecordComponent[] components =
                            reading.draft().getClass().getRecordComponents();
                    for (int i = 0; i < components.length; i++) {
                        final boolean kept =
                                sent.containsKey(names.get(i)) && !names.get(i).equals(member);
                        assertThat(call(reading.draft(), components[i].getName()) != null)
                                .as("%s.%s is wrong, %s is kept", name, member, names.get(i))
                                .isEqualTo(kept);
                    }
                });
    }

    /** Looks at one member of one object, all of whose members were sent. */
    private interface Look {
        void at(
                String name,
                String member,
                Map<String, Object> sent,
                boolean required,
                Map<String, Object> schema);
    }

    private static void each(final Api api, final Look look) {
        for (final String name : api.objects()) {
            final Map<String, Object> schema = object(api.schemas().get(name));
            final Map<String, Object> sent = api.made(schema, true);
            object(schema.getOrDefault("properties", Map.of()))
                    .forEach(
                            (member, each) ->
                                    look.at(
                                            name,
                                            member,
                                            sent,
                                            required(schema, member),
                                            object(each)));
        }
    }

    private static boolean leftOut(final Map<String, Object> schema) {
        return schema.containsKey(LEAVE_OUT);
    }

    /** Under which status each error is answered, as the calls say. */
    private static Map<String, Set<Integer>> statuses(final Api api) {
        final Map<String, Set<Integer>> found = new LinkedHashMap<>();
        api.calls()
                .values()
                .forEach(
                        call ->
                                object(call.get("responses"))
                                        .forEach(
                                                (status, answer) ->
                                                        refs(answer)
                                                                .forEach(
                                                                        ref ->
                                                                                found.computeIfAbsent(
                                                                                                ref,
                                                                                                key ->
                                                                                                        new LinkedHashSet<>())
                                                                                        .add(
                                                                                                Integer
                                                                                                        .valueOf(
                                                                                                                status)))));
        return found;
    }

    private static Stream<String> refs(final Object value) {
        return switch (value) {
            case final Map<?, ?> members ->
                    members.entrySet().stream()
                            .flatMap(
                                    each ->
                                            "$ref".equals(each.getKey())
                                                    ? Stream.of(
                                                            ((String) each.getValue())
                                                                    .replace(
                                                                            "#/components/schemas/",
                                                                            ""))
                                                    : refs(each.getValue()));
            case final List<?> entries -> entries.stream().flatMap(EveryContractTest::refs);
            case null, default -> Stream.of();
        };
    }

    private static Map<String, Object> with(
            final Map<String, Object> sent, final String member, final Object value) {
        final Map<String, Object> changed = new LinkedHashMap<>(sent);
        changed.put(member, value);
        return changed;
    }

    /** What is written of a member left out: nothing, or the default a reader takes for it. */
    private static Map<String, Object> absent(
            final Map<String, Object> sent, final String member, final Map<String, Object> schema) {
        return filled(schema)
                ? with(sent, member, schema.get("default"))
                : without(sent, member);
    }

    private static Map<String, Object> without(
            final Map<String, Object> sent, final String member) {
        final Map<String, Object> changed = new LinkedHashMap<>(sent);
        changed.remove(member);
        return changed;
    }

    private static Reading<?> read(final Api api, final String name, final String json) {
        return (Reading<?>) invoke(api.type(name), "read", Json.parseExact(json));
    }

    private static String written(final Reading<?> reading) {
        return ((WireRecord) reading.orThrow()).toJson();
    }

    private static Set<Object> constants(final Class<?> words) {
        final Set<Object> found = new TreeSet<>();
        for (final Field field : words.getFields()) {
            if (Modifier.isStatic(field.getModifiers())) {
                try {
                    found.add(field.get(null));
                } catch (final IllegalAccessException ex) {
                    throw new AssertionError(ex);
                }
            }
        }
        return found;
    }

    private static Object invoke(final Class<?> type, final String method, final Object document) {
        try {
            return type.getMethod(method, Object.class).invoke(null, document);
        } catch (final IllegalAccessException
                | NoSuchMethodException
                | InvocationTargetException ex) {
            throw new AssertionError(type + "." + method, ex);
        }
    }

    private static Object call(final Object target, final String method) {
        try {
            return target.getClass().getMethod(method).invoke(target);
        } catch (final IllegalAccessException
                | NoSuchMethodException
                | InvocationTargetException ex) {
            throw new AssertionError(target.getClass() + "." + method, ex);
        }
    }
}
