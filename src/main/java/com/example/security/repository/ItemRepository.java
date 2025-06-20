package com.example.security.repository;

import com.example.security.model.CustomUser;
import com.example.security.model.Item;
import com.example.security.model.Order;
import com.example.security.model.OrderItem;
import com.example.security.repository.mapper.ItemMapper;
import com.example.security.repository.mapper.OrderItemsMapper;
import com.example.security.repository.mapper.OrderMapper;
import com.example.security.repository.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public class ItemRepository {
    @Autowired
    private JdbcTemplate jdbcTemplate;
    //    @Autowired
//    private Order order;
    private static final String USERS_TABLE = "users";
    private static final String ITEMS_TABLE = "items";
    private static final String FAVORITE_TABLE = "favorite_to_users";
    private static final String ORDER_TABLE = "orders";
    private static final String ORDER_ITEMS_TABLE = "order_items";

    public Item findById(int itemId) {
        String sql = String.format("SELECT * FROM %s WHERE id = ?", ITEMS_TABLE);
        return jdbcTemplate.queryForObject(sql, new ItemMapper(), itemId);
    }

    public List<Item> findAllItems() {
        String sql = String.format("SELECT * FROM %s", ITEMS_TABLE);
        return jdbcTemplate.query(sql, new ItemMapper());
    }

    public List<Item> searchByName(String searchBar) {
        //will happen when searching for an item
//        if (searchBar.trim().isEmpty()){
//        }
        System.out.println(searchBar);
        String sql = String.format("SELECT * FROM %s WHERE name LIKE ?", ITEMS_TABLE);
        return jdbcTemplate.query(sql, new ItemMapper(), "%" + searchBar + "%");

    }

    public String addToFavorites(String username, int itemId) {
        //will happen when add to favorites is pressed
        String sql = String.format("INSERT INTO %s (user_username,item_id)" +
                "VALUES(?, ?)", FAVORITE_TABLE);
        jdbcTemplate.update(sql, username, itemId);
        return "was added to favorites successfully";
    }

    public List<Item> findAllFavorites(String username) {
        String sql = String.format("SELECT * FROM %s WHERE user_username=?", FAVORITE_TABLE);
        return jdbcTemplate.query(sql, new ItemMapper(), username);
    }

    public List<OrderItem> addItemsToOrder(int itemId, String username) {
        String userFinder = String.format("SELECT * FROM %s WHERE username=? ", USERS_TABLE);
        CustomUser user = jdbcTemplate.queryForObject(userFinder, new UserMapper(), username);


        String itemFinder = String.format("SELECT * FROM %s WHERE item_id=? ", ITEMS_TABLE);
        Item item = jdbcTemplate.queryForObject(itemFinder, new ItemMapper(), itemId);
//        String username = user.getUsername();
        lowerAmountHelper(itemId);
        String sqlTestNew = String.format("SELECT COUNT(*) FROM %s WHERE user_username = ? AND order_status = 'TEMP' ", ORDER_TABLE);
        Integer count = jdbcTemplate.queryForObject(sqlTestNew, Integer.class, username);// checks if theres an open order already

        int itemPrice = item.getPrice();
        if (count < 1) {// there isnt an open order
            Integer newOrderId = lastOrderByUserHelper(username);
            String sql = String.format("INSERT INTO %s (order_id,user_username,order_date,order_shipping_address)" +
                    "VALUES()", ORDER_TABLE);// new order
            jdbcTemplate.queryForObject(sql, Integer.class, newOrderId, username, LocalDate.now(), user.getAddress());

            String findNewOrderNumber = String.format("SELECT MAX(id) FROM %s", ORDER_TABLE);// id of the order we just made
            Integer newOrderNumber = jdbcTemplate.queryForObject(findNewOrderNumber, Integer.class);

            String orderItems = String.format("INSERT INTO %s (order_id,item_id,amount,price)" +
                    "VALUES(?,?,?,?)", ORDER_ITEMS_TABLE);// the first item in the new order
            return jdbcTemplate.query(orderItems, new OrderItemsMapper(), newOrderNumber, itemId, 1, itemPrice);


        }
        String checkInTempOrder = String.format("SELECT EXISTS (SELECT 1 FROM %s WHERE user_username = ? AND item_id = ? AND order_status ='TEMP')", ORDER_TABLE);
        Boolean isInTempOrder = jdbcTemplate.queryForObject(checkInTempOrder, Boolean.class, username, itemId);
        if (Boolean.TRUE.equals(isInTempOrder)) {// item is in the TEMP order

            String amountFinder = String.format("SELECT amount FROM %s WHERE item_id=? AND order_status ='TEMP' AND user_username=? ", ORDER_TABLE);
            int amount = jdbcTemplate.queryForObject(amountFinder, Integer.class, itemId, username);
            String orderIdFinder = String.format("SELECT id FROM %s WHERE user_username=? order_status ='TEMP'", ORDER_TABLE);// finds the id of the temp order
            int orderId = jdbcTemplate.queryForObject(orderIdFinder, Integer.class, username);


            String orderItems = String.format("UPDATE %s SET amount = ? WHERE order_id = ? AND item_id = ?)", ORDER_ITEMS_TABLE);
            jdbcTemplate.update(orderItems, amount + 1, orderId, itemId);
            int fullCartPrice = calculatePrice(username, orderId);
            String fullPriceUpdate = String.format("UPDATE %s SET full_price = ? WHERE id = ? )", ORDER_TABLE);
            jdbcTemplate.update(fullPriceUpdate, fullCartPrice, orderId);
            String ret = String.format("SELECT * FROM %s WHERE order_id = ?", ORDER_ITEMS_TABLE);
            return jdbcTemplate.query(ret, new OrderItemsMapper(), orderId);
        } else {// item isnt in TEMP order
            String orderIdFinder = String.format("SELECT id FROM %s WHERE user_username=? order_status ='TEMP'", ORDER_TABLE);// finds the id of the temp order
            int orderId = jdbcTemplate.queryForObject(orderIdFinder, Integer.class, username);
            String orderItems = String.format("INSERT INTO %s (order_id,item_id,amount,price)" +
                    "VALUES(?,?,1,? )", ORDER_ITEMS_TABLE);
            List<OrderItem> ret = jdbcTemplate.query(orderItems, new OrderItemsMapper(), orderId, itemId, itemPrice);
            int fullCartPrice = calculatePrice(username, orderId);
            String fullPriceUpdate = String.format("UPDATE %s SET full_price = ? WHERE id = ? )", ORDER_TABLE);
            jdbcTemplate.update(fullPriceUpdate, fullCartPrice, orderId);
            return ret;
        }
    }

    public int calculatePrice(String username, Integer orderId) {

        String sql = String.format("""
                    SELECT SUM(oi.price * oi.amount)
                    FROM %s oi
                    JOIN %s o ON oi.order_id = o.id
                    WHERE o.user_username = ? AND o.id = ?
                """, ORDER_ITEMS_TABLE, ORDER_TABLE);

//        String sql = String.format("SELECT SUM(oi.price * oi.amount) FROM %s oi JOIN %s o ON oi.order_id = o.id WHERE o.user_username = ?", ORDER_ITEMS_TABLE, ORDER_TABLE);
        Integer totalPrice = jdbcTemplate.queryForObject(sql, Integer.class, username, orderId);
        totalPrice = totalPrice != null ? totalPrice : 0;

        return totalPrice;
    }

    public List<OrderItem> removeFromCart(int itemId, String username) {// wil alwqays be on the temp order since the button of removing will be only on the temp order

        String itemFinder = String.format("SELECT * FROM %s WHERE item_id=? ", ITEMS_TABLE);
        Item item = jdbcTemplate.queryForObject(itemFinder, new ItemMapper(), itemId);

//
//        String amountSqlTest = String.format("""
//                    SELECT oi.amount
//                    FROM %s oi
//                    JOIN %s o ON oi.order_id = o.id
//                    WHERE o.user_username = ? AND oi.item_id = ? AND o.order_status = 'TEMP'
//                """, ORDER_ITEMS_TABLE, ORDER_TABLE);
//
//        Integer amountTest = jdbcTemplate.queryForObject(amountSqlTest, Integer.class, username, itemId);
//        if (amountTest <= 0) {//wont let this happen since the button wont be accessible while amount <=0
////if there isnt any left
//            return jdbcTemplate.query(sql, new OrderItemsMapper(), username);
//
        /// if the amount becomes 0 after removing an item. the item will leave the cart . leaving no way to lower its amount
//
//        }
        String sqlLower = String.format("""
                    UPDATE %s oi
                    JOIN %s o ON oi.order_id = o.id
                    SET oi.amount = oi.amount - 1
                    WHERE oi.item_id = ?
                      AND o.user_username = ?
                      AND o.order_status = 'TEMP'
                      AND oi.amount > 0
                """, ORDER_ITEMS_TABLE, ORDER_TABLE);
        // lower the item count in the cart of the user
        jdbcTemplate.update(sqlLower, itemId, username);
        raiseAmountHelper(itemId);//removing from cart will raise the amount in the shop
        String sqlIdFinder = String.format("SELECT id FROM %s WHERE user_username=? AND order_status = 'TEMP' ", ORDER_TABLE);
        int id = jdbcTemplate.queryForObject(sqlIdFinder, Integer.class, username);
        int price = calculatePrice(username, id);
        String sqlPrice = String.format("UPDATE %s SET full_price=?  WHERE id=? ", ORDER_TABLE);
        jdbcTemplate.queryForObject(sqlPrice, Integer.class, price, id);

        String sql = String.format("SELECT * FROM %s WHERE order_id=? ", ORDER_ITEMS_TABLE);
        return jdbcTemplate.query(sql, new OrderItemsMapper(), id);
    }


    public String purchase(String username) {
        String purchaseSql = String.format("UPDATE %s SET order_status='CLOSED' WHERE user_username = ?", ORDER_TABLE);
        jdbcTemplate.update(purchaseSql, username);
        return "order was purchased successfully";
    }

    public List<Order> getAllOrdersByUser(String username) {
        String sql = String.format("SELECT * FROM  %s WHERE user_username = ?", ORDER_TABLE);
        return jdbcTemplate.query(sql, new OrderMapper(), username);
    }

    public List<Order> getAllOrders() {

        String sql = String.format("SELECT * FROM  %s", ORDER_TABLE);
        return jdbcTemplate.query(sql, new OrderMapper());
    }


    public Integer lastOrderByUserHelper(String username) {// finds the last orderid the user made
        String findOrderNumber = String.format("SELECT MAX(order_id) FROM %s WHERE user_username= ?", ORDER_TABLE); // the last order this user made
        Integer lastOrderId = jdbcTemplate.queryForObject(findOrderNumber, Integer.class, username);
        return lastOrderId + 1; // will be the what the new order id should be
    }

//    public List<Order> setOrderItemsInOrdersHelper(String username) { // is written wrong and i dont use it
//        List<Order> orders = jdbcTemplate.query(String.format(
//                "SELECT * FROM %s WHERE user_username = ?", ORDER_TABLE), new OrderMapper(), username);
//
//        for (Order order : orders) {
//            List<OrderItem> items = jdbcTemplate.query(String.format(
//                            "SELECT item_id, amount, price FROM %s WHERE username = ?", ORDER_ITEMS_TABLE),
//                    new OrderItemsMapper(),
//                    order.getOrderId()
//            );
//            order.setItems(items); // Set manually
//        }
//        return orders;
//    }


    public void raiseAmountHelper(int itemId) {// in shop
        //will happen everytime the remove from cart will happen this will raise the amount in the shop not in the order
        String sql = String.format("UPDATE %s SET amount = amount+1 WHERE id = ?", ITEMS_TABLE);
        jdbcTemplate.update(sql, itemId);
    }

    public void lowerAmountHelper(int itemId) {//in shop
        //will happen everytime the remove from cart will happen
        String sql = String.format("UPDATE %s SET amount = amount-1 WHERE id = ?", ITEMS_TABLE);
        jdbcTemplate.update(sql, itemId);
    }
}
