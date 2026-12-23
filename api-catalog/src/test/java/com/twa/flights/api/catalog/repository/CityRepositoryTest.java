package com.twa.flights.api.catalog.repository;

import com.twa.flights.api.catalog.model.City;
import org.junit.jupiter.api.Test;
import org.quickperf.junit5.QuickPerfTest;
import org.quickperf.spring.sql.QuickPerfSqlConfig;
import org.quickperf.sql.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@Import(QuickPerfSqlConfig.class)
@QuickPerfTest
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class CityRepositoryTest {

    @Autowired
    CityRepository repository;

    @Test
    @ExpectSelect(1) // Validate the number of queries that are executed
    @ExpectMaxQueryExecutionTime(thresholdInMilliSeconds = 2) // This check the duration of the execution of the query
    @AnalyzeSql
    void should_get_a_city() {
        Optional<City> city = repository.findByCode("BUE");

        assertAll(() -> assertTrue(city.isPresent()), () -> assertEquals("BUE", city.get().getCode()));
    }

    @Test
    @ExpectInsert(1) // Validate the number of queries that are executed
    @ExpectMaxQueryExecutionTime(thresholdInMilliSeconds = 10) // This check the duration of the execution of the query
    @AnalyzeSql
    void should_insert_a_city() {

        City newCity = new City();
        newCity.setName("Test");
        newCity.setCode("TST");
        newCity.setTimeZone("America/Argentina/Buenos_Aires");

        City city = repository.save(newCity);

        assertAll(() -> assertNotNull(city), () -> assertNotNull(city.getId()),
                () -> assertEquals("TST", city.getCode()));
    }

}