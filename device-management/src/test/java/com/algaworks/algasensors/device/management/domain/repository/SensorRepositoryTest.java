package com.algaworks.algasensors.device.management.domain.repository;

import com.algaworks.algasensors.device.management.domain.model.Sensor;
import com.algaworks.algasensors.device.management.domain.model.SensorId;
import io.hypersistence.tsid.TSID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:sensors;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class SensorRepositoryTest {

    @Autowired
    private SensorRepository sensorRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void savesSensorWithTsidIdentifier() {
        SensorId sensorId = new SensorId(TSID.from(1L));
        Sensor sensor = Sensor.builder()
                .id(sensorId)
                .name("sensor")
                .build();

        jdbcTemplate.update(
                "INSERT INTO SENSOR (ID, ENABLED, IP, LOCATION, MODEL, NAME, PROTOCOL) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)",
                2L, false, "127.0.0.1", "location", "model", "existing", "protocol");

        sensorRepository.saveAndFlush(sensor);

        assertThat(sensorRepository.findById(sensorId))
                .get()
                .extracting(savedSensor -> savedSensor.getId().getValue())
                .isEqualTo(sensorId.getValue());
        assertThat(jdbcTemplate.queryForObject(
                "SELECT DATA_TYPE FROM INFORMATION_SCHEMA.COLUMNS " +
                        "WHERE TABLE_NAME = 'SENSOR' AND COLUMN_NAME = 'ID'",
                String.class)).isEqualTo("BIGINT");
    }
}