package love.broccolai.corn.migration;

import java.sql.Connection;
import java.sql.SQLException;
import org.jspecify.annotations.NullMarked;

@NullMarked
@FunctionalInterface
public interface Migration {

    void apply(Connection connection) throws SQLException;
}
