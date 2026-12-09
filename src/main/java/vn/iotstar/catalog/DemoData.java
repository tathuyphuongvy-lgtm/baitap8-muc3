package vn.iotstar.catalog;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class DemoData implements ApplicationRunner {
    private final JdbcTemplate jdbc;
    private final CategoryRepository categories;

    public DemoData(JdbcTemplate jdbc, CategoryRepository categories) {
        this.jdbc = jdbc;
        this.categories = categories;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        jdbc.execute("create table if not exists demo_seed (id integer primary key)");
        if (Integer.valueOf(1).equals(jdbc.queryForObject("select count(*) from demo_seed", Integer.class))) {
            return;
        }
        if (categories.count() == 0) {
            categories.saveAll(List.of(new Category("Quần Áo Nam", null), new Category("Quần Áo Nữ", null)));
        }
        jdbc.update("insert into demo_seed (id) values (1)");
    }
}
