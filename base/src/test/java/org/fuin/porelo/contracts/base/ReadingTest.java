package org.fuin.porelo.contracts.base;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

class ReadingTest {

    /** A record as the generator writes them, with each kind of member. */
    private record Sample(
            String name,
            @Nullable Long count,
            @Nullable Given<String> plan,
            @Nullable List<Inner> inner,
            @Nullable Map<String, Inner> byKey) {}

    private record Inner(String id) {}

    private static final Shape<Inner> INNER =
            Shapes.object(
                    members -> {
                        final String id = members.required("id", Shapes.TEXT);
                        return id == null ? null : new Inner(id);
                    });

    private static Reading<Sample> read(final String json, final boolean leavingOut) {
        final Shape<Sample> shape =
                Shapes.object(
                        members -> {
                            final String name = members.required("name", Shapes.TEXT);
                            final Long count = members.optional("count", Shapes.WHOLE);
                            final Given<String> plan = members.given("plan", Shapes.TEXT);
                            final List<Inner> inner =
                                    leavingOut
                                            ? members.readable(
                                                    "inner", Shapes.listLeavingOut(INNER))
                                            : members.optional("inner", Shapes.list(INNER));
                            final Map<String, Inner> byKey =
                                    members.optional("byKey", Shapes.map(INNER));
                            return name == null || !members.sound()
                                    ? null
                                    : new Sample(name, count, plan, inner, byKey);
                        });
        return Shapes.read(shape, Json.parseExact(json));
    }

    @Test
    void aMemberLeftOutAndOneClearedStayApart() {
        assertThat(read("{\"name\":\"n\"}", false).orThrow().plan()).as("left out").isNull();
        assertThat(read("{\"name\":\"n\",\"plan\":null}", false).orThrow().plan())
                .as("cleared")
                .isEqualTo(Given.cleared());
    }

    @Test
    void nullForAPlainOptionalMemberIsLeftOutAndNamed() {
        final Reading<Sample> reading = read("{\"name\":\"n\",\"count\":null}", false);

        assertThat(reading.orThrow().count()).as("read as left out").isNull();
        assertThat(reading.nulls()).as("its place").containsExactly("count");
    }

    @Test
    void nullForARequiredMemberIsAWrongTypeAndNoMissingOne() {
        assertThat(read("{\"name\":null}", false).faults())
                .as("the kind of the fault")
                .containsExactly(new Fault("name", Fault.Kind.WRONG_TYPE));
    }

    @Test
    void aWholeNumberMayBeWrittenWithAFractionOfZeroAlone() {
        assertThat(read("{\"name\":\"n\",\"count\":90.0}", false).orThrow().count())
                .as("90.0")
                .isEqualTo(90);
        assertThat(read("{\"name\":\"n\",\"count\":90.5}", false).faults())
                .as("90.5")
                .containsExactly(new Fault("count", Fault.Kind.WRONG_TYPE));
    }

    @Test
    void everythingBelowAMapIsNamedByTheMapAndNeverByAKey() {
        final Reading<Sample> reading =
                read("{\"name\":\"n\",\"byKey\":{\"s3cret\":{\"id\":1,\"more\":2}}}", false);

        assertThat(reading.faults())
                .as("the fault's place")
                .containsExactly(new Fault("byKey", Fault.Kind.WRONG_TYPE));
        assertThat(reading.unknown()).as("the unknown member's place").containsExactly("byKey");
    }

    @Test
    void anUnknownMemberInsideAnEntryIsNamedByTheEntry() {
        assertThat(
                        read("{\"name\":\"n\",\"inner\":[{\"id\":\"a\",\"s3cret\":1}]}", false)
                                .unknown())
                .as("the object it stands in, not its name")
                .containsExactly("inner[0]");
    }

    @Test
    void withTheMarkOneUnreadableEntryIsLeftOutAlone() {
        final String sent = "{\"name\":\"n\",\"inner\":[{\"id\":\"a\"},{\"id\":1},{\"id\":\"c\"}]}";

        assertThat(read(sent, true).orThrow().inner())
                .as("the readable ones")
                .containsExactly(new Inner("a"), new Inner("c"));
        assertThat(read(sent, false).faults())
                .as("without the mark the document is refused")
                .containsExactly(new Fault("inner[1].id", Fault.Kind.WRONG_TYPE));
        assertThat(read("{\"name\":\"n\",\"inner\":7}", true).orThrow().inner())
                .as("a list that is none counts as absent")
                .isNull();
    }
}
