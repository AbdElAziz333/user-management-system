TODOs:
- [x] ~~Email Verification~~
- [ ] Phone Number Verification
- [ ] Reset Password
- [ ] oAuth2
- [ ] Rate Limiting
- [ ] API Docs (Swagger)
- [ ] Unit & Integration Testing
- [x] Environment Configuration
- [ ] 2FA
- [x] ~~OTP (One Time Password)~~
- [ ] Logging & Monitoring (Prometheus & Grafana)
- [X] Tracing with Zipkin
- [x] Dockerizing the system
- [ ] Kubernetes
- [ ] Github Actions (CI/CD)
- [ ] Database Migration
- [ ] use event streaming for notifications (Apache Kafka)

How the apps run behind the scenes:

First we have to install and run the required docker containers 
(postgres, mongodb, redis), after that we compile and run the application,
by default it runs on port 8080, so you can access it by opening this web:
http://localhost:8080

User Registers -> User properties (firstName, lastName, email)