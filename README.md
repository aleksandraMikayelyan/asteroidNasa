#  Asteroid Radar API

> An exercise for reading asteroid data from the NASA NeoWs API.

![Java](https://img.shields.io/badge/Java-17-orange?style=flat-square&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.2-brightgreen?style=flat-square&logo=springboot)
![Maven](https://img.shields.io/badge/Maven-3.x-red?style=flat-square&logo=apachemaven)
![License](https://img.shields.io/badge/License-MIT-blue?style=flat-square)

---

##  What it does

Exposes a single REST endpoint that queries NASA's **Near Earth Object Web Service (NeoWs)** and returns the **top 3 largest potentially hazardous asteroids** approaching Earth within a given date range.

---

##  Endpoint

```
GET /asteroids?days={1–7}
```

| Parameter | Type    | Required | Description                          |
|-----------|---------|----------|--------------------------------------|
| `days`    | Integer | ✅ Yes   | Number of days to look ahead (1 – 7) |

### Example request

```bash
curl "http://localhost:8080/asteroids?days=3"
```

### Example response

```json
[
  {
    "nombre": "(2024) XK1",
    "diametro": 1.243,
    "velocidad": "87432.12",
    "fecha": "2024-04-10",
    "planeta": "Earth"
  },
  ...
]
```

### Error responses

| Scenario                  | Status | Message                                      |
|---------------------------|--------|----------------------------------------------|
| Missing `days` param      | `400`  | El parámetro 'days' es obligatorio           |
| `days` outside 1–7 range  | `400`  | El parámetro 'days' debe ser menor o igual a 7 |
| NASA API unreachable      | `502`  | NASA API error: ...                          |

---

## 🏗️ Architecture

```
src/main/java/com/atmira/asteroids/
│
├── controller/         # REST layer — validates input, returns JSON
├── service/            # Business logic — filters, sorts, maps
├── client/             # NASA API integration — HTTP calls
├── dto/
│   ├── AsteroidDto     # Response model
│   └── nasa/           # NASA API response models
├── exception/          # GlobalExceptionHandler + custom exceptions
└── config/             # RestTemplate bean
```

Built following **SOLID principles**: interfaces for `NasaApiClient` and `AsteroidService` decouple layers and make testing easy with Mockito mocks.

---

## 🧪 Tests

```bash
# Run all tests
./mvnw test
```

| Class                    | Type        | Coverage                              |
|--------------------------|-------------|---------------------------------------|
| `AsteroidServiceTest`    | Unit        | Filtering, sorting, mapping, edge cases |
| `AsteroidControllerTest` | Web (MockMvc) | HTTP responses, validation, error handling |

---

## ⚙️ Setup & Run

### Prerequisites

- Java 17+
- No Maven installation needed (wrapper included)

### Clone & run

```bash
git clone https://github.com/<your-username>/asteroid-api.git
cd asteroid-api
./mvnw spring-boot:run        # Linux / macOS
.\mvnw spring-boot:run        # Windows PowerShell
```

The API will be available at `http://localhost:8080`.

### Configuration

Edit `src/main/resources/application.properties`:

```properties
nasa.api.url=https://api.nasa.gov/neo/rest/v1/feed
nasa.api.key=YOUR_API_KEY_HERE
nasa.api.top-results=3
```

Get your free API key at [https://api.nasa.gov](https://api.nasa.gov).

---

##  Tech stack

| Tool           | Purpose                        |
|----------------|--------------------------------|
| Spring Boot 3  | Web framework                  |
| Spring Validation | Request parameter validation |
| RestTemplate   | NASA API HTTP client           |
| Lombok         | Boilerplate reduction          |
| JUnit 5        | Test framework                 |
| Mockito        | Mocking in unit tests          |

---

##  Data source

Powered by [NASA NeoWs API](https://api.nasa.gov/) — Near Earth Object Web Service.
