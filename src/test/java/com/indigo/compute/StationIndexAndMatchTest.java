package com.indigo.compute;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.indigo.compute.extract.model.AircraftMaster;
import com.indigo.compute.extract.model.AssignmentSourceData;
import com.indigo.compute.extract.model.DeskAssignmentConfig;
import com.indigo.compute.index.model.AssignmentIndexSnapshot;
import com.indigo.compute.index.model.DeskAssignmentRule;
import com.indigo.compute.query.service.DefaultDeskQueryService;
import com.indigo.compute.query.strategy.AircraftRegistrationDeskMatchStrategy;
import com.indigo.compute.query.strategy.AircraftTypeDeskMatchStrategy;
import com.indigo.compute.query.strategy.StationDeskMatchStrategy;
import com.indigo.compute.transform.DefaultIndexGenerationService;
import com.indigo.compute.transform.builder.AircraftRegistrationIndexBuilder;
import com.indigo.compute.transform.builder.AircraftTypeIndexBuilder;
import com.indigo.compute.transform.builder.AircraftZoneIndexBuilder;
import com.indigo.compute.transform.builder.StationIndexBuilder;
import com.indigo.compute.transform.builder.ZoneIndexBuilder;
import com.indigo.model.event.FlightRoomDetails;

class StationIndexAndMatchTest {

    private static final TypeReference<Map<String, List<DeskAssignmentRule>>> RULE_INDEX =
            new TypeReference<>() { };
    private static final TypeReference<Map<String, String>> AIRCRAFT_ZONE_INDEX =
            new TypeReference<>() { };

    private ObjectMapper createObjectMapper() {
        return new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    }

    @Test
    void unwindsStationRulesSerializesLikeRedisAndMatchesCorrectly() throws Exception {
        DeskAssignmentConfig multiStationConfig = DeskAssignmentConfig.builder()
                .id("cfg-1")
                .deskId("DESK-MULTI")
                .deskName("Multi Station Desk")
                .subDepartmentId("SUB-1")
                .criteriaType("STATION")
                .selectedStations(List.of(
                        DeskAssignmentConfig.StationTerminalSelection.builder()
                                .iata(" del ")
                                .stationName("Delhi")
                                .terminalNames(List.of("T1", "Terminal-2"))
                                .build(),
                        DeskAssignmentConfig.StationTerminalSelection.builder()
                                .iata("BOM")
                                .stationName("Mumbai")
                                .terminalNames(List.of("T3"))
                                .build()))
                .createdAt(Instant.parse("2026-01-01T00:00:00Z"))
                .build();

        DeskAssignmentConfig wildcardDelConfig = DeskAssignmentConfig.builder()
                .id("cfg-2")
                .deskId("DESK-DEL-ALL")
                .deskName("Delhi All Terminals Desk")
                .criteriaType("STATION")
                .selectedStations(List.of(
                        DeskAssignmentConfig.StationTerminalSelection.builder()
                                .iata("DEL")
                                .stationName("Delhi")
                                .terminalNames(List.of())
                                .build()))
                .build();

        DefaultIndexGenerationService generationService = new DefaultIndexGenerationService(List.of(
                new StationIndexBuilder(),
                new AircraftRegistrationIndexBuilder(),
                new AircraftTypeIndexBuilder(),
                new ZoneIndexBuilder(),
                new AircraftZoneIndexBuilder()));

        AssignmentIndexSnapshot generated = generationService.generate(AssignmentSourceData.builder()
                .configs(List.of(multiStationConfig, wildcardDelConfig))
                .aircraftMasters(List.of())
                .build());

        ObjectMapper objectMapper = createObjectMapper();
        Jackson2JsonRedisSerializer<Object> redisSerializer =
                new Jackson2JsonRedisSerializer<>(objectMapper.copy(), Object.class);

        // Simulate Redis write (Jackson2JsonRedisSerializer) -> Redis read -> ObjectMapper.convertValue
        byte[] serializedBytes = redisSerializer.serialize(generated.getStationIndexes());
        assertNotNull(serializedBytes);
        String redisJson = objectMapper.writerWithDefaultPrettyPrinter()
                .writeValueAsString(objectMapper.readTree(serializedBytes));
        System.out.println("Saved Redis stationIndexes JSON:\n" + redisJson);

        Object rawRedisRead = redisSerializer.deserialize(serializedBytes);
        Map<String, List<DeskAssignmentRule>> deserializedStationIndex =
                objectMapper.convertValue(rawRedisRead, RULE_INDEX);

        assertFalse(redisJson.contains("selectedStations"), "selectedStations must not be serialized in Redis");
        assertEquals(Set.of("1", "2"), deserializedStationIndex.get("DEL").get(0).getNormalizedTerminalNames());
        assertEquals(Set.of(), deserializedStationIndex.get("DEL").get(1).getNormalizedTerminalNames());
        assertEquals(Set.of("3"), deserializedStationIndex.get("BOM").get(0).getNormalizedTerminalNames());

        AssignmentIndexSnapshot redisSnapshot = AssignmentIndexSnapshot.empty();
        redisSnapshot.setStationIndexes(deserializedStationIndex);

        DefaultDeskQueryService queryService = new DefaultDeskQueryService(
                room -> redisSnapshot,
                List.of(
                        new StationDeskMatchStrategy(),
                        new AircraftRegistrationDeskMatchStrategy(),
                        new AircraftTypeDeskMatchStrategy()));

        // Case 1: DEL Terminal 2 -> matches DESK-MULTI ("2") + DESK-DEL-ALL (wildcard)
        Set<String> delT2Desks = queryService.searchDesks(FlightRoomDetails.builder()
                .startStation("DEL")
                .startTerminal("T-2")
                .endStation("BLR")
                .endTerminal("T1")
                .build());
        System.out.println("DEL (T-2) -> BLR (T1) matched desks: " + delT2Desks);
        assertEquals(Set.of("DESK-MULTI", "DESK-DEL-ALL"), delT2Desks);

        // Case 2: DEL Terminal 3 -> only DESK-DEL-ALL matches DEL (not DESK-MULTI which is only T1/T2 for DEL!)
        Set<String> delT3Desks = queryService.searchDesks(FlightRoomDetails.builder()
                .startStation("DEL")
                .startTerminal("Terminal 3")
                .endStation("BLR")
                .endTerminal("T1")
                .build());
        System.out.println("DEL (Terminal 3) -> BLR (T1) matched desks: " + delT3Desks);
        assertEquals(Set.of("DESK-DEL-ALL"), delT3Desks);

        // Case 3: DEL missing terminal -> fallback returns ALL DEL rules (DESK-MULTI + DESK-DEL-ALL)
        Set<String> delNoTerminalDesks = queryService.searchDesks(FlightRoomDetails.builder()
                .startStation("DEL")
                .startTerminal(null)
                .build());
        System.out.println("DEL (no terminal) matched desks: " + delNoTerminalDesks);
        assertEquals(Set.of("DESK-MULTI", "DESK-DEL-ALL"), delNoTerminalDesks);

        // Case 4: BOM T3 -> matches DESK-MULTI unwound for BOM with {"3"}
        Set<String> bomT3Desks = queryService.searchDesks(FlightRoomDetails.builder()
                .startStation("HYD")
                .startTerminal("T1")
                .endStation("BOM")
                .endTerminal("3")
                .build());
        System.out.println("HYD (T1) -> BOM (3) matched desks: " + bomT3Desks);
        assertEquals(Set.of("DESK-MULTI"), bomT3Desks);
        assertTrue(deserializedStationIndex.containsKey("DEL") && deserializedStationIndex.containsKey("BOM"));
    }

    @Test
    void matchesTailAndZoneWithSingleDirectLookups() throws Exception {
        DeskAssignmentConfig tailConfig = DeskAssignmentConfig.builder()
                .id("cfg-tail")
                .deskId("DESK-TAIL-IVA")
                .criteriaType("TAIL")
                .selectedTails(List.of("VT-IVA"))
                .build();

        DeskAssignmentConfig zoneConfig = DeskAssignmentConfig.builder()
                .id("cfg-zone")
                .deskId("DESK-ZONE-NORTH")
                .criteriaType("ZONE")
                .selectedZones(List.of("NORTH"))
                .build();

        AircraftMaster master = AircraftMaster.builder()
                .zone("NORTH")
                .aircraftList(List.of(
                        AircraftMaster.AircraftSummary.builder().regNo(" vt-iva ").build()))
                .build();

        DefaultIndexGenerationService generationService = new DefaultIndexGenerationService(List.of(
                new StationIndexBuilder(),
                new AircraftRegistrationIndexBuilder(),
                new AircraftTypeIndexBuilder(),
                new ZoneIndexBuilder(),
                new AircraftZoneIndexBuilder()));

        AssignmentIndexSnapshot generated = generationService.generate(AssignmentSourceData.builder()
                .configs(List.of(tailConfig, zoneConfig))
                .aircraftMasters(List.of(master))
                .build());

        ObjectMapper objectMapper = createObjectMapper();
        Jackson2JsonRedisSerializer<Object> redisSerializer =
                new Jackson2JsonRedisSerializer<>(objectMapper.copy(), Object.class);

        byte[] zoneMapBytes = redisSerializer.serialize(generated.getAircraftZoneIndexes());
        assertNotNull(zoneMapBytes);
        Map<String, String> deserializedAircraftZone =
                objectMapper.convertValue(redisSerializer.deserialize(zoneMapBytes), AIRCRAFT_ZONE_INDEX);
        assertEquals(Map.of("VT-IVA", "NORTH"), deserializedAircraftZone);

        AssignmentIndexSnapshot redisSnapshot = AssignmentIndexSnapshot.empty();
        redisSnapshot.setAircraftRegistrationIndexes(generated.getAircraftRegistrationIndexes());
        redisSnapshot.setZoneIndexes(generated.getZoneIndexes());
        redisSnapshot.setAircraftZoneIndexes(deserializedAircraftZone);

        DefaultDeskQueryService queryService = new DefaultDeskQueryService(
                room -> redisSnapshot,
                List.of(
                        new StationDeskMatchStrategy(),
                        new AircraftRegistrationDeskMatchStrategy(),
                        new AircraftTypeDeskMatchStrategy()));

        Set<String> matchedDesks = queryService.searchDesks(FlightRoomDetails.builder()
                .aircraftRegistration("vt-iva")
                .build());
        assertEquals(Set.of("DESK-TAIL-IVA", "DESK-ZONE-NORTH"), matchedDesks);
    }

    @Test
    void matchesAircraftTypeWithPreNormalizedFlightTypeSet() throws Exception {
        DeskAssignmentConfig domesticA320 = DeskAssignmentConfig.builder()
                .id("cfg-type-dom")
                .deskId("DESK-A320-DOM")
                .criteriaType("AIRCRAFT_TYPE")
                .selectedAircraftTypes(List.of(" a320 "))
                .selectedFlightTypes(List.of(" domestic ", "charter"))
                .build();

        DeskAssignmentConfig wildcardA320 = DeskAssignmentConfig.builder()
                .id("cfg-type-all")
                .deskId("DESK-A320-ALL")
                .criteriaType("AIRCRAFT_TYPE")
                .selectedAircraftTypes(List.of("A320"))
                .selectedFlightTypes(List.of())
                .build();

        DefaultIndexGenerationService generationService = new DefaultIndexGenerationService(List.of(
                new StationIndexBuilder(),
                new AircraftRegistrationIndexBuilder(),
                new AircraftTypeIndexBuilder(),
                new ZoneIndexBuilder(),
                new AircraftZoneIndexBuilder()));

        AssignmentIndexSnapshot generated = generationService.generate(AssignmentSourceData.builder()
                .configs(List.of(domesticA320, wildcardA320))
                .aircraftMasters(List.of())
                .build());

        ObjectMapper objectMapper = createObjectMapper();
        Jackson2JsonRedisSerializer<Object> redisSerializer =
                new Jackson2JsonRedisSerializer<>(objectMapper.copy(), Object.class);

        byte[] serializedBytes = redisSerializer.serialize(generated.getAircraftTypeIndexes());
        assertNotNull(serializedBytes);
        Map<String, List<DeskAssignmentRule>> deserializedTypeIndex =
                objectMapper.convertValue(redisSerializer.deserialize(serializedBytes), RULE_INDEX);

        assertEquals(Set.of("DOMESTIC", "CHARTER"),
                deserializedTypeIndex.get("A320").get(0).getNormalizedFlightTypes());
        assertEquals(Set.of(),
                deserializedTypeIndex.get("A320").get(1).getNormalizedFlightTypes());

        AssignmentIndexSnapshot redisSnapshot = AssignmentIndexSnapshot.empty();
        redisSnapshot.setAircraftTypeIndexes(deserializedTypeIndex);

        DefaultDeskQueryService queryService = new DefaultDeskQueryService(
                room -> redisSnapshot,
                List.of(
                        new StationDeskMatchStrategy(),
                        new AircraftRegistrationDeskMatchStrategy(),
                        new AircraftTypeDeskMatchStrategy()));

        assertEquals(Set.of("DESK-A320-DOM", "DESK-A320-ALL"),
                queryService.searchDesks(FlightRoomDetails.builder()
                        .aircraftType("A320")
                        .flightType("Domestic")
                        .build()));

        assertEquals(Set.of("DESK-A320-ALL"),
                queryService.searchDesks(FlightRoomDetails.builder()
                        .aircraftType("A320")
                        .flightType("International")
                        .build()));

        assertEquals(Set.of("DESK-A320-ALL"),
                queryService.searchDesks(FlightRoomDetails.builder()
                        .aircraftType("A320")
                        .flightType(null)
                        .build()));
    }
}
