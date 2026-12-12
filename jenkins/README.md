# Jenkins pipeline

`Jenkinsfile` here is the pipeline that ran the `Liams_Bikes` job (build #7 in the [screenshots](../screenshots/README.md)).

| Stage | What it does |
|---|---|
| Git Clone | Pulls this repo from GitHub |
| Maven Compile | `mvn -B compile` |
| Maven Package | `mvn -B package` builds `target/liams-bike-rentals.war` |
| Deploy to Tomcat | Deploys the WAR to Tomcat 9 at context path `/liams-bikes` (Deploy to container plugin) |
| Post: success | Archives the WAR as a build artifact |

Runs on the built-in node with tools `jdk21` and `maven3`, and caps Maven at 256 MB of heap (`-Xmx256m`) for the small EC2 instance.
Uses the Jenkins credential ID for the Tomcat manager user, not the password itself.
