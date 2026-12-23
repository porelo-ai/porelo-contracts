package org.fuin.porelo.contracts.adapter.agent;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.fuin.porelo.contracts.base.Fault;
import org.fuin.porelo.contracts.base.Json;
import org.fuin.porelo.contracts.base.Reading;
import org.junit.jupiter.api.Test;

/** What an agent's adapter answers, read with everything another version of it may get wrong. */
class AgentDocumentsTest {

    private static final String DEFINITION =
            """
            {"definition":{"name":"n","label":"l","binary":"b","gitIdentity":{"name":"n","email":"e"%s},
             "headless":{}%s}}""";

    private static Reading<ToolEventsAnswer> events(final String... events) {
        return ToolEventsAnswer.read(
                Json.parseExact("{\"events\":[" + String.join(",", events) + "]}"));
    }

    private static Reading<DefinitionAnswer> definition(final String identity, final String more) {
        return DefinitionAnswer.read(Json.parseExact(DEFINITION.formatted(identity, more)));
    }

    @Test
    void oneMalformedToolEventCostsNoOtherEvent() {
        final Reading<ToolEventsAnswer> reading =
                events(
                        "{\"line\":1,\"id\":\"a\",\"phase\":\"START\"}",
                        "{\"line\":\"two\",\"id\":\"b\",\"phase\":\"START\"}",
                        "{\"line\":3,\"id\":\"c\",\"phase\":\"PAUSED\"}",
                        "null",
                        "{\"line\":5,\"id\":\"e\",\"phase\":\"END\",\"durationMs\":\"long\"}",
                        "{\"line\":6,\"id\":\"f\",\"phase\":\"END\",\"durationMs\":7}");

        assertThat(reading.orThrow().events())
                .extracting(ToolEvent::id)
                .as("a bad line, phase, entry or durationMs drops its own event alone")
                .containsExactly("a", "f");
    }

    @Test
    void aToolKindOfANewerAdapterLeavesTheEventAndItsOtherMembers() {
        final Reading<ToolEventsAnswer> reading =
                events(
                        "{\"line\":1,\"id\":\"a\",\"phase\":\"START\",\"tool\":\"T\",\"kind\":\"telepathy\","
                                + "\"command\":\"echo marker\"}");

        assertThat(reading.orThrow().events())
                .as("the kind absent, the command a guard looks at kept")
                .containsExactly(
                        ToolEvent.builder()
                                .line(1)
                                .id("a")
                                .phase(ToolPhase.START)
                                .tool("T")
                                .command("echo marker")
                                .build());
    }

    @Test
    void oneMalformedFindingCostsNoOtherAndAnUnknownSignedInIsAbsent() {
        final Reading<FindAnswer> reading =
                FindAnswer.read(
                        Json.parseExact(
                                """
                                {"findings":[{"what":"sign-in","path":"p","signedIn":"PERHAPS"},
                                 {"what":"weather"},{"path":"q"},{"what":"configuration","path":"r"}]}"""));

        assertThat(reading.orThrow().findings())
                .as("a sign-in nobody can judge is neither signed in nor not")
                .containsExactly(
                        Finding.builder().what(FindingWhat.SIGN_IN).path("p").build(),
                        Finding.builder().what(FindingWhat.CONFIGURATION).path("r").build());
    }

    @Test
    void aMemberOfAWrongTypeInADefinitionIsRefusedByItsName() {
        assertThat(
                        definition("", ",\"allowedDomains\":\"all\",\"readyWithinSeconds\":\"9\"")
                                .faults())
                .as("both told together, so that no domain list is silently taken as absent")
                .containsExactly(
                        new Fault("definition.allowedDomains", Fault.Kind.WRONG_TYPE),
                        new Fault("definition.readyWithinSeconds", Fault.Kind.WRONG_TYPE));
    }

    @Test
    void anUnknownMemberInsideATypedOneIsNamedByItsPlace() {
        final Reading<DefinitionAnswer> reading =
                definition(
                        ",\"s3cret\":1",
                        ",\"packaged\":[{\"source\":\"a\",\"target\":\"b\",\"s3cret\":2}]");

        assertThat(reading.faults()).as("nothing is refused for it").isEmpty();
        assertThat(reading.unknown())
                .as("the object it stands in, never the sender's text")
                .containsExactly("definition.gitIdentity", "definition.packaged[0]");
    }

    @Test
    void everythingBelowAMapIsNamedByTheMapWithoutItsKey() {
        final Reading<DefinitionAnswer> reading =
                definition(
                        "",
                        """
                        ,"tokenEnvironment":{"s3cret":7},
                        "provider":{"dialects":{"s3cret":{"baseUrlEnvironment":"B","addsPath":null,"s3cret":1}}},
                        "models":{"s3cret":[{"id":"i"}]}""");

        assertThat(reading.faults())
                .as("a wrong value and a missing member below a key")
                .containsExactly(
                        new Fault("definition.tokenEnvironment", Fault.Kind.WRONG_TYPE),
                        new Fault("definition.models", Fault.Kind.MISSING));
        assertThat(reading.unknown())
                .as("an unknown member below a key")
                .containsExactly("definition.provider.dialects");
        assertThat(reading.nulls())
                .as("a null below a key")
                .containsExactly("definition.provider.dialects");
    }

    @Test
    void nullForAnOptionalMemberIsNamedAtEveryDepth() {
        final Reading<DefinitionAnswer> reading =
                definition(
                        "",
                        ",\"version\":null,\"artifacts\":[{\"url\":\"u\",\"target\":\"t\",\"mode\":\"m\",\"sha256\":null}]");

        assertThat(reading.orThrow().definition().artifacts())
                .as("read as left out")
                .isEqualTo(
                        List.of(InstallArtifact.builder().url("u").target("t").mode("m").build()));
        assertThat(reading.nulls())
                .as("a digest sent as null must be seen")
                .containsExactlyInAnyOrder("definition.version", "definition.artifacts[0].sha256");
    }

    @Test
    void anMcpServerIsHandedOverWithItsTokenAndNoTextShowsIt() {
        final String base = "{\"token\":\"t\",\"credentialType\":\"c\",\"workspace\":\"w\"";
        final String server =
                "{\"name\":\"docs\",\"address\":\"http://gate/mcp\",\"token\":\"secret-of-docs\"}";
        for (final String json : List.of(base + "}", base + ",\"mcpServers\":[" + server + "]}")) {
            final ContainerSetupRequest request =
                    ContainerSetupRequest.read(Json.parseExact(json)).orThrow();
            assertThat(Json.write(request.toDocument()))
                    .as("nothing added or lost")
                    .isEqualTo(json);
            assertThat(request.toString())
                    .as("no token in a text")
                    .doesNotContain("secret-of-docs");
        }
        assertThat(McpServer.read(Json.parseExact(server)).orThrow().toString())
                .as("nor in the server's own")
                .doesNotContain("secret-of-docs");
    }
}
