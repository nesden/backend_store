package com.example.security.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class OrderRepository {
    @Autowired
    private JdbcTemplate jdbcTemplate;


    private static final String ITEMS_TABLE = "items";
    private static final String FAVORITE_TABLE = "favorite_to_users";
    private static final String ORDER_TABLE = "orders";
    private static final String ORDER_ITEMS_TABLE = "order_items";


//    public static int calculatePrice(String username, Integer orderId) {
//
//        String sql = String.format("""
//                    SELECT SUM(oi.price * oi.amount)
//                    FROM %s oi
//                    JOIN %s o ON oi.order_id = o.id
//                    WHERE o.user_username = ? AND o.id = ?
//                """, ORDER_ITEMS_TABLE, ORDER_TABLE);
//
////        String sql = String.format("SELECT SUM(oi.price * oi.amount) FROM %s oi JOIN %s o ON oi.order_id = o.id WHERE o.user_username = ?", ORDER_ITEMS_TABLE, ORDER_TABLE);
//        Integer totalPrice = jdbcTemplate.queryForObject(sql, Integer.class, username, orderId);
//        totalPrice = totalPrice != null ? totalPrice : 0;
//
//        return totalPrice;
//    }

}
