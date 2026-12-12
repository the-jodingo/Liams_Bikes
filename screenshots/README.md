# Liam's Bike Rentals: deployment walkthrough

These screenshots follow the CI/CD setup for Liam's Bike Rentals from start to finish: two EC2 servers are provisioned, a Jenkins pipeline builds the WAR, and Tomcat 9 serves the live app.

## 1. Setting up the Jenkins server
![Jenkins server setup](01-jenkins-server-setup.png)

Shell history on the Jenkins EC2 host (`ip-172-31-28-158`):
- Adds the Jenkins RPM repo and key, then installs Jenkins with Amazon Corretto 21, Git and Maven.
- Reads `initialAdminPassword` to unlock Jenkins.
- The instance has under 1 GiB of RAM, so a **1 GiB swapfile** is added and persisted in `/etc/fstab`.
- Points Jenkins' `java.io.tmpdir` at `/var/lib/jenkins/tmp` with `systemctl edit jenkins`, because the default `/tmp` is too small. `ps -ef` confirms the new setting is active.

## 2. Installing Tomcat on the app server
![Tomcat server setup](02-tomcat-server-setup.png)

On the Tomcat EC2 host (`ip-172-31-16-98`):
- Extracts Apache Tomcat 9.0.125 and renames the folder to `~/tomcat`.
- Edits `conf/tomcat-users.xml` to add a manager user.
- Edits `webapps/manager/META-INF/context.xml` so the Manager app accepts remote access.
- Starts Tomcat with `bin/startup.sh`, which prints "Tomcat started."

## 3. Tomcat setup command history
![Tomcat setup history](03-tomcat-setup-history.png)

The full `history` on the Tomcat server, as a reference for the steps above: `yum update`, install Java 21, download and extract Tomcat, configure users and the manager context, then start it.

## 4. Jenkins is up
![Jenkins welcome](04-jenkins-welcome.png)

A fresh Jenkins 2.580.3 dashboard after the initial unlock. No jobs exist yet and both executors are idle.

## 5. First pipeline runs: build and package
![Pipeline build and package](05-pipeline-build-package.png)

The `Liams_Bikes` pipeline job. Builds #1 to #3 did not complete. Build #4 succeeded through **Tool Install, Git Clone, Maven Compile and Maven Package**.

## 6. Pipeline extended with Deploy to Tomcat
![Pipeline deploy to Tomcat](06-pipeline-deploy-to-tomcat.png)

A **Deploy to Tomcat** stage and a post-actions stage are added. Builds #5 and #6 failed. Build #7 succeeded through every stage, and Jenkins archived `liams-bike-rentals.war` (193.21 KiB) as the last successful artifact.

## 7. Close-up of the successful deploy run
![Pipeline deploy close-up](07-pipeline-deploy-closeup.png)

A tighter crop of the same Stage View, showing the stage times for build #7 against failed build #6.

## 8. App deployed in Tomcat Manager
![Tomcat manager](08-tomcat-manager-deployed.png)

The Tomcat Web Application Manager lists `/liams-bikes` (display name "Liam's Bike Rentals") with **Running = true**, which confirms the Jenkins deploy worked.

## 9. The live application
![Live app](09-live-app.png)

Liam's Bike Rentals served from Tomcat: the "Find your perfect ride" hero section, links to Bikes, Gear and How it works, and an "Our bikes" catalogue with All, Road and Mountain filters.
