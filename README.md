# Liam's Bike Rentals

A classic **3-tier** Java web app: Maven WAR on Apache Tomcat 9, MySQL 8 behind it.

`index.html` is the main page. `index-animated.html` is a second design that uses the same API.

Paths below use `/liams-bike-rentals`, the WAR's own name. The Jenkins job deploys to `/liams-bikes` instead.

| Tier | Where |
|------|-------|
| Presentation | `src/main/webapp` (HTML, CSS, JS, `img/*.svg`) |
| Application  | `com.liam.bikes.web` (servlets), `com.liam.bikes.service` (business rules) |
| Data         | `com.liam.bikes.dao` (JDBC), `db/schema.sql`, `META-INF/context.xml` (Tomcat connection pool) |

![Animated architecture diagram: Liam's Bike Rentals: 3-Tier Java App](docs/images/architecture.svg)

## API
    GET  /liams-bike-rentals/api/bikes?category=ALL|ROAD|MOUNTAIN
    GET  /liams-bike-rentals/api/gear
    POST /liams-bike-rentals/api/bookings    bikeId, name, email, start, end   (yyyy-MM-dd)
    GET  /liams-bike-rentals/api/health      {"status":"UP","bikes":6}

## 1. Database
    mysql -u root -p < db/schema.sql         # or: docker compose -f db/docker-compose.yml up -d
Change the `liam_app` password in `db/schema.sql` first.

## 2. Tomcat 9 server (one-time)
1. Download `mysql-connector-j-9.7.0.jar` and copy it to `$CATALINA_HOME/lib/`.
2. Add the lines of `deploy/catalina.properties` to the end of `$CATALINA_HOME/conf/catalina.properties`, set your host
   and password, and run `chmod 600` on that file so that other users of the server cannot read the password.
3. In `conf/tomcat-users.xml` add a user with role `manager-script` for Jenkins, and restart Tomcat.

## 3. Jenkins
- Plugins: Pipeline, Git, **Deploy to container**.
- Tools: Maven `maven3`, JDK `jdk21`.
- Credentials: a Username/Password entry for the Tomcat manager user. Put its ID in `credentialsId` in the `Jenkinsfile`.
- Create a Pipeline job from SCM and choose *Build Now*. The first build only builds and tests.
- To deploy, choose *Build with Parameters* and set `TOMCAT_URL` to your server.
- Pipeline: compile, `mvn package` (runs the tests), archive the WAR, deploy to `/liams-bikes`, smoke test `/liams-bikes/api/health`.

[jenkins/](jenkins/) keeps the pipeline as it ran for the screenshots, without the address of the old server.

## Local build
    mvn clean package      # -> target/liams-bike-rentals.war
    cp target/liams-bike-rentals.war "$CATALINA_HOME/webapps/"
    "$CATALINA_HOME/bin/startup.sh"

Set up the database and Tomcat first (steps 1 and 2). Then open <http://localhost:8080/liams-bike-rentals/>.

Tomcat 9 uses `javax.servlet.*`; do not move to `jakarta.*` unless you upgrade to Tomcat 10+.
