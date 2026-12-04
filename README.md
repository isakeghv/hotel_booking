# Guide: Setup and running the project
This project is set up to be run with docker. Install docker if not already installed

## Setup
1. Check
  - [api-gateway readme-file](/api-gateway/api-gateway/README.md)
  - [auth-service readme-file](/auth-service/auth-service-project/README.md)
  - [inventory-service readme-file](/inventory-service/inventory-service-project/README.md)
  - [user-service readme-file](/user-service/user-service-project/README.md)
  - [payment-service readme-file](/payment-service/payment-service-project/README.md)
  - [notification-service readme-file](/notification-service/notification-service-project/README.md)
  - [user-db readme-file](/user-db/README.md)
  - [auth-db readme-file](/auth-db/README.md)
  - [inventory-db readme-file](/inventory-db/README.md)
  - [payment-db readme-file](/payment-db/README.md)
  - [notification-db readme-file](/notification-db/README.md)
  - [DB seeding readme-file](/db-seeding/db-seeding/README.md)
2. Create `.env` files with content described in readme files
3. To run project
  - Run from current location
  - Use command `docker compose up --build`
4. Documentation can be found at
  - [Inventory Swagger doc](http://localhost:8080/inventory/swagger-ui/index.html)
  - [Inventory kafka doc](http://localhost:8080/inventory/springwolf/asyncapi-ui.html)
  - [Booking Swagger doc](http://localhost:8080/booking/swagger-ui/index.html)
  - [Booking kafka doc](http://localhost:8080/booking/springwolf/asyncapi-ui.html)
  - [Payment Swagger doc](http://localhost:8080/payment/swagger-ui/index.html)
  - [Payment kafka doc](http://localhost:8080/payment/springwolf/asyncapi-ui.html)
  - [Notification kafka doc](http://localhost:8080/notification/springwolf/asyncapi-ui.html)
  - [User Swagger doc](http://localhost:8080/users/swagger-ui/index.html)
  - [User kafka doc](http://localhost:8080/users/springwolf/asyncapi-ui.html)
  - [Auth Swagger doc](http://localhost:8080/auth/swagger-ui/index.html)
  - [Auth kafka doc](http://localhost:8080/auth/springwolf/asyncapi-ui.html)