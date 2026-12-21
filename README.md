# 🌦️ Weather Forecast Web App

A dynamic Java web application that fetches and displays real-time weather metrics for any city worldwide using the **OpenWeatherMap REST API**. Built with **Java Servlets, JSP, HTML, CSS, and JavaScript**, containerized with **Docker (Apache Tomcat 9)**, and deployed on **Render**.

🔗 **Live Demo:** [https://weather-forecast-app-ir08.onrender.com](https://weather-forecast-app-ir08.onrender.com)  
*(Note: Hosted on Render's free tier — initial load may take 30–50 seconds if the server is waking up from sleep.)*

---

## ✨ Features

* **Real-Time Weather Metrics:** Displays live temperature (°C), weather condition, humidity (%), and wind speed (km/h).
* **Dynamic Weather Icons:** Automatically updates weather visuals based on current conditions (`Clouds`, `Clear`, `Rain`, `Mist`, `Snow`, `Haze`, etc.).
* **Accurate City Local Time:** Uses OpenWeatherMap's `timezone` offset with Java's `java.time` API to display each searched city's exact local date and time.
* **Robust Error Handling:** Gracefully handles invalid/misspelled city names, empty inputs, timeouts, and API errors without server crashes.
* **Secure API Key Management:** Reads the OpenWeatherMap API key via environment variables (`OPENWEATHER_API_KEY`) instead of hardcoding credentials in source code.
* **Dockerized Deployment:** Packaged with a custom `Dockerfile` on `tomcat:9.0-jdk17` for portable deployment.

---

## 🛠️ Tech Stack

* **Backend:** Java, Servlets (`javax.servlet`), JSP, Gson (JSON Parsing)
* **Frontend:** HTML5, CSS3, JavaScript, Font Awesome
* **API:** OpenWeatherMap Current Weather Data API
* **Server & Deployment:** Apache Tomcat 9, Docker, Render

---

## 📂 Project Structure

```text
Weather_Prj/
├── src/
│   └── main/
│       ├── java/com/weather/
│       │   └── MyServlet.java       # Handles API calls, JSON parsing, timezone & error handling
│       └── webapp/                  # (or WebContent/)
│           ├── index.html           # Landing & search page
│           ├── index.jsp            # Dynamic weather results view
│           ├── style.css            # UI styling
│           ├── myScript.js          # Dynamic weather icon mapping
│           ├── images/              # App assets
│           └── WEB-INF/lib/         # Gson JAR dependency
└── Dockerfile                       # Tomcat 9 + JDK 17 container configuration
```

---

## 🚀 Run Locally

### Option 1: Using Docker (Recommended)
1. **Clone the repository:**
   ```bash
   git clone [https://github.com/Mayank9812/Weather_Prj.git](https://github.com/Mayank9812/Weather_Prj.git)
   cd Weather_Prj
   ```
2. **Build the Docker image:**
   ```bash
   docker build -t weather-forecast-app .
   ```
3. **Run the container with your OpenWeatherMap API key:**
   ```bash
   docker run -p 8080:8080 -e OPENWEATHER_API_KEY=your_api_key_here weather-forecast-app
   ```
4. Open `http://localhost:8080` in your browser.

### Option 2: Using Eclipse + Apache Tomcat 9
1. Import `Weather_Prj` as an existing **Dynamic Web Project** in Eclipse.
2. Ensure `gson-*.jar` is inside `WEB-INF/lib`.
3. Add `OPENWEATHER_API_KEY` in Eclipse's Tomcat Run Configuration (**Run Configurations → Environment**).
4. Run on **Apache Tomcat v9.0**.

---

## 🔐 Environment Variables

| Variable | Description |
| :--- | :--- |
| `OPENWEATHER_API_KEY` | Your API key from [OpenWeatherMap](https://openweathermap.org/api) |

---

## 👨‍💻 Author

**Mayank Pal**  
GitHub: [@Mayank9812](https://github.com/Mayank9812)