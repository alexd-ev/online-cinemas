# Online Cinemas
## Overview
My basic online cinemas platform for adding and listing movies showcases building and pushing a Dockerfile to GitHub Container Repository (GHCR) as part of CI, and CD to AWS EC2.

It uses the Spring Boot framework, following the MVC design pattern, with a temporary H2 database file for local development and testing and a MySQL production database, both with flyways for managing SQL migrations. Spring Security is also used with defined USER and ADMIN roles. So admin pages are restricted to only the ADMIN role such as the H2 Console. The JaCoCo maven plugin is also used to measure testing coverage.

### Homepage
![Homepage Screenshot](images/homepage.png)

### Add Movie Page
![Add Movie Page Screenshot](images/add-movie-page.png)

## Technical Specification
To open the website, [JRE 25+](https://jdk.java.net/java-se-ri/25) is required. Download the latest released `alexds-online-website-1.0.0.zip` archive found here: https://github.com/alexd-ev/online-cinemas/releases/latest. Extract the files then run the application using Java by running this command in a terminal:
```bash
java -jar alexds-online-cinemas-1.0.0.jar
```
Or run the application using the maven wrapper by running this command in a terminal, which reads the [`pom.xml`](pom.xml) build configuration file and uses the H2 database:
```bash
./mvnw spring-boot:run
```
Go to: http://localhost:8080/

To build and run the code using Docker, [Docker Engine](https://docs.docker.com/engine/install/) is required. See [Building and Running the code Remotely](#remotely-using-docker) for using the MySQL database.

GitHub Actions is used to automate running tests, pushing the image to GHCR and deploying to EC2 after successful CI run, which involves pulling the image and running the [`docker-compose-prod.yaml`](docker-compose-prod.yaml) file. This requires setting up an EC2 instance. See [AWS Deployment](docs/aws-deployment.md). GitHub Actions secrets is needed for CI/CD. Go to Environments repository settings. Create an environment named `production` and add these secrets: `EC2_SSH_KEY`, `ENV_FILE` with the contents of [`.env`](.env). As well as these variables: `EC2_HOST` and `EC2_USER`.

Can run [act](https://github.com/nektos/act) for GitHub Actions local running. See [Running GitHub Actions Locally](#running-github-actions-locally). 

## Classes backing Web Pages
```
HomeController.java                         - Homepage with GET mapping
MoviesController.java                       - Movies page with POST and DELETE mappings
```

## Other Classes
```
Movie.java                                  - Movie object model definition
MovieRepository.java                        - Data access layer
MovieService.java                           - Model View Controller bridge with repository
```

## Project Structure
```
personal-website/
├── .github/
│   ├── ci.yaml                                 - CI tasks
│   └── deploy.yaml                             - CD to EC2
├── .mvn/wrapper/
│   └── maven-wrapper.properties                - Maven wrapper version
├── .vscode/
│   └── settings.json                           - IDE settings
├── docs/
│   └── aws-deployment.md                       - AWS deployment documentation
├── images/
│   └── *.png                                   - Web page screenshots
├── src/main/
│   ├── java/com/alexd/cinemas/
│   │   ├── controllers/
│   │   │   └── *.java                          - Java controllers source files
│   │   ├── models/
│   │   │   └── *.java                          - Java models source files
│   │   ├── repositories/
│   │   │   └── *.java                          - Java repositories source files
│   │   ├── services/
│   │   │   └── *.java                          - Java services source files
│   │   ├── OnlineCinemasApplication.java       - App entrypoint
│   │   └── SecurityConfig.java                 - Web pages authorisation levels
│   └── resources/
│       ├── db/migration/
│       │   └── *.sql                           - SQL create and insert values migrations
│       ├── templates/
│       │   ├── movies/
│       │   │   └── *.html                      - Movies pages UI markup
│       │   ├── welcome/
│       │   │   └── index.html                  - Homepage UI markup
│       │   └── layout.html                     - Thymeleaf UI layout framework
│       └── application.properties              - Spring Boot configuration
├── src/test/
│   └── java/com/alexd/cinemas/
│       ├── controllers/
│       │   └── *.java                          - Java controllers test files
│       ├── models/
│       │   └── *.java                          - Java models test files
│       ├── repositories/
│       │   └── *.java                          - Java repositories test files
│       ├── services/
│       │   └── *.java                          - Java services test files
│       └── OnlineCinemasApplicationTests.java  - App entrypoint test
├── target/                                     - Generated build directory
├── .actrc                                      - Act runner platform configuration
├── .dockerignore                               - Ignore generated build for docker builds
├── .env.example                                - Environment variables template
├── .gitattributes                              - Checkout maven wrapper with line endings
├── .gitignore                                  - Ignore maven files
├── .secrets.example                            - Act runner secrets template
├── .variables                                  - Act runner variables
├── Dockerfile                                  - Docker image configuration with H2
├── LICENSE                                     - GPL-3.0 licence
├── README.md                                   - Documentation
├── docker-compose-prod.yaml                    - Production app script with MySQL
├── docker-compose.yaml                         - App script with MySQL
├── mvnw                                        - Unix maven wrapper binary
├── mvnw.cmd                                    - Windows maven wrapper binary
└── pom.xml                                     - Configure build
```

## Libraries
* `org.springframework.boot:`
    * `spring-boot-starter-thymeleaf` (HTML template)
    * `spring-boot-starter-web` (Java web server)
    * `spring-boot-starter-test` (Java test framework)
    * `spring-boot-starter-webmvc-test` (Java test framework)
    * `spring-boot-h2console` (Java H2 database)
    * `spring-boot-starter-jdbc` (SQLite Java Database Connectivity)
    * `spring-boot-starter-flyway` (Flyway migrations)
    * `spring-boot-devtools` (Server live reloading)
    * `spring-boot-starter-security` (Security configuration)
    * `spring-boot-starter-security-test` (Security test configuration)
* `nz.net.ultraq.thymeleaf:thymeleaf-layout-dialect` (UI layout framework)
* `org.webjars:bootstrap` (UI framework)
* `com.h2database:h2` (Java H2 database connector)
* `com.mysql:mysql-connector-j` (Java MySQL database connector)
* `org.flywaydb:flyway-mysql` (MySQL Flyway migrations)

## Remotely using Docker
Start docker engine, then build and run the single Docker container with H2:
```bash
docker build --platform linux/amd64 -t online-cinemas:1.0.0 .
docker run --platform linux/amd64 -p 8080:8080 online-cinemas:1.0.0
```
Go to: http://localhost:8080/

Using [Docker Compose](https://docs.docker.com/compose/) to pull and run the MySQL and database adminer containers as well. This first requires setting up a database password:
```bash
cp .env.example .env
```
Fill in the database root password. Then can run all services via IDE if using most Docker plugins or via terminal:
```bash
docker compose up
```
Go to: http://localhost:8080/

Go to: http://localhost:9000/ for the database adminer. Login as `root` with password set in [`.env`](.env)

## Running GitHub Actions Locally
Running the CI workflow (requires a GitHub personal access token with `write:packages` scope to push the image):
```bash
act -s GITHUB_TOKEN=<your_personal_access_token>
```
For running the CD workflow, first copy the example secrets file:
```bash
cp .secrets.example .secrets
```
And fill in the same GitHub token for reading the GitHub package. As well as the secrets in [Technical Specification](#technical-specification). Also fill in the variables in [`.variables`](.variables), then can run:
```bash
act workflow_dispatch -W .github/workflows/deploy.yaml --secret-file .secrets --var-file .variables
```
Go to http://<your_instance_public_dns_address>:8080/

Because [`.docker-compose-prod.yaml:41`](docker-compose-prod.yaml#L41) does not expose port 9000 (database adminer) on the network, just restricting it to `localhost`, opening an SSH tunnel from your machine is required to access it:
```bash
ssh -i "/path/to/private/key/file.pem" -L 9000:127.0.0.1:9000 <user>@<host>
```
Go to: http://localhost:9000/ for the database adminer. Login as `root` with password set in [`.secrets`](.secrets)

## Packaging the Code and Running Tests
Package via IDE or run:
```bash
./mvnw package
java -jar target/online-cinemas-1.0.0.jar
```
Go to: http://localhost:8080/

# Author
`alexd-ev` (Alex Davidson)

Copyright Alex Davidson (c) 2026
