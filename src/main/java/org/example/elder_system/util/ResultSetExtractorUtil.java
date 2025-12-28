// ResultSetExtractorUtil.java
package org.example.elder_system.util;

import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.RowMapper;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ResultSetExtractorUtil {

    public static <T> ResultSetExtractor<List<T>> listExtractor(RowMapper<T> rowMapper) {
        return rs -> {
            List<T> results = new ArrayList<>();
            int rowNum = 0;
            while (rs.next()) {
                results.add(rowMapper.mapRow(rs, rowNum++));
            }
            return results;
        };
    }

    public static <T> ResultSetExtractor<T> singleExtractor(RowMapper<T> rowMapper) {
        return rs -> {
            if (rs.next()) {
                return rowMapper.mapRow(rs, 0);
            }
            return null;
        };
    }
}