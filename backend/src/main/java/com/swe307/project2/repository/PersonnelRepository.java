
package com.swe307.project2.repository;

import com.swe307.project2.dto.PersonnelResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class PersonnelRepository {

    private final JdbcTemplate jdbcTemplate;

    public PersonnelRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<PersonnelResponse> findAll() {
        String sql = """
                SELECT
                    e.empno,
                    e.ename AS employee_name,
                    e.job,
                    m.ename AS manager_name,
                    e.sal AS salary,
                    e.comm AS commission,
                    d.dname AS department_name
                FROM emp e
                LEFT JOIN emp m ON e.mgr = m.empno
                LEFT JOIN dept d ON e.deptno = d.deptno
                ORDER BY e.empno
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new PersonnelResponse(
                        rs.getInt("empno"),
                        rs.getString("employee_name"),
                        rs.getString("job"),
                        rs.getString("manager_name"),
                        rs.getInt("salary"),
                        rs.getObject("commission", Integer.class),
                        rs.getString("department_name")
                )
        );
    }

    public String findImageFilename(Integer employeeNumber) {
        String sql = "SELECT img FROM emp WHERE empno = ?";

        var results = jdbcTemplate.query(
                sql,
                (rs, rowNum) -> rs.getString("img"),
                employeeNumber
        );

        return results.isEmpty() ? null : results.get(0);
    }


    public boolean existsByEmployeeNumber(Integer employeeNumber) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM emp WHERE empno = ?",
                Integer.class,
                employeeNumber
        );

        return count != null && count > 0;
    }

    public int updateSalaryAndCommission(
            Integer employeeNumber,
            Integer salary,
            Integer commission
    ) {
        return jdbcTemplate.update(
                """
                UPDATE emp
                SET sal = ?, comm = ?
                WHERE empno = ?
                """,
                salary,
                commission,
                employeeNumber
        );
    }
}
