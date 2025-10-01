# Real-Time Stock Quotes with Loki & Grafana Logging

A Spring Boot application that fetches and stores real-time stock quotes using the Alpha Vantage API.  
This project includes features like batch processing, duplicate entry prevention, MySQL storage, and now **centralized logging with Loki, Promtail, and Grafana** for monitoring and visualization.  

We chose Loki and Grafana over Elasticsearch because Loki is a lightweight, cost-efficient, and highly scalable log aggregation system designed specifically for logs, whereas Elasticsearch is a more general-purpose search engine that requires significantly more resources to manage. Unlike Elasticsearch, Loki does not index the full log content; instead, it indexes labels (such as requestId, symbol, or level) and stores logs as compressed chunks. This makes Loki faster, simpler, and cheaper to operate for log storage and retrieval at scale. Combined with Grafana, it provides a seamless integration for visualization and monitoring, enabling us to query logs alongside metrics and alerts in one unified dashboard without the overhead of running a heavy Elasticsearch cluster.

---

## Features

- Fetch real-time or near real-time stock quotes.
- Batch processing for multiple stock symbols.
- Avoid duplicate entries using symbol and timestamp as unique identifiers.
- API integration with Alpha Vantage for stock data.
- MySQL database integration for persistent storage.
- RESTful API endpoints for single and batch stock quote retrieval.
- **Centralized Logging** with Loki + Promtail, visualized in Grafana dashboards.

---

## Technologies Used

- **Backend**: Spring Boot 3.x  
- **Database**: MySQL  
- **Security**: Spring Security  
- **External API**: Alpha Vantage  
- **Tools**: Maven, RestTemplate, JPA, Hibernate  
- **Monitoring & Logging**: Loki, Promtail, Grafana, Docker Compose  

---

## Prerequisites

- **JDK** 17 or higher  
- **Maven** 3.8 or higher  
- **MySQL** 8.x  
- **Docker & Docker Compose** installed  
- An **API Key** from [Alpha Vantage](https://www.alphavantage.co/).  

---

### Elasticsearch vs Loki: Why Migrate?

  <img width="700" height="459" alt="Image" src="https://github.com/user-attachments/assets/0d7e6967-f38d-4f1b-a106-cffb7fbd6695" />

---

### ✅ Key Reasons for Migration
  - Reduced Storage Costs: Loki indexes only labels (like app, service, pod), making it cheaper.
  - Optimized for Logs: Elasticsearch is generic, but Loki is specialized for log aggregation.
  - Seamless Grafana Integration: Rich dashboards and alerting with Grafana natively.
  - Lightweight & Scalable: Easier to scale horizontally without high infra costs.
  - Faster Troubleshooting: LogQL + Grafana dashboards simplify log search and correlation.

---

## API Endpoints

### 1. Get Quote by Symbol
- **Endpoint**: `GET /api/stock-quotes/quote/{symbol}`  
- **Example**: 
  ```bash
  curl -X GET "http://localhost:8080/api/stock-quotes/quote/RELIANCE.BSE"

### 2. Get Batch Quotes by Symbols
- **Endpoint**: `GET /api/stock-quotes/batch-quotes?symbols=symbol1,symbol2`  
- **Example**: 
  ```bash
  curl -X GET "http://localhost:8080/api/stock-quotes/batch-quotes?symbols=RELIANCE.BSE,TCS.BSE"

---

### Project Directory Structure
```plaintext
real-time-stock-quotes/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   ├── com/realtime/stock/quotes/realTimeStockQuotes/
│   │   │   │   ├── controller/StockQuoteController.java
│   │   │   │   ├── model/StockQuote.java
│   │   │   │   ├── repository/StockQuoteJpaRepository.java
│   │   │   │   ├── repository/StockQuoteRepository.java
│   │   │   │   ├── service/StockQuoteService.java
│   │   │   │   ├── RealTimeStockQuotesApplication.java
│   │   ├── resources/application.properties
│   │   ├── resources/logback-spring.xml
├── logs/
│   ├── app.log
├── docker-compose.yml
├── loki-config.yaml
├── promtail-config.yaml
├── pom.xml
├── README.md

```

---

## How to Run the Application
### If you have any issues while settting up the project. 
#### Refer this repository to setup Real-Time Stock Quotes that *does not use Loki and Grafana*. 
  ```bash
    https://github.com/Pranav-manapure/real-time-stock-quotes
  ```

---

## Logging & Monitoring Setup (Loki + Promtail + Grafana)
### Step 1: Update Docker Compose:
  The docker-compose.yml is already configured with services:
  - **Loki** → Collects logs (3100)
  - **Promtail** → Pushes Spring Boot logs to Loki
  - **Grafana** → Visualizes logs (3000)

### 2. Step 2: Configure Promtail
  In promtail-config.yaml, ensure logs path matches:
  ```bash
    server:
      http_listen_port: 9080
      grpc_listen_port: 0
    
    positions:
      filename: /tmp/positions.yaml
    
    clients:
      - url: http://loki:3100/loki/api/v1/push
    
    scrape_configs:
      - job_name: real-time-stock-quotes
        static_configs:
          - targets:
              - localhost
            labels:
              job: stock-app
              __path__: /var/log/real-time-stock-quotes/*.log

  ```
### Step 3: Generate Logs in Spring Boot
  In your service/controller classes, add log statements:
  ```bash
      import org.slf4j.Logger;
      import org.slf4j.LoggerFactory;
      
      private static final Logger logger = LoggerFactory.getLogger(StockQuoteService.class);
      
      logger.info("Fetching stock quote for symbol: {}", symbol);
      logger.warn("Duplicate entry detected for symbol: {} at timestamp {}", symbol, latestDate);
      logger.error("Error fetching stock data: {}", e.getMessage());
  ```
  Logs will be written into logs/app.log and picked up by Promtail.

### Step 4: Access Grafana
  - Open: http://localhost:3000
  - Default credentials:
    - **User**: admin
    - **Pass**: admin
  
  Add a Loki datasource (URL: http://loki:3100) and start querying logs.
  Example LogQL query:
  ```bash
    {app="realTimeStockQuotes", symbol="RELIANCE.BSE"}
  ```

  #### NOTE: If cointainers are not creates, check the status and fix it.
  ```bash
    docker-compose up -d
  ```
  <img width="996" height="135" alt="Image" src="https://github.com/user-attachments/assets/7d66b4e5-3691-4e3b-b4de-a4fb21385dda" />

  Also check all the 3 containers are created or not.
  
  ```bash
    docker ps
  ```
  <img width="1233" height="100" alt="Image" src="https://github.com/user-attachments/assets/920cbe77-6632-48c1-a15c-1a2035bdd642" />

  #### NOTE: If cointainers are not creates, check the status and fix it.
  ```bash
    docker logs loki
    docker logs promtail
  ```
  One of the common issue Will arise in **loki**, if you got this message::
  ```bash
    All-Series:~/Documents/Springboot/new/real-time-stock-quotes-main$ docker logs loki
    mkdir /loki/chunks: permission denied
    error initialising module: compactor
  ```
  **This is a classic Loki startup error 🚨**
  The key part is:
  mkdir /loki/chunks: permission denied
  error initialising module: compactor
  
  
  **🔎 Why it happens**
  
  Your Loki container is trying to write its data under /loki/chunks (inside the container).
  But in your docker-compose.yml, you mounted a host folder (./loki-data:/loki) or similar.
  The folder exists on your host, but permissions are wrong → Loki’s container user cannot write inside.
          
  **✅ How to fix**
  ```bash
      On your host machine:
      # Go to your project folder
      cd ~/Documents/Springboot/new/real-time-stock-quotes-main
      
      # Create the data directory if not exists
      mkdir -p loki-data
      
      # Fix permissions (make it writable for container user)
      sudo chown -R 10001:10001 loki-data
  
      # Once done with this
      docker compose down
      docker-compose up -d
      docker ps
  
      #Now check
  ```

---

## Database Schema

  ```bash
  CREATE TABLE stock_quotes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    symbol VARCHAR(50) NOT NULL,
    open DECIMAL(10, 4),
    high DECIMAL(10, 4),
    low DECIMAL(10, 4),
    close DECIMAL(10, 4),
    volume BIGINT,
    timestamp DATETIME NOT NULL,
    UNIQUE (symbol, timestamp)
  );
  ```

---

## Screenshots

- Screenshort 1: Logs collected by Loki and viewed in Grafana dashboards.

  <img width="1558" height="595" alt="Image" src="https://github.com/user-attachments/assets/0e8478a7-af02-41b7-87a6-3c26b9dd0690" />

- Screenshort 2: Database Structure

  ![image](https://github.com/user-attachments/assets/02ea11fe-0486-4dc2-8603-67794b65f384)

- Screenshort 3: After hitting the url (2 times) : http://localhost:8080/api/stock-quotes/quote/RELIANCE.BSE

  ![image](https://github.com/user-attachments/assets/36f60770-74d9-4753-9fdc-02556a4f44b1)
  
  ![image](https://github.com/user-attachments/assets/676a7edc-f24d-4b3c-8dfa-dd6b7f3460ea)

  ![image](https://github.com/user-attachments/assets/75762717-0f8e-4f2e-b1dc-31b602792e70)

- Screenshort 4: After hitting the url (2 times) : [http://localhost:8080/api/stock-quotes/quote/RELIANCE.BSE](http://localhost:8080/api/stock-quotes/batch-quotes?symbols=RELIANCE.BSE,TCS.BSE,INFY.BSE)

  ![image](https://github.com/user-attachments/assets/f901fddd-3a2f-4a00-9bf7-8c67808b3ace)

  ![image](https://github.com/user-attachments/assets/8504c19f-350a-4002-b166-8adf64245999)

  ![image](https://github.com/user-attachments/assets/10f9aad6-f53e-46d9-a054-60f2a83a12c8)

- Screenshort 5: http://localhost:3100/metrics

  <img width="900" height="460" alt="Image" src="https://github.com/user-attachments/assets/50c9c9c7-2eaa-43fa-bf21-3a9ef85556a7" />

- Screenshort 6: http://localhost:3100/loki/api/v1/labels

  <img width="470" height="257" alt="Image" src="https://github.com/user-attachments/assets/d1311fe3-fa62-4fba-8861-48972380c38c" />
---

## Future Enhancements
  - Implement caching for frequently accessed quotes.
  - Add support for more data providers.
  - Enhance security with RBAC.
  - Improve log visualizations with Grafana dashboards.

---

## License
  This project is licensed under the MIT License. See the LICENSE file for details.

---


## Contribute

Contributions are welcome! If you would like to contribute to this project, feel free to fork the repository, make changes, and submit a pull request.

For any questions, suggestions, or collaboration ideas, you can reach out to:

- **Name**: Pranav Sanjay Manapure  
- **Email**: [manapurepranav03@gmail.com](mailto:manapurepranav03@gmail.com)  
- **LinkedIn**: [linkedin.com/in/pranav-manapure](https://www.linkedin.com/in/pranav-manapure)

---
