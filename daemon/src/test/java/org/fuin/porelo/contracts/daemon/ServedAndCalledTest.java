package org.fuin.porelo.contracts.daemon;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.fuin.porelo.contracts.daemon.clearance.ClearanceClient;
import org.fuin.porelo.contracts.daemon.clearance.ClearanceRoutes;
import org.fuin.porelo.contracts.daemon.clearance.ClearanceServer;
import org.fuin.porelo.contracts.daemon.clearance.ReportAnswer;
import org.fuin.porelo.contracts.daemon.clearance.ReportRequest;
import org.fuin.porelo.contracts.daemon.clearance.SubscribeAnswer;
import org.fuin.porelo.contracts.daemon.clearance.SubscribeRequest;
import org.fuin.porelo.contracts.daemon.clearance.VerdictAnswer;
import org.fuin.porelo.contracts.daemon.clearance.VerdictRequest;
import org.fuin.porelo.contracts.daemon.common.Failed;
import org.fuin.porelo.contracts.daemon.events.Event;
import org.fuin.porelo.contracts.daemon.events.EventsAnswer;
import org.fuin.porelo.contracts.daemon.events.EventsClient;
import org.fuin.porelo.contracts.daemon.events.EventsRequest;
import org.fuin.porelo.contracts.daemon.events.EventsRoutes;
import org.fuin.porelo.contracts.daemon.events.EventsServer;
import org.fuin.porelo.contracts.daemon.events.VerifyEventsAnswer;
import org.fuin.porelo.contracts.daemon.events.VerifyEventsRequest;
import org.fuin.porelo.contracts.http.Allowed;
import org.fuin.porelo.contracts.http.Answers;
import org.fuin.porelo.contracts.http.Call;
import org.fuin.porelo.contracts.http.Guard;
import org.fuin.porelo.contracts.http.HttpClient;
import org.fuin.porelo.contracts.http.HttpServer;
import org.fuin.porelo.contracts.http.InvalidParameter;
import org.fuin.porelo.contracts.http.Limits;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

/** Two generated contracts on one socket, served and called by what was generated for them. */
@Timeout(30)
class ServedAndCalledTest {

    private static final Limits SOON = Limits.within(Duration.ofSeconds(10));

    /** Answers with what was asked, and refuses one instant. */
    private static final class Log implements EventsServer {

        @Override
        public EventsAnswer events(final Call<EventsRequest> call) {
            final String since = String.valueOf(call.request().since());
            if (since.equals("never")) {
                throw new InvalidParameter("since");
            }
            return new EventsAnswer(
                    List.of(new Event(since, "approved", "p", "t", "gr\u00fc\u00df", "h", "")));
        }

        @Override
        public VerifyEventsAnswer verifyEvents(final Call<VerifyEventsRequest> call) {
            return new VerifyEventsAnswer(true, 1, 0, List.of(), List.of(), true, 0);
        }
    }

    /** Streams two connections and then ends as it is told. */
    private record Shield(boolean fails) implements ClearanceServer {

        @Override
        public ReportAnswer report(final Call<ReportRequest> call) {
            throw new IllegalStateException("not asked here");
        }

        @Override
        public void subscribe(
                final Call<SubscribeRequest> call, final Answers<? super SubscribeAnswer> answers)
                throws java.io.IOException {
            answers.more(to("a.example"));
            answers.more(to("b.example"));
            if (fails) {
                throw new IllegalStateException("the hub is gone");
            }
            answers.last(to("c.example"));
        }

        @Override
        public VerdictAnswer verdict(final Call<VerdictRequest> call) {
            return VerdictAnswer.builder().ok(true).build();
        }

        private static SubscribeAnswer to(final String destination) {
            return SubscribeAnswer.builder()
                    .destination(destination)
                    .protocol("tcp")
                    .port(443)
                    .build();
        }
    }

    private static HttpServer serving(final Path dir, final boolean fails) throws Exception {
        final HttpServer server =
                HttpServer.bind(
                        HttpServer.Settings.of(
                                dir.resolve("d.sock"),
                                List.of(
                                        EventsRoutes.of(
                                                new Log(), each -> Allowed.OWNER, Guard.none()),
                                        ClearanceRoutes.of(
                                                new Shield(fails),
                                                each -> Allowed.OWNER,
                                                Guard.none()))));
        Thread.ofPlatform().daemon().start(server);
        return server;
    }

    private static HttpClient calling(final HttpServer server) {
        return HttpClient.of(new HttpClient.Settings(server.socket(), Duration.ofSeconds(5), null));
    }

    @Test
    void twoContractsShareAConnectionAndAStreamLeavesItUsable(@TempDir final Path dir)
            throws Exception {
        try (HttpServer server = serving(dir, false);
                HttpClient http = calling(server)) {
            final List<String> seen = new ArrayList<>();
            final SubscribeAnswer last =
                    new ClearanceClient(http)
                            .subscribe(
                                    new SubscribeRequest(),
                                    SOON,
                                    each -> seen.add(each.value().destination()));

            assertThat(seen)
                    .as("each answer in its order")
                    .containsExactly("a.example", "b.example");
            assertThat(last).extracting(SubscribeAnswer::destination).isEqualTo("c.example");
            assertThat(
                            new EventsClient(http)
                                    .events(EventsRequest.builder().since("now").build(), SOON)
                                    .events())
                    .as("another contract's call after the stream, on the same connection")
                    .singleElement()
                    .satisfies(
                            event -> {
                                assertThat(event.at()).isEqualTo("now");
                                assertThat(event.detail()).isEqualTo("gr\u00fc\u00df");
                            });
        }
    }

    @Test
    void anErrorAfterTheFirstEventArrivesAsTheContractsOwn(@TempDir final Path dir)
            throws Exception {
        try (HttpServer server = serving(dir, true);
                HttpClient http = calling(server)) {
            final List<String> seen = new ArrayList<>();

            assertThatThrownBy(
                            () ->
                                    new ClearanceClient(http)
                                            .subscribe(
                                                    new SubscribeRequest(),
                                                    SOON,
                                                    each -> seen.add(each.value().destination())))
                    .as("a stream that failed must never look like one that ended")
                    .isInstanceOfSatisfying(
                            Failed.class,
                            ex -> assertThat(ex.message()).contains("the hub is gone"));
            assertThat(seen).hasSize(2);
        }
    }

    @Test
    void aRefusedMemberIsNamedToTheCaller(@TempDir final Path dir) throws Exception {
        try (HttpServer server = serving(dir, false);
                HttpClient http = calling(server)) {
            assertThatThrownBy(
                            () -> new EventsClient(http).events(new EventsRequest("never"), SOON))
                    .hasMessageContaining("InvalidParameter");
        }
    }
}
