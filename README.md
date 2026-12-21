# Student Courses Management
Project for Automated Software Testing @UniFi

[![Java CI with Maven in Linux](https://github.com/umairanwar760/ASTProject/actions/workflows/maven.yml/badge.svg)](https://github.com/umairanwar760/ASTProject/actions/workflows/maven.yml)
[![Coverage Status](https://coveralls.io/repos/github/umairanwar760/ASTProject/badge.svg)](https://coveralls.io/github/umairanwar760/ASTProject)
[![Quality gate status](https://sonarcloud.io/api/project_badges/measure?project=umairanwar760_ASTProject&metric=alert_status&token=ecee0cfa775691529c48a4ccc99da5bbf422170c)](https://sonarcloud.io/summary/new_code?id=umairanwar760_ASTProject)
[![Coverage](https://sonarcloud.io/api/project_badges/measure?project=umairanwar760_ASTProject&metric=coverage&token=ecee0cfa775691529c48a4ccc99da5bbf422170c)](https://sonarcloud.io/summary/new_code?id=umairanwar760_ASTProject)
[![Duplicated Lines (%)](https://sonarcloud.io/api/project_badges/measure?project=umairanwar760_ASTProject&metric=duplicated_lines_density&token=ecee0cfa775691529c48a4ccc99da5bbf422170c)](https://sonarcloud.io/summary/new_code?id=umairanwar760_ASTProject)
[![Technical Debt](https://sonarcloud.io/api/project_badges/measure?project=umairanwar760_ASTProject&metric=sqale_index&token=ecee0cfa775691529c48a4ccc99da5bbf422170c)](https://sonarcloud.io/summary/new_code?id=umairanwar760_ASTProject)
[![Vulnerabilities](https://sonarcloud.io/api/project_badges/measure?project=umairanwar760_ASTProject&metric=vulnerabilities&token=ecee0cfa775691529c48a4ccc99da5bbf422170c)](https://sonarcloud.io/summary/new_code?id=umairanwar760_ASTProject)
[![Bugs](https://sonarcloud.io/api/project_badges/measure?project=umairanwar760_ASTProject&metric=bugs&token=ecee0cfa775691529c48a4ccc99da5bbf422170c)](https://sonarcloud.io/summary/new_code?id=umairanwar760_ASTProject)
[![Code Smells](https://sonarcloud.io/api/project_badges/measure?project=umairanwar760_ASTProject&metric=code_smells&token=ecee0cfa775691529c48a4ccc99da5bbf422170c)](https://sonarcloud.io/summary/new_code?id=umairanwar760_ASTProject)

## Tech Stack

- Java 8
- JUnit 4 + AssertJ
- MongoDb
- Testcontainers (integration tests with Docker)
- Maven
- Docker

## Build & Run

Requirements: Java 8, Maven, Docker

```bash
cd com.umair.app.student-courses

# Unit tests only
mvn clean test

# Unit + UI + IT + E2E Tests (Docker starts automatically via Testcontainers)
mvn clean verify

# All tests + Mutation Testing
mvn verify -Pmutation-testing
```
