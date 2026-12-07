# Guide: Setup and running the project
This service is used to seed the database with mockup-data, and contains only one endpoint.
If the database already contains data, it will not insert any mockup data.

## Setup
Create a .env in current folder, and add:
```
- AUTH_DB_URL=[url to auth-db]
- AUTH_DB_USER=[auth-db username]
- AUTH_db_PASSWORD=[auth-db password]

- BOOKING_DB_URL=[url to booking-db]
- BOOKING_DB_USER=[booking-db username]
- BOOKING_db_PASSWORD=[booking-db password]

- INVENTORY_DB_URL=[url to inventory-db]
- INVENTORY_DB_USER=[inventory-db username]
- INVENTORY_db_PASSWORD=[inventory-db password]

- NOTIFICATION_DB_URL=[url to notification-db]
- NOTIFICATION_DB_USER=[notification-db username]
- NOTIFICATION_db_PASSWORD=[notification-db password]

- PAYMENT_DB_URL=[url to payment-db]
- PAYMENT_DB_USER=[payment-db username]
- PAYMENT_db_PASSWORD=[payment-db password]

- USER_DB_URL=[url to user-db]
- USER_DB_USER=[user-db username]
- USER_db_PASSWORD=[user-db password]
```

## Running
- Run from root of project (position relative to current file: ../../)
- Docker must be installed
- Check [specifications in main README.md file for how to run using docker](../../README.md#docker)