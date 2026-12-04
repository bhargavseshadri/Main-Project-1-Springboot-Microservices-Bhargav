package com.bhargavspring.demoApp.springJdbcRelated.repo;

import com.bhargavspring.demoApp.springJdbcRelated.model.Alien;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Repository
public class AlienRepo {

    //we are getting the JdbcTemplate here
    public JdbcTemplate jdbcTemplate;

    public JdbcTemplate getJdbcTemplate() {
        return jdbcTemplate;
    }

    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void save(Alien alien) {

        //here we are writing the update query using the jdbcTemplate
        int rows = jdbcTemplate.update("INSERT INTO alien (id, name, tech) VALUES (?, ?, ?)",
                alien.getId(), alien.getName(), alien.getTech()); //replacing the ? in the query with actual values
        System.out.println("rows effected/updated : " + rows);
    }

    public List<Alien> findAll() {
        String sql = "select * from alien";


        //RowMapper executes mapRow based on the how many rows we have, executes one time for each row
        List<Alien> aliens = jdbcTemplate.query(sql, (rs, row) -> {
            Alien a = new Alien();
            a.setId(rs.getInt(1));
            a.setName(rs.getString(2));
            a.setTech(rs.getString(3));

            return a;
        });
        return aliens;

    }
}
