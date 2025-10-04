TODOs:
- [x] ~~Email Verification~~
- [x] ~~Reset Password~~
- [X] ~~oAuth2~~
- [x] ~~Environment Configurations~~
- [x] ~~OTP (One Time Password)~~
- [X] ~~Logging & Monitoring (Prometheus & Grafana)~~
- [X] ~~Tracing with Zipkin~~
- [x] ~~Dockerizing the system~~
- [ ] Authenticator App Verification
- [X] ~~Database Migration~~
- [X] ~~Unit & Integration Testing~~
- [X] ~~Github Actions (CI/CD)~~
- [X] ~~Rate Limiting~~
- [X] ~~API Docs (Swagger)~~
- [X] ~~Kubernetes~~
- [ ] use event streaming for notifications (Apache Kafka)
- [ ] Use Paseto instead of JWT

How the apps run behind the scenes:

First we have to install and run the required docker containers 
(postgres, mongodb, redis), after that we compile and run the application,
by default it runs on port 8080, so you can access it by opening this web:
http://localhost:8080

User Registers -> User properties (firstName, lastName, email)