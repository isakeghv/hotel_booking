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

## Docker

- Run from current directory-location
- To run only production-build:`docker compose -f docker-compose.yml up --build`
- To run both dev- and production-build:`docker compose -f docker-compose.yml -f docker-compose.dev.yml up --build`

**Please note**
Only running dev-build is possible with command: `docker compose -f docker-compose.dev.yml up --build`.\
However, it will not start all required services, and swagger/springwolf documentation \
will not be available if running separately from docker-compose.yml.

**Production- vs dev-build**

- Production-build
  - Only runs containers necessary for production.
  - Containers are clearly separated and connections isolated to only what is necessary.
  - Does not make swagger-/springwolf-documentation available
- Dev-build
  - Runs additional contains and connections
  - Builds container for db-seed-service, enabling the db's to be seeded with mock-data
  - Makes swagger- and springWolf documentation available for all services
  - Must be starter either after, or at the same time as production-build.

## Mockup-data

To seed the databases with mockup-data:

- Make sure the [dev-build is running](#docker)
- use endpoint `/api/seeding`, method `POST`
- When using endpoint, include an image as formdata. That image will be used as a placeholder image (key: image) for the mockup-data.
- Doing so adds data to the databases:
  - Auth-db
  - Booking-db
  - User-db
  - Inventory-db
  - Notification-db
  - Payment-db

### Mockup users

After the database has been seeded with mockup-data, these users can be used to test:

- Employee: `daniella@employee.com`
- Manager: `dave@manager.com`
- Owner: `jane@owner.com`
- Customer 1: `john@customer.com`
- Customer 2: `martin@customer.com`
- Customer 3: `sandra@customer.com`
- Customer 4: `will@customer.com`
- Customer 5: `erika@customer.com`
- Customer 6: `chris@customer.com`
- Customer 7: `lisa@customer.com`

All mockup-users have the same password: `PAss12!!`

### Mockup image-file-name

The file-names for images are stored in inventory-db, along with other relevant image-data, such as

- relevant room,
- alt-text,
- image-text

Image-files are stored in image-service's volume. Currently, mockup image-filenames are added inventory-db. \
Even though inventory-service will return valid urls for the image-service, image-service will return 404, \
as the image-name does not correspond with any file-name stored in image-service's volume.

## Documentation

To check documentation for all services, both production- and dev-build must run.\
Documentation can be found at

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
