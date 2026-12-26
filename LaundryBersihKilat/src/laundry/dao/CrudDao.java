package laundry.dao;

import java.sql.Connection;
import java.sql.SQLException;

public interface CrudDao<T, ID> extends BaseDao<T, ID> {
    boolean update(Connection c, T entity) throws SQLException;
    boolean deleteById(Connection c, ID id) throws SQLException;
}
