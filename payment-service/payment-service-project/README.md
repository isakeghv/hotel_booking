# Guide: Setup and running the project

## Setup
Create a .env in current folder, and add:
```
- SPRING_DATASOURCE_URL=[url to payment-db]
- SPRING_DATASOURCE_USERNAME=[payment-db username]
- SPRING_DATASOURCE_PASSWORD=[payment-db password]
- SPRING_KAFKA_BOOTSTRAP_SERVERS=[kafka:port]
```

## Running
- Run from root of project (position relative to current file: ../../)
- Docker must be installed
- Check [specifications in main README.md file for how to run using docker](../../README.md#docker)