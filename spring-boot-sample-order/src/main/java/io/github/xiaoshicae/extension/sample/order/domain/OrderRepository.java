package io.github.xiaoshicae.extension.sample.order.domain;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.namedparam.BeanPropertySqlParameterSource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.Types;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class OrderRepository {

    private final JdbcClient jdbc;

    public void insert(Order order) {
        BeanPropertySqlParameterSource params = new BeanPropertySqlParameterSource(order);
        params.registerSqlType("status", Types.VARCHAR);        // 枚举存成名字
        jdbc.sql("""
                        insert into orders (id, biz_code, user_id, member_level, channel, group_id,
                                            amount, freight, discount, status, created_at)
                        values (:id, :bizCode, :userId, :memberLevel, :channel, :groupId,
                                :amount, :freight, :discount, :status, :createdAt)
                        """)
                .paramSource(params)
                .update();
    }

    public Order get(String id) {
        return jdbc.sql("select * from orders where id = ?").param(id).query(Order.class).optional()
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    public List<Order> findUnpaid() {
        return jdbc.sql("select * from orders where status = 'CREATED' order by created_at").query(Order.class).list();
    }

    /**
     * 订单处于 from 状态时才更新，重复支付、支付和关单同时发生时只有一个成功
     */
    public void changeStatus(Order order, OrderStatus from, OrderStatus to) {
        int updated = jdbc.sql("update orders set status = ?, warehouse = ? where id = ? and status = ?")
                .params(to.name(), order.getWarehouse(), order.getId(), from.name())
                .update();
        if (updated == 0) {
            throw new OrderRejectedException("订单不是 " + from + " 状态");
        }
        order.setStatus(to);
    }

    public String memberLevelOf(String userId) {
        return jdbc.sql("select level from member where user_id = ?").param(userId).query(String.class).optional()
                .orElse("NORMAL");
    }
}
