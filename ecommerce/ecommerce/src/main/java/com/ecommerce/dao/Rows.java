package com.ecommerce.dao;
import java.sql.*; import java.util.*;
final class Rows {
    static List<Object[]> read(PreparedStatement s) throws SQLException {
        try (var r = s.executeQuery()) {
            var out = new ArrayList<Object[]>(); int n = r.getMetaData().getColumnCount();
            while (r.next()) {
                var row = new Object[n];
                for (int i = 0; i < n; i++) row[i] = r.getObject(i + 1);
                out.add(row);
            }
            return out;
        }
    }
}
