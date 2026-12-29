package ch.hslu.enlab.enlab_app.adapter.out.persistence;

import ch.hslu.enlab.enlab_app.application.port.out.BuildingAddressBatchPersistencePort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.PreparedStatement;
import java.util.List;

@Component
public class BuildingAddressBatchPersistenceAdapter
        implements BuildingAddressBatchPersistencePort {

    private final JdbcTemplate jdbcTemplate;

    public BuildingAddressBatchPersistenceAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void deleteAll() {
        jdbcTemplate.update(
                "TRUNCATE TABLE building_address RESTART IDENTITY"
        );
    }

    @Override
    public void saveBatch(List<BuildingAddressBatchRow> batch) {

        String sql = """
                INSERT INTO building_address
                    (egaid, street, house_number, zip_code, city, canton, bfs_nr)
                VALUES
                    (?, ?, ?, ?, ?, ?, ?)
                """;

        jdbcTemplate.batchUpdate(
                sql,
                batch,
                batch.size(),
                this::setPreparedStatementValues
        );
    }

    private void setPreparedStatementValues(
            PreparedStatement ps,
            BuildingAddressBatchRow row
    ) throws java.sql.SQLException {

        if (row.egaid() == null) {
            ps.setNull(1, java.sql.Types.INTEGER);
        } else {
            ps.setInt(1, row.egaid());
        }

        ps.setString(2, row.street());
        ps.setString(3, row.houseNumber());
        ps.setString(4, row.zipCode());
        ps.setString(5, row.city());
        ps.setString(6, row.canton());

        if (row.bfsNr() == null) {
            ps.setNull(7, java.sql.Types.INTEGER);
        } else {
            ps.setInt(7, row.bfsNr());
        }
    }
}