# StockPilot — AWS RDS MySQL

Inventory management web application using Java 17, Maven, Tomcat 10.1, Jakarta Servlet 6.0, JSP and AWS RDS for MySQL.

## Features
- Dashboard: product count, total units, total stock value and low-stock count.
- Add and delete inventory items.
- Low-stock status when quantity is less than or equal to the minimum stock.

## Database setup
1. Create an AWS RDS **MySQL** instance.
2. Keep RDS private. In its security group, allow inbound TCP 3306 from the App Server security group only.
3. Run `database/schema.sql` against the RDS instance. It creates database `stockpilot` and table `inventory_items`.

## Tomcat environment
Set these variables in the Tomcat service environment (not only in your interactive SSH shell):
- `DB_HOST` = RDS endpoint hostname only (no protocol and no port)
- `DB_PORT` = `3306`
- `DB_NAME` = `stockpilot`
- `DB_USER` = your RDS MySQL username
- `DB_PASSWORD` = your RDS MySQL password

Do not commit credentials to Git. If using Tomcat `bin/setenv.sh`, restrict its permissions to the Tomcat service account/administrator and restart Tomcat after changes.

Example entries with placeholders only:
```sh
export DB_HOST="your-rds-endpoint"
export DB_PORT="3306"
export DB_NAME="stockpilot"
export DB_USER="your-db-user"
export DB_PASSWORD="your-db-password"
```

## Build and deploy
From the project root:
```bash
mvn clean package
jar tf target/stockpilot.war | grep 'WEB-INF/lib/mysql-connector-j'
```
Copy `target/stockpilot.war` to Tomcat's `webapps/` directory, then check Tomcat logs. Browse to `/stockpilot/` (the welcome route opens `/inventory`).

## Compatibility
This project targets Tomcat 10.1 and uses `jakarta.servlet.*`, not `javax.servlet.*`. It uses only MySQL Connector/J, not MariaDB Connector/J.
