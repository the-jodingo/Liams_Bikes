# Liam's Bike Rentals

A classic **3-tier** Java web app: Maven WAR on Apache Tomcat 9, MySQL 8 behind it.

```
 Browser (Tier 1: Presentation)        Tomcat 9 (Tier 2: Application)                 MySQL (Tier 3: Data)
 index.html, css, js, SVG images  -->  Servlets (/api/*) -> RentalService -> DAOs -->  bikes, gear, bookings
        fetch() JSON                   validation, pricing, availability   JNDI pool    row-locked booking insert
```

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
1. Download `mysql-connector-j-8.3.0.jar` and copy it to `$CATALINA_HOME/lib/`.
2. Copy `deploy/setenv.sh` to `$CATALINA_HOME/bin/setenv.sh`, `chmod +x`, edit host/password.
   (If your Tomcat does not expand `${...}` in context.xml, hard-code the values in `META-INF/context.xml` instead.)
3. In `conf/tomcat-users.xml` add a user with role `manager-script` for Jenkins, and restart Tomcat.

## 3. Jenkins
- Plugins: Pipeline, Git, **Deploy to container**, **Pipeline: AWS Steps**.
- Tools: Maven `Maven3`, JDK `JDK11`.
- Credentials: `tomcat-creds` (Username/Password) and `aws-s3-creds` (AWS credentials).
- Edit `TOMCAT_URL`, `S3_BUCKET`, `AWS_REGION` in the `Jenkinsfile`, then create a Pipeline job from SCM.
- Pipeline: checkout, `mvn verify`, deploy to Tomcat, smoke test `/api/health`, then upload the WAR and its SHA-256 to
  `s3://<bucket>/liams-bike-rentals/<build>-<commit>/`.

Minimal IAM policy for the Jenkins user:
```json
{"Version":"2012-10-17","Statement":[{"Effect":"Allow","Action":["s3:PutObject"],"Resource":"arn:aws:s3:::YOUR_S3_BUCKET/liams-bike-rentals/*"}]}
```

## Local build
    mvn clean package      # -> target/liams-bike-rentals.war
    open http://localhost:8080/liams-bike-rentals/

Tomcat 9 uses `javax.servlet.*`; do not move to `jakarta.*` unless you upgrade to Tomcat 10+.
