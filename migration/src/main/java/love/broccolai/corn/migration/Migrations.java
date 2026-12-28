package love.broccolai.corn.migration;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import javax.sql.DataSource;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class Migrations {

    private final String table;
    private final Function<String, String> resolver;
    private final List<Version> versions = new ArrayList<>();

    private Migrations(final String table, final Function<String, String> resolver) {
        if (!table.matches("[a-zA-Z_][a-zA-Z0-9_]*")) {
            throw new IllegalArgumentException("Invalid migration table: " + table);
        }

        this.table = table;
        this.resolver = resolver;
    }

    public static Migrations create(final String table) {
        return create(table, Function.identity());
    }

    public static Migrations create(final String table, final Function<String, String> resolver) {
        return new Migrations(table, resolver);
    }

    public Migrations version(final int number, final String script) {
        return this.version(number, connection -> {
            try (Statement statement = connection.createStatement()) {
                statement.execute(this.resolver.apply(script));
            }
        });
    }

    public Migrations version(final int number, final Migration migration) {
        if (number <= this.latestVersion()) {
            throw new IllegalArgumentException("Migration versions must increase: " + number);
        }

        this.versions.add(new Version(number, migration));

        return this;
    }

    public void migrate(final DataSource dataSource) {
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);

            try {
                this.migrate(connection);
                connection.commit();
            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Failed to migrate " + this.table, exception);
        }
    }

    private void migrate(final Connection connection) throws SQLException {
        boolean postgres = connection.getMetaData().getDatabaseProductName().equals("PostgreSQL");

        try (Statement statement = connection.createStatement()) {
            if (postgres) {
                statement.execute("SELECT pg_advisory_xact_lock(hashtext('" + this.table + "'))");
            }

            int current = this.currentVersion(statement);

            if (current > this.latestVersion()) {
                throw new IllegalStateException(this.table + " is already at version " + current);
            }

            for (Version version : this.versions) {
                if (version.number() <= current) {
                    continue;
                }

                version.migration().apply(connection);
                statement.executeUpdate("UPDATE " + this.table + " SET version = " + version.number());
            }
        }
    }

    private int currentVersion(final Statement statement) throws SQLException {
        statement.execute("CREATE TABLE IF NOT EXISTS " + this.table + " (version INT NOT NULL)");

        try (ResultSet result = statement.executeQuery("SELECT version FROM " + this.table)) {
            if (result.next()) {
                return result.getInt(1);
            }
        }

        statement.executeUpdate("INSERT INTO " + this.table + " (version) VALUES (0)");

        return 0;
    }

    private int latestVersion() {
        return this.versions.isEmpty() ? 0 : this.versions.getLast().number();
    }

    private record Version(int number, Migration migration) {
    }
}
