# Dependency Security Scan

Last full local scan: 2026-12-28.

```bash
cd library-system
mvn org.owasp:dependency-check-maven:13.1.0:check \
  -DfailBuildOnCVSS=7 -DskipTestScope=true -Dformat=HTML
```

The scan initially identified vulnerable Spring Boot 3.2, Tomcat, Netty,
Jackson, Log4j, MySQL Connector/J, POI, Swagger UI, and transitive utility
dependencies. The project has since moved to Spring Boot 3.5.16 and updated the
same-major or compatible dependencies.

The remaining CVSS 7+ findings are in Spring Framework 6.2.x and Spring
Security 6.5.x. Their current upstream fixed lines are the Spring Framework 7 /
Spring Security 7 generation, which requires a Spring Boot 4 migration. That
major migration must be handled separately with compatibility tests rather
than forced through dependency overrides.

Frontend production dependencies are gated with:

```bash
npm audit --omit=dev --audit-level=high
```
