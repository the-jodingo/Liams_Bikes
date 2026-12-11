#!/bin/sh
# Copy to $CATALINA_HOME/bin/setenv.sh on the Tomcat server (chmod +x). Tomcat reads it on startup.
JAVA_OPTS="$JAVA_OPTS \
 -Dbikes.db.url=jdbc:mysql://YOUR_DB_HOST:3306/liams_bikes?useUnicode=true&characterEncoding=utf8&serverTimezone=UTC \
 -Dbikes.db.user=liam_app \
 -Dbikes.db.password=ChangeMe-Strong-Password1"
export JAVA_OPTS
