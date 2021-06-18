package es.gossan.intranet.sec.mapper;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import es.gossan.common.dto.app.it.intranet.UserIntranetDTO;
import es.gossan.intranet.config.db.SQLToken;

@Component("userIntranetMapperDAO")
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
public class UserIntranetMapper {

    // SQL
    private static final String SQL = "SELECT USERNAME, DATASOURCE FROM WEB_USERS";
    private static final String SQL_DELETE = "DELETE FROM WEB_USERS";
    private static final String SQL_INSERT = "INSERT INTO WEB_USERS (USERNAME, DATASOURCE) VALUES (?, ?)";
    private static final String SQL_UPDATE = "UPDATE WEB_USERS SET USERNAME = ?, DATASOURCE = ? WHERE USERNAME = ?";

    // MAPPERS
    private static final RowMapper<UserIntranetDTO> MAP_LIST_RESULT = (rs, index) -> {
        UserIntranetDTO dto = new UserIntranetDTO();

        dto.setUsername(rs.getString("USERNAME"));
        dto.setDatasource(rs.getString("DATASOURCE"));

        return dto;
    };

    // DEPENDECIES
    @Autowired
    private JdbcTemplate jdbcTemplateSecurity;

    public void save(UserIntranetDTO dto) throws DataAccessException {
        jdbcTemplateSecurity.update(SQL_INSERT, dto.getUsername(), dto.getDatasource());
    }

    public void update(String oldUserName, UserIntranetDTO dto) throws DataAccessException {
        jdbcTemplateSecurity.update(SQL_UPDATE, dto.getUsername(), dto.getDatasource(), oldUserName);
    }

    public void delete(UserIntranetDTO dto) throws DataAccessException {
        StringBuilder sql = new StringBuilder();

        sql.append(SQL_DELETE);
        sql.append(SQLToken.WHERE);
        sql.append("1=1");

        if (dto.getUsername() != null) {
            sql.append(SQLToken.AND).append("USERNAME").append(SQLToken.IGUAL).append("'").append(dto.getUsername()).append("'");
        }

        jdbcTemplateSecurity.execute(sql.toString());
    }

    public List<UserIntranetDTO> find(UserIntranetDTO criteria) throws DataAccessException {
        StringBuilder sql = new StringBuilder();

        sql.append(SQL);
        sql.append(SQLToken.WHERE);
        sql.append("1=1");

        if (criteria.getUsername() != null) {
            sql.append(SQLToken.AND).append("USERNAME").append(SQLToken.IGUAL).append("'").append(criteria.getUsername()).append("'");
        }

        return jdbcTemplateSecurity.query(sql.toString(), MAP_LIST_RESULT);
    }
}
