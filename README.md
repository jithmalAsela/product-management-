🛒 Product Management System with Redis Caching
A production-ready Spring Boot application demonstrating REST API development with MySQL database integration and Redis caching for optimal performance.

📋 Table of Contents
Features

Tech Stack

Prerequisites

Project Structure

Installation & Setup

Database Setup

Redis Setup

Running the Application

API Documentation

Testing with Postman

Monitoring & Health Checks

Caching Strategy

Troubleshooting

Learning Resources

✨ Features
🎯 Core Features
✅ Complete CRUD Operations - Create, Read, Update, Delete products

✅ Advanced Search - Search by name, category, price range

✅ Input Validation - Comprehensive validation with custom error messages

✅ Global Exception Handling - Consistent error responses

✅ DTO Pattern - Clean separation between entity and API layer

🚀 Performance Features
✅ Redis Caching - Intelligent caching with TTL management

✅ Cache Eviction - Automatic cache clearing on updates

✅ Connection Pooling - Efficient database and Redis connections

✅ Pagination Ready - Prepared for large datasets

📊 Monitoring Features
✅ Health Checks - Redis and application health monitoring

✅ Cache Statistics - Monitor cache hit/miss rates

✅ API Documentation - Ready for Swagger integration

🛠 Tech Stack
Backend
Java 17 - Programming language

Spring Boot 3.x - Framework

Spring Data JPA - Database abstraction

Spring Cache - Caching abstraction

Spring Validation - Input validation

Database & Caching
MySQL 8.0+ - Relational database

Redis 7.0+ - In-memory data store for caching

Build & Tools
Maven - Build automation

Lombok - Boilerplate code reduction

Postman - API testing

📋 Prerequisites
System Requirements
Java 17 or higher

Maven 3.8+

MySQL 8.0+

Redis 7.0+

Git (optional)

Software Installation

1. Install Java 17
   bash

# Ubuntu/Debian

sudo apt update
sudo apt install openjdk-17-jdk

# macOS

brew install openjdk@17

# Windows

# Download from https://adoptium.net/

2. Install Maven
   bash

# Ubuntu/Debian

sudo apt install maven

# macOS

brew install maven

# Windows

# Download from https://maven.apache.org/download.cgi

3. Install MySQL
   bash

# Ubuntu/Debian

sudo apt install mysql-server
sudo systemctl start mysql
sudo mysql_secure_installation

# macOS

brew install mysql
brew services start mysql

# Windows

# Download from https://dev.mysql.com/downloads/installer/

4. Install Redis
   bash

# Ubuntu/Debian

sudo apt install redis-server
sudo systemctl start redis-server

# macOS

brew install redis
brew services start redis

# Windows

# Download from https://github.com/microsoftarchive/redis/releases

📁 Project Structure
text
product-management/
├── src/main/java/com/example/product/
│ ├── ProductManagementApplication.java # Main application class
│ ├── config/
│ │ ├── RedisConfig.java # Redis configuration
│ │ └── WebConfig.java # Web configuration
│ ├── controller/
│ │ ├── ProductController.java # Product REST endpoints
│ │ ├── RedisController.java # Redis management endpoints
│ │ └── RedisHealthController.java # Health check endpoints
│ ├── service/
│ │ ├── ProductService.java # Business logic
│ │ └── RedisService.java # Redis operations
│ ├── repository/
│ │ └── ProductRepository.java # Database operations
│ ├── entity/
│ │ └── Product.java # JPA entity
│ ├── dto/
│ │ └── ProductDTO.java # Data Transfer Object
│ └── exception/
│ ├── GlobalExceptionHandler.java # Global exception handling
│ └── ResourceNotFoundException.java # Custom exception
├── src/main/resources/
│ ├── application.yml # Configuration
│ └── data.sql # Sample data (optional)
├── pom.xml # Maven dependencies
└── README.md # This file
🔧 Installation & Setup
Step 1: Clone the Project
bash
git clone https://github.com/yourusername/product-management.git
cd product-management
Step 2: Configure Database
Update the database credentials in src/main/resources/application.yml:

yaml
spring:
datasource:
url: jdbc:mysql://localhost:3306/product_db
username: root
password: yourpassword
Step 3: Configure Redis
For local Redis (default):

yaml
spring:
data:
redis:
host: localhost
port: 6379
For cloud Redis (Redis Labs, AWS ElastiCache, etc.):

yaml
spring:
data:
redis:
host: your-redis-host.com
port: 12345
password: your-redis-password
ssl: true
Step 4: Build the Project
bash
mvn clean compile
🗄 Database Setup
Option 1: Using MySQL Workbench/Script
Run this SQL script in MySQL:

sql
-- Create database
CREATE DATABASE IF NOT EXISTS product_db;
USE product_db;

-- Create products table
CREATE TABLE products (
id BIGINT PRIMARY KEY AUTO_INCREMENT,
name VARCHAR(255) NOT NULL,
description TEXT,
price DECIMAL(10,2) NOT NULL,
category VARCHAR(100),
quantity INT DEFAULT 0,
created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
CONSTRAINT price_positive CHECK (price >= 0),
CONSTRAINT quantity_non_negative CHECK (quantity >= 0)
);

-- Create indexes for performance
CREATE INDEX idx_category ON products(category);
CREATE INDEX idx_name ON products(name);

-- Insert sample data
INSERT INTO products (name, description, price, category, quantity) VALUES
('Laptop', 'High-performance laptop with 16GB RAM', 1299.99, 'Electronics', 50),
('Smartphone', 'Latest smartphone with 128GB storage', 799.99, 'Electronics', 100),
('Coffee Maker', 'Automatic coffee maker', 89.99, 'Home Appliances', 30),
('Desk Chair', 'Ergonomic office chair', 199.99, 'Furniture', 25);
Option 2: Let Spring Boot Auto-create
Spring Boot will automatically create the tables if you set:

yaml
spring:
jpa:
hibernate:
ddl-auto: update
🔴 Redis Setup
Local Redis Setup
bash

# Start Redis server

redis-server

# Test Redis connection

redis-cli ping

# Should return: PONG

# Monitor Redis operations

redis-cli monitor
Cloud Redis Setup (Redis Labs/AWS)
Create a Redis instance on your cloud provider

Get connection details (host, port, password)

Update application.yml with cloud credentials

Enable SSL if required

🚀 Running the Application
Option 1: Using Maven
bash

# Build and run

mvn spring-boot:run

# Or build jar and run

mvn clean package
java -jar target/product-management-1.0.0.jar
Option 2: Using IDE (IntelliJ IDEA/Eclipse)
Open project in your IDE

Import as Maven project

Locate ProductManagementApplication.java

Run as Java Application

Expected Console Output
text
. \_**\_ \_ ** \_ \_
/\\ / **_'_ ** \_ _(_)_ \_\_ \_\_ _ \ \ \ \
( ( )\_** | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/ \_**)| |_)| | | | | || (_| | ) ) ) )
' |\_**\_| .**|_| |_|_| |_\__, | / / / /
=========|_|==============|_\_\_/=/_/_/_/

:: Spring Boot :: (v3.1.5)

2024-01-15T10:30:00.000Z INFO 29332 --- [ main] c.e.product.ProductManagementApplication : Starting ProductManagementApplication
2024-01-15T10:30:01.000Z INFO 29332 --- [ main] c.e.product.ProductManagementApplication : Started ProductManagementApplication in 2.5 seconds
📚 API Documentation
Base URL
text
http://localhost:8080/api
Product Endpoints
Method Endpoint Description Authentication
POST /products Create new product ❌
GET /products Get all products ❌
GET /products/{id} Get product by ID ❌
PUT /products/{id} Update product (full) ❌
PATCH /products/{id} Update product (partial) ❌
DELETE /products/{id} Delete product ❌
GET /products/search?name={name} Search products by name ❌
GET /products/category/{category} Get products by category ❌
GET /products/price-range?min={min}&max={max} Get products by price range ❌
PATCH /products/{id}/quantity Update product quantity ❌
Redis Management Endpoints
Method Endpoint Description
GET /redis/info Get Redis connection info
GET /redis/cache/stats Get cache statistics
POST /redis/cache/clear Clear all cache
GET /redis/cache/key/{key} Get cache value by key
DELETE /redis/cache/key/{key} Delete cache key
Health Check Endpoints
Method Endpoint Description
GET /health/redis Check Redis health
GET /health/simple Simple health check
GET /health/all Comprehensive health check
🧪 Testing with Postman
Import Postman Collection
Open Postman

Click "Import"

Import the collection JSON provided below

Sample API Requests

1. Create Product
   http
   POST http://localhost:8080/api/products
   Content-Type: application/json

{
"name": "Wireless Headphones",
"description": "Noise-cancelling wireless headphones",
"price": 199.99,
"category": "Electronics",
"quantity": 75
} 2. Get All Products
http
GET http://localhost:8080/api/products 3. Get Product by ID
http
GET http://localhost:8080/api/products/1 4. Update Product
http
PUT http://localhost:8080/api/products/1
Content-Type: application/json

{
"name": "Updated Product",
"price": 249.99,
"quantity": 50
} 5. Search Products
http
GET http://localhost:8080/api/products/search?name=laptop 6. Check Redis Health
http
GET http://localhost:8080/api/health/redis
Postman Collection JSON
json
{
"info": {
"name": "Product Management API",
"schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
},
"item": [
{
"name": "Create Product",
"request": {
"method": "POST",
"header": [
{
"key": "Content-Type",
"value": "application/json"
}
],
"body": {
"mode": "raw",
"raw": "{\n \"name\": \"Test Product\",\n \"description\": \"Test Description\",\n \"price\": 99.99,\n \"category\": \"Test\",\n \"quantity\": 10\n}"
},
"url": {
"raw": "{{base_url}}/products",
"host": ["{{base_url}}"],
"path": ["products"]
}
}
},
{
"name": "Get All Products",
"request": {
"method": "GET",
"url": {
"raw": "{{base_url}}/products",
"host": ["{{base_url}}"],
"path": ["products"]
}
}
},
{
"name": "Get Product by ID",
"request": {
"method": "GET",
"url": {
"raw": "{{base_url}}/products/1",
"host": ["{{base_url}}"],
"path": ["products", "1"]
}
}
}
],
"variable": [
{
"key": "base_url",
"value": "http://localhost:8080/api"
}
]
}
📊 Monitoring & Health Checks
Health Endpoints Response Examples
Redis Health Check
json
{
"timestamp": "2024-01-15T10:30:00",
"service": "Redis",
"status": "UP",
"response": "PONG",
"keys": 42,
"version": "7.0.0",
"message": "Redis is running properly"
}
Application Health Check
json
{
"status": "UP",
"timestamp": "2024-01-15T10:30:00",
"service": "Product Management API",
"version": "1.0.0"
}
Cache Statistics
json
{
"totalProductKeys": 15,
"totalCacheKeys": 8,
"totalKeys": 23,
"cacheHitRate": "85%",
"memoryUsed": "45MB"
}
🎯 Caching Strategy
Cache Configuration
Product by ID: 5 minutes TTL

Product List: 1 minute TTL

Search Results: 2 minutes TTL

Category Results: 5 minutes TTL

Cache Eviction Rules
Create Product: Evicts list cache

Update Product: Updates individual cache, evicts list cache

Delete Product: Evicts both individual and list caches

Manual Clear: Clear all cache via API

Cache Keys Pattern
text
product:1 # Individual product
products:all # All products
products:category:electronics # Products by category
products:search:laptop # Search results
🐛 Troubleshooting
Common Issues & Solutions

1. Application won't start
   text
   Error: BeanCreationException
   Solution: Check Redis/MySQL connection in application.yml

2. Database connection failed
   text
   Communications link failure
   Solution:

bash

# Check MySQL service

sudo systemctl status mysql

# Test MySQL connection

mysql -u root -p 3. Redis connection failed
text
Connection refused
Solution:

bash

# Check Redis service

redis-cli ping

# Start Redis

redis-server 4. Port already in use
text
Port 8080 already in use
Solution:

yaml

# Change port in application.yml

server:
port: 8081 5. CORS errors in browser
text
Access-Control-Allow-Origin
Solution: Add CORS configuration in WebConfig

Debug Commands
bash

# Check Java version

java -version

# Check Maven version

mvn -version

# Check MySQL version

mysql --version

# Check Redis version

redis-server --version

# Check running processes

netstat -tulpn | grep :8080
Logs Location
Application logs: Console output

MySQL logs: /var/log/mysql/error.log

Redis logs: Check Redis configuration

📈 Performance Optimization Tips
Database Indexing: Ensure proper indexes on frequently queried columns

Connection Pooling: Configure HikariCP for optimal database connections

Redis Memory Management: Set appropriate maxmemory policy

Query Optimization: Use JPA queries efficiently

Cache Warming: Pre-load cache during application startup

🔒 Security Considerations
Production Security Checklist
Add Spring Security with JWT authentication

Enable HTTPS

Use environment variables for secrets

Implement rate limiting

Add request validation

Enable CORS for specific origins

Use prepared statements to prevent SQL injection

Implement proper logging and monitoring

Environment Variables Example
bash

# Set environment variables

export DB_PASSWORD=yourpassword
export REDIS_PASSWORD=yourredispassword

# Use in application.yml

spring:
datasource:
password: ${DB_PASSWORD}
data:
redis:
password: ${REDIS_PASSWORD}
🚀 Deployment
Docker Deployment
dockerfile

# Dockerfile

FROM openjdk:17-jdk-slim
WORKDIR /app
COPY target/product-management-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
yaml

# docker-compose.yml

version: '3.8'
services:
app:
build: .
ports: - "8080:8080"
environment: - SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/product_db - SPRING_DATASOURCE_USERNAME=root - SPRING_DATASOURCE_PASSWORD=password - SPRING_REDIS_HOST=redis
depends_on: - mysql - redis

mysql:
image: mysql:8.0
environment: - MYSQL_ROOT_PASSWORD=password - MYSQL_DATABASE=product_db
volumes: - mysql_data:/var/lib/mysql

redis:
image: redis:7.0-alpine
command: redis-server --appendonly yes

volumes:
mysql_data:
Cloud Deployment Options
AWS: EC2 + RDS + ElastiCache

Azure: App Service + Azure SQL + Azure Cache for Redis

Google Cloud: App Engine + Cloud SQL + Memorystore

Heroku: Heroku Apps + Heroku Redis + ClearDB MySQL

📚 Learning Resources
Official Documentation
Spring Boot Documentation

Spring Data JPA

Spring Cache

Redis Documentation

MySQL Documentation

Tutorials & Courses
Spring Boot Tutorial

Redis with Spring Boot

Building REST APIs with Spring Boot

Books
"Spring Boot in Action" by Craig Walls

"Redis in Action" by Josiah L. Carlson

"Pro Spring Boot 3" by Iuliana Cosmina

🤝 Contributing
Fork the repository

Create a feature branch

Commit your changes

Push to the branch

Open a Pull Request

Code Style Guidelines
Follow Java naming conventions

Use meaningful variable names

Add comments for complex logic

Write unit tests for new features

Update documentation for API changes

📄 License
This project is licensed under the MIT License - see the LICENSE file for details.

🙏 Acknowledgments
Spring Boot team for the amazing framework

Redis community for excellent documentation

All open-source contributors
