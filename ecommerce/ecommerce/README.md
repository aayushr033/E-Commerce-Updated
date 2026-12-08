# E-commerce Platform (Java 21, Swing, JDBC, MySQL 8.4)
1. Run `database/ecommerce_db.sql` once in MySQL Workbench.
2. Set DB_PASSWORD (and optionally DB_URL, DB_USER).
3. `mvn clean test package`
4. `mvn exec:java -Dexec.mainClass="com.ecommerce.Main"` (opens the login screen)
5. Create an admin: add `-Dexec.args="--create-admin"` to step 4.

## Status
Done: login for all three roles; buyer shopping and checkout; seller products, stock, orders and sales chart; admin user, product and order screens.
Not implemented: wishlist, profile and saved addresses, activity logs and monitoring, admin editing of users, roles, products and order status, product filters, cart quantity editing, order services, most required tests, sidebar and summary cards.
