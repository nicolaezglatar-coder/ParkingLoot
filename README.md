# Parking Lot

Jakarta EE 10 / Java 21 web application based on the supplied Parking Lot lessons through section 6.

## What is implemented

- Responsive JSP template with Bootstrap, shared menu and footer, home and About pages.
- `/Cars` and `/Users` servlets and views that display records from MySQL through stateless EJBs and DTOs.
- Add and edit forms for cars, with owner selection and client-side and server-side validation.
- Multi-select deletion of cars from the Cars page.
- The requested count of 10 free spots on the Cars page.
- JPA `User`, `Car`, and `UserGroup` entities, with a required owner relationship for cars.
- JTA persistence unit bound to `jdbc/ParkingLotResource`, with EclipseLink schema creation/extension triggered at application startup.
- GlassFish form login and logout, with separate read and write roles for Cars and Users.
- Protected Add User form that saves the account, its password hash, and group memberships.

## Build

Use JDK 21 and run:

```powershell
.\gradlew.bat clean build
```

The deployable file is `build/libs/ParkingLot-1.0-SNAPSHOT.war`.

## MySQL and GlassFish setup

1. In MySQL Workbench, connect with an administrator account and run `database/setup.sql`. This creates the `parkinglot` database and the tutorial's `ParkingLotUser` account. If this account already exists with another password, adjust the connection-pool password accordingly.
2. Copy the MySQL Connector/J JAR into `glassfish7/glassfish/domains/domain1/lib`, then restart GlassFish. The provided `mysql-connector-j-8.0.31.jar.zip` is a JAR-format archive with a `.zip` suffix: copy it under the name `mysql-connector-j-8.0.31.jar`. Do not extract its class files.
3. In the GlassFish admin console (`http://localhost:4848/`), create a JDBC connection pool with the following values:

   | Setting | Value |
   | --- | --- |
   | Pool name | `ParkingLotConnectionPool` |
   | Resource type | `javax.sql.XADataSource` |
   | Data source class | `com.mysql.cj.jdbc.MysqlXADataSource` |
   | `databaseName` | `parkinglot` |
   | `user` | `ParkingLotUser` |
   | `password` | `ParkingLotPassword` (or your chosen password) |
   | `serverName` | `localhost` |
   | `portNumber` | `3306` |
   | `useSSL` | `false` |
   | `allowPublicKeyRetrieval` | `true` (for this localhost tutorial setup) |

   Ping the pool. The tutorial pairs `javax.sql.XADataSource` with `MysqlDataSource`; `MysqlXADataSource` is the class that implements the selected XA interface.
4. Create a JDBC resource named `jdbc/ParkingLotResource` using `ParkingLotConnectionPool`.
5. In GlassFish, create the application JDBC realm. From the GlassFish `bin` directory, run:

   ```powershell
   .\asadmin.bat create-auth-realm --classname com.sun.enterprise.security.ee.authentication.glassfish.jdbc.JDBCRealm --property 'jaas-context=jdbcRealm:datasource-jndi=jdbc/ParkingLotResource:user-table=users:user-name-column=username:password-column=password:group-table=usergroups:group-table-user-name-column=username:group-name-column=usergroup:digest-algorithm=SHA-256:encoding=Hex:charset=UTF-8' jdbcRealmParkingLot
   ```

6. Deploy the WAR from IntelliJ or the GlassFish admin console. For local sample data, run `database/lab4-data.sql`, followed by `database/lab6-data.sql`. The second script gives the sample `admin` all four roles and sets its password to `admin` if the password was unset. Use this account only for the local tutorial.
7. Open `/ParkingLot-1.0-SNAPSHOT/` and choose **Login**. Users with `READ_CARS` or `READ_USERS` can see the corresponding lists. `WRITE_CARS` enables adding, editing, and deleting cars, and `WRITE_USERS` enables **Add User**. Sign out and back in after changing a user's groups in MySQL.

The lesson 4 SQL example uses column names that differ from this project's entity mappings. `database/lab4-data.sql` uses the actual `license_plate`, `parking_spot`, and `owner` columns and can be run more than once.

The `create-or-extend-tables` value is an EclipseLink extension, so it is configured with `eclipselink.ddl-generation` and `eclipselink.ddl-generation.output-mode=database`. It creates missing tables and columns; it is not a general migration system for existing constraints or changed column types. `DatabaseBootstrap` checks the `cars.owner` foreign key and creates it only when missing, avoiding a duplicate-constraint error on redeploy.
