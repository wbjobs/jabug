package info.xiaomo.multiplesource.controller;

import info.xiaomo.core.base.Result;
import info.xiaomo.multiplesource.sql.Sql;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 把今天最好的表现当作明天最新的起点．．～
 * いま 最高の表現 として 明日最新の始発．．～
 * Today the best performance  as tomorrow newest starter!

 *
 * @author : xiaomo
 * github: https://github.com/houko
 * email: xiaomo@xiaomo.info
 * <p>
 * Date: 2016/11/16 10:45
 * Description: 用户实体类
 * Copyright(©) 2015 by xiaomo.
 **/

@RestController
public class MultipleSourceController {
    private final JdbcTemplate jdbcTemplate1;

    private final JdbcTemplate jdbcTemplate2;

    /**
     * 是否在首次访问接口时清空 user 表。默认 false，避免生产环境误删数据。
     * 仅在需要重置演示数据时，通过配置 multiplesource.clean-user-on-init=true 开启。
     */
    private final boolean cleanUserOnInit;

    /** 保证清理脚本最多只执行一次。 */
    private final AtomicBoolean initialized = new AtomicBoolean(false);

    @Autowired
    public MultipleSourceController(@Qualifier("primaryJdbcTemplate") JdbcTemplate jdbcTemplate1,
                                    @Qualifier("secondaryJdbcTemplate") JdbcTemplate jdbcTemplate2,
                                    @Value("${multiplesource.clean-user-on-init:false}") boolean cleanUserOnInit) {
        this.jdbcTemplate1 = jdbcTemplate1;
        this.jdbcTemplate2 = jdbcTemplate2;
        this.cleanUserOnInit = cleanUserOnInit;
    }

    /**
     * 按需执行一次性的数据清理：只有当开关开启时才会清空 user 表，
     * 并通过 CAS 保证在多次/并发请求下也只执行一次。
     */
    private void ensureInitialized() {
        if (cleanUserOnInit && initialized.compareAndSet(false, true)) {
            jdbcTemplate1.update(Sql.dropUser);
            jdbcTemplate2.update(Sql.dropUser);
        }
    }


    @RequestMapping("/")
    public Result index() {
        // 按需执行一次性初始化（默认关闭，不会动生产数据）
        ensureInitialized();
        // 往第一个数据源中插入两条数据
        jdbcTemplate1.update(Sql.addUser, "xiaomo", 20);
        jdbcTemplate2.update(Sql.addUser, "xiaoming", 30);

        int count1 = jdbcTemplate1.queryForObject(Sql.selectUser, Integer.class);
        int count2 = jdbcTemplate2.queryForObject(Sql.selectUser, Integer.class);
        return new Result<>(new Object[]{count1, count2});
    }
}
