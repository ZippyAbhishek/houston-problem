package com.twa.flights.api.catalog.service;

import com.twa.flights.api.catalog.dto.CityDTO;
import com.twa.flights.api.catalog.model.City;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.quickperf.junit5.QuickPerfTest;
import org.quickperf.jvm.allocation.AllocationUnit;
import org.quickperf.jvm.annotations.HeapSize;
import org.quickperf.jvm.annotations.JvmOptions;
import org.quickperf.jvm.annotations.MeasureHeapAllocation;
import org.quickperf.spring.sql.QuickPerfSqlConfig;
import org.quickperf.sql.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@Import(QuickPerfSqlConfig.class)
@QuickPerfTest
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class CityServiceTest {

    @Autowired
    JdbcTemplate jdbcTemplate;

    @BeforeEach
    @AfterEach
    void cleanUpTestCities() {
        jdbcTemplate.update("DELETE FROM city WHERE code IN ('TST', 'TS0', 'TS1', 'TS2', 'TS3', 'TS4')");
    }

    @Autowired
    CityService service;

    @Test
    @ExpectSelect(2) // Validate the number of queries that are executed
    @ExpectMaxQueryExecutionTime(thresholdInMilliSeconds = 2) // This check the duration of the execution of the query
    @AnalyzeSql
    @MeasureHeapAllocation
    @HeapSize(value = 60, unit = AllocationUnit.MEGA_BYTE)
    @JvmOptions("--add-opens java.base/java.lang=ALL-UNNAMED")
    void should_get_a_city() {
        CityDTO city = service.getByCode("BUE");

        assertAll(() -> assertNotNull(city), () -> assertEquals("BUE", city.getCode()));
    }

    @Test
    @ExpectInsert(1) // Validate the number of queries that are executed
    @ExpectSelect(1) // Validate the number of queries that are executed
    @ExpectMaxQueryExecutionTime(thresholdInMilliSeconds = 15) // This check the duration of the execution of the query
    @AnalyzeSql
    void should_insert_a_city() {

        CityDTO newCity = new CityDTO();
        newCity.setName("Test");
        newCity.setCode("TST");
        newCity.setTimeZone("America/Argentina/Buenos_Aires");

        CityDTO city = service.insert(newCity);

        assertAll(() -> assertNotNull(city), () -> assertEquals("TST", city.getCode()));
    }

    @Test
    @ExpectJdbcBatching(batchSize = 10)
    @ExpectInsert(1) // Validate the number of queries that are executed
    @ExpectSelect(5) // Validate the number of queries that are executed
    @ExpectMaxQueryExecutionTime(thresholdInMilliSeconds = 1) // This check the duration of the execution of the query
    @AnalyzeSql
    void should_insert_a_cities() {
        List<CityDTO> city = service.insert(getCities());

        assertAll(() -> assertNotNull(city), () -> assertEquals("TS0", city.get(0).getCode()));
    }

    private List<CityDTO> getCities() {
        List<CityDTO> cities = new ArrayList<>();

        for (int i = 0; i < 5; i++) {
            CityDTO newCity = new CityDTO();
            newCity.setName("Test");
            newCity.setCode("TS" + i);
            newCity.setTimeZone("America/Argentina/Buenos_Aires");

            cities.add(newCity);
        }

        return cities;
    }

}