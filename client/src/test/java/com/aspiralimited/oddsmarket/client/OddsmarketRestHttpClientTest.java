package com.aspiralimited.oddsmarket.client;

import com.aspiralimited.oddsmarket.api.v4.rest.dto.BookmakerDto;
import com.aspiralimited.oddsmarket.api.v4.rest.dto.CountryDto;
import com.aspiralimited.oddsmarket.api.v4.rest.dto.InternalEventDto;
import com.aspiralimited.oddsmarket.api.v4.rest.dto.LeagueDto;
import com.aspiralimited.oddsmarket.api.v4.rest.dto.MarketAndBetTypeDto;
import com.aspiralimited.oddsmarket.api.v4.rest.dto.MarketDto;
import com.aspiralimited.oddsmarket.api.v4.rest.dto.PlayerDto;
import com.aspiralimited.oddsmarket.api.v4.rest.dto.SportDto;
import com.aspiralimited.oddsmarket.api.v4.rest.dto.period.PeriodDto;
import com.aspiralimited.oddsmarket.api.v4.rest.dto.period.SportPeriodsDto;
import com.aspiralimited.oddsmarket.client.v4.rest.OddsmarketRestHttpClient;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import lombok.SneakyThrows;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.zip.GZIPOutputStream;

class OddsmarketRestHttpClientTest {
    static final int WIREMOCK_PORT = 33456;
    static final String WIREMOCK_BASE_URL = "http://localhost:" + WIREMOCK_PORT;
    private static WireMockServer wireMockServer;

    final OddsmarketRestHttpClient oddsmarketRestHttpClient = new OddsmarketRestHttpClient(WIREMOCK_BASE_URL, WIREMOCK_BASE_URL, 500);

    @BeforeAll
    static void setup() {
        wireMockServer = new WireMockServer(WireMockConfiguration.options().port(WIREMOCK_PORT).gzipDisabled(true));
        wireMockServer.start();
        WireMock.configureFor(WIREMOCK_PORT);
    }

    @AfterAll
    static void cleanup() {
        wireMockServer.stop();
    }

    @BeforeEach
    void resetStubsAndRequestJournal() {
        WireMock.reset();
    }

    @SneakyThrows
    @Test
    void shouldParseBookmakersResponse() {
        makeWiremockStub("/v4/bookmakers", "/rest-response-samples/bookmakers.json");

        List<BookmakerDto> actual = oddsmarketRestHttpClient.getBookmakers().get();
        Assertions.assertFalse(actual.isEmpty());
    }

    @SneakyThrows
    @Test
    void shouldParseMarketAndBetTypesResponse() {
        makeWiremockStub("/v4/market_and_bet_types", "/rest-response-samples/market_and_bet_types.json");

        List<MarketAndBetTypeDto> actual = oddsmarketRestHttpClient.getMarketAndBetTypes().get();
        Assertions.assertFalse(actual.isEmpty());
    }

    @SneakyThrows
    @Test
    void shouldParseMarketsResponse() {
        makeWiremockStub("/v4/markets", "/rest-response-samples/markets.json");

        List<MarketDto> actual = oddsmarketRestHttpClient.getMarkets().get();
        Assertions.assertFalse(actual.isEmpty());
    }

    @SneakyThrows
    @Test
    void shouldParseSportsResponse() {
        makeWiremockStub("/v4/sports", "/rest-response-samples/sports.json");

        List<SportDto> actual = oddsmarketRestHttpClient.getSports().get();
        Assertions.assertFalse(actual.isEmpty());
    }

    @SneakyThrows
    @Test
    void shouldParsePeriodNameResponse() {
        makeWiremockStub("/v4/periodName?identifier=0&sportId=6", "/rest-response-samples/periodName.txt");

        String actual = oddsmarketRestHttpClient.getPeriodName((short) 0, (short) 6).get();
        Assertions.assertEquals("regular time", actual);
    }

    @SneakyThrows
    @Test
    void shouldParseInternalEventsResponse() {
        makeWiremockStub("/v4/internal_events/374092363,374518899", "/rest-response-samples/internal_events.json");

        List<InternalEventDto> actual = oddsmarketRestHttpClient.getInternalEvents(List.of(374092363L, 374518899L)).get();
        Assertions.assertEquals(2, actual.size());
    }

    @SneakyThrows
    @Test
    void shouldParseLeaguesResponse() {
        makeWiremockStub("/v4/leagues/5944,8719", "/rest-response-samples/leagues.json");

        List<LeagueDto> actual = oddsmarketRestHttpClient.getLeagues(List.of(5944L, 8719L)).get();
        Assertions.assertEquals(2, actual.size());
    }

    @SneakyThrows
    @Test
    void shouldParseCountriesResponse() {
        List<CountryDto> expected = List.of(
                new CountryDto(2, "Italy", "it", "ITA", "italy"),
                new CountryDto(3, "Brazil", "br", "BRA", "brazil")
        );
        makeWiremockStub("/v4/countries?sportId=7", "/rest-response-samples/countries.json");

        List<CountryDto> actual = oddsmarketRestHttpClient.getCountries((short) 7).get();
        Assertions.assertEquals(expected, actual);
    }

    @SneakyThrows
    @Test
    void shouldParsePlayersResponse() {
        makeWiremockStub("/v4/players/3654837", "/rest-response-samples/players.json");

        List<PlayerDto> actual = oddsmarketRestHttpClient.getPlayers(List.of(3654837L)).get();
        Assertions.assertEquals(1, actual.size());
    }

    @SneakyThrows
    @Test
    void shouldParseSportPeriodsResponse() {
        SportPeriodsDto expected = new SportPeriodsDto(
                List.of(
                        new SportPeriodsDto.SportEntry(
                                (short) 4,
                                List.of(
                                        new PeriodDto((short) -200, "To Win Outright", null, null),
                                        new PeriodDto((short) -100, "To Qualify", null, null),
                                        new PeriodDto((short) 0, "Regular time", null, null),
                                        new PeriodDto((short) 1, "1st Half", (short) 2, null),
                                        new PeriodDto((short) 2, "2nd Half", null, null)
                                )
                        ),
                        new SportPeriodsDto.SportEntry(
                                (short) 41,
                                List.of(
                                        new PeriodDto((short) -1, "Full time with overtimes", null, null),
                                        new PeriodDto((short) 0, "Regular time", null, null),
                                        new PeriodDto((short) 1, "1st Quarter", (short) 2, (short) 10),
                                        new PeriodDto((short) 2, "2nd Quarter", (short) 3, (short) 10),
                                        new PeriodDto((short) 3, "3rd Quarter", (short) 4, (short) 20),
                                        new PeriodDto((short) 4, "4th Quarter", null, (short) 20),
                                        new PeriodDto((short) 10, "1st Half", (short) 20, null),
                                        new PeriodDto((short) 20, "2nd Half", null, null)
                                )
                        )
                )
        );

        makeWiremockStub("/v4/periods?sportId=4&sportId=41", "/rest-response-samples/sport_periods.json");

        SportPeriodsDto periods = oddsmarketRestHttpClient.getPeriods(List.of((short) 4, (short) 41)).get();

        Assertions.assertEquals(expected, periods);
    }

    @SneakyThrows
    @Test
    void shouldRequestGzipEncodedResponse() {
        makeWiremockStub("/v4/sports", "/rest-response-samples/sports.json");

        oddsmarketRestHttpClient.getSports().get();

        WireMock.verify(1, WireMock.getRequestedFor(WireMock.urlEqualTo("/v4/sports"))
                .withHeader("Accept-Encoding", WireMock.equalTo("gzip")));
    }

    @SneakyThrows
    @Test
    void shouldDecompressGzipEncodedJsonResponse() {
        makeGzipWiremockStub("/v4/bookmakers", "/rest-response-samples/bookmakers.json", "application/json");

        List<BookmakerDto> actual = oddsmarketRestHttpClient.getBookmakers().get();
        Assertions.assertFalse(actual.isEmpty());
    }

    @SneakyThrows
    @Test
    void shouldDecompressGzipEncodedTextResponse() {
        makeGzipWiremockStub("/v4/periodName?identifier=0&sportId=6", "/rest-response-samples/periodName.txt", "text/plain");

        String actual = oddsmarketRestHttpClient.getPeriodName((short) 0, (short) 6).get();
        Assertions.assertEquals("regular time", actual);
    }

    @Test
    void shouldDecodeGzipEncodedErrorResponseBody() {
        byte[] errorBody = "{\"error\":\"internal\"}".getBytes(StandardCharsets.UTF_8);
        makeGzipWiremockStub("/v4/markets", 500, errorBody, "application/json");

        ExecutionException exception = Assertions.assertThrows(ExecutionException.class,
                () -> oddsmarketRestHttpClient.getMarkets().get());

        String message = exception.getCause().getMessage();
        Assertions.assertTrue(message.contains("Invalid HTTP response code: 500"), message);
        Assertions.assertTrue(message.contains("{\"error\":\"internal\"}"), message);
    }

    @Test
    void shouldReportHttpStatusWhenGzipEncodedBodyIsMalformed() {
        byte[] notGzip = "<html>Bad Gateway</html>".getBytes(StandardCharsets.UTF_8);
        makeGzipHeaderWiremockStub("/v4/markets", 502, notGzip, "text/html");

        ExecutionException exception = Assertions.assertThrows(ExecutionException.class,
                () -> oddsmarketRestHttpClient.getMarkets().get());

        Throwable cause = exception.getCause();
        Assertions.assertTrue(cause instanceof UncheckedIOException, String.valueOf(cause));
        Assertions.assertTrue(cause.getMessage().contains("HTTP response code: 502"), cause.getMessage());
    }

    private void makeWiremockStub(String url, String filename) {
        WireMock.stubFor(
                WireMock.get(url)
                        .willReturn(
                                WireMock.aResponse()
                                        .withStatus(200)
                                        .withHeader("Content-Type", "application/json")
                                        .withBody(readResource(filename))
                        )
        );
    }

    private void makeGzipWiremockStub(String url, String filename, String contentType) {
        makeGzipWiremockStub(url, 200, readResource(filename), contentType);
    }

    @SneakyThrows
    private void makeGzipWiremockStub(String url, int status, byte[] body, String contentType) {
        ByteArrayOutputStream compressed = new ByteArrayOutputStream();
        try (GZIPOutputStream gzipOutputStream = new GZIPOutputStream(compressed)) {
            gzipOutputStream.write(body);
        }
        makeGzipHeaderWiremockStub(url, status, compressed.toByteArray(), contentType);
    }

    private void makeGzipHeaderWiremockStub(String url, int status, byte[] body, String contentType) {
        WireMock.stubFor(
                WireMock.get(url)
                        .willReturn(
                                WireMock.aResponse()
                                        .withStatus(status)
                                        .withHeader("Content-Type", contentType)
                                        .withHeader("Content-Encoding", "gzip")
                                        .withBody(body)
                        )
        );
    }

    @SneakyThrows
    private byte[] readResource(String filename) {
        return getClass().getResourceAsStream(filename).readAllBytes();
    }


}
