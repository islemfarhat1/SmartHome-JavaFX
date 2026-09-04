# 🏡 SmartHome — Intelligent Home Automation & IoT Simulation

[![Java](https://img.shields.io/badge/Java-21%20LTS-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/21/)
[![JavaFX](https://img.shields.io/badge/JavaFX-21.0.4-007396?style=for-the-badge&logo=java&logoColor=white)](https://openjfx.io/)
[![SQLite](https://img.shields.io/badge/SQLite-3.45.1-003B57?style=for-the-badge&logo=sqlite&logoColor=white)](https://www.sqlite.org/)
[![Google Gemini](https://img.shields.io/badge/Google%20Gemini-API-4285F4?style=for-the-badge&logo=google&logoColor=white)](https://ai.google.dev/)
[![Maven](https://img.shields.io/badge/Build-Maven%203-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)](https://maven.apache.org/)

A modular JavaFX desktop application for centralized smart home management, simulated device automation, energy monitoring, and intelligent assistance. Built with **Java 21 (LTS)**, **JavaFX**, **SQLite** relational persistence, external **weather data integration**, and contextual recommendations powered by the **Google Gemini API**.

---

## 📌 Table of Contents

- [Overview](#-overview)
- [Key Features](#-key-features)
- [System Architecture](#-system-architecture)
- [Design Patterns & OOP Principles](#-design-patterns--oop-principles)
- [Database Schema & Persistence](#-database-schema--persistence)
- [Weather Data & AI Integration](#-weather-data--ai-integration)
- [Project Structure](#-project-structure)
- [Installation & Getting Started](#-installation--getting-started)
- [Environment Configuration](#-environment-configuration)
- [Demo Credentials](#-demo-credentials)
- [Roadmap & Future Enhancements](#-roadmap--future-enhancements)

---

## 🌟 Overview

**SmartHome** is an academic software engineering project designed to simulate and manage an interconnected home ecosystem. It demonstrates clean software craftsmanship by combining **Object-Oriented Design (OOP)**, the **Model-View-Controller (MVC)** pattern, robust **DAO-based persistence**, and external REST API integrations.

The application allows users to organize appliances across rooms, track simulated power consumption, automate home operational modes (*Normal*, *Night*, *Vacation*), and receive contextual energy-saving recommendations.

```
+-------------------------------------------------------------------------+
|                              SMARTHOME UI                               |
|   +-------------------+  +-------------------+  +-------------------+   |
|   |  Live Dashboard   |  | Room & Device Hub |  | AI Energy Advisor |   |
|   +-------------------+  +-------------------+  +-------------------+   |
+-------------------------------------------------------------------------+
                                     |
               +---------------------+---------------------+
               |                     |                     |
     +-------------------+ +-------------------+ +-------------------+
     |  Controllers/MVC  | |   SQLite DAO &    | | External Services |
     |  & State Engine   | |   Sync Service    | | (Gemini, Weather) |
     +-------------------+ +-------------------+ +-------------------+
```

---

## 🚀 Key Features

### 1. Interactive JavaFX Dashboard
- **Live Power Consumption Monitoring:** Visual KPIs and real-time computation of simulated energy consumption (kWh) and efficiency ratings.
- **Active Device Overview:** Instant status indicators (Active/Inactive device count, room state).
- **Home Operational Modes:** Global mode switching (*Normal*, *Night*, *Vacation*) with automated state propagation across simulated appliances.

### 2. Multi-Room & IoT Appliance Simulation
- Object-oriented simulation of domestic appliances:
  - **Lumière:** Brightness adjustment, dimming state, and lifecycle simulation.
  - **Climatisation:** Target temperature control, heating and cooling modes.
  - **Télévision:** Power state, volume, and channel management.
  - **Caméra:** Security monitoring simulation and status tracking.
  - **Porte Intelligente:** Locking mechanism and permission verification.
- Flexible room organization (*Salon, Chambre, Cuisine, Salle de bain, Couloir, Jardin*).

### 3. Weather Data Integration
- Integration with external weather APIs (Open-Meteo & OpenWeatherMap).
- Contextual recommendations based on ambient temperature and conditions (e.g., suggesting thermostat adjustments).

### 4. Ambient AI Assistance (Google Gemini)
- Integrated natural language chatbot to query home state and appliance statuses.
- Automated contextual energy-saving advice and operational reminders based on active devices and house modes.
- Built-in heuristic fallback rules ensuring full functionality even without an API key or when offline.

### 5. Role-Based Access Control (RBAC) & Audit Trail
- Multi-user authentication differentiating **Parent** (full administrative privileges) and **Enfant** (restricted permissions).
- SQLite-backed audit log tracking user actions, state changes, and mode transitions.

---

## 🏗️ System Architecture

The project follows a decoupled **Model-View-Controller (MVC)** architecture combined with the **Data Access Object (DAO)** pattern:

```
src/
├── SystemeMaisonIntelligente.java     # Application Bootstrap & Lifecycle
├── config/                            # Application Configuration
├── controleur/                        # MVC Controllers
│   ├── MaisonControleur.java
│   ├── AppareilControleur.java
│   ├── DashboardControleur.java
│   ├── IAController.java
│   ├── MeteoControleur.java
│   └── UtilisateurControleur.java
├── dao/                               # Persistence Layer (SQLite JDBC)
│   ├── DatabaseManager.java
│   ├── AppareilDAO.java
│   ├── PieceDAO.java
│   ├── UtilisateurDAO.java
│   ├── HistoriqueDAO.java
│   └── DatabaseAuthAdapter.java
├── modele/                            # Domain Entities & Business Rules
│   ├── Maison.java
│   ├── appareils/                     # Specialized simulated IoT devices
│   ├── pieces/                        # Specialized rooms
│   ├── utilisateurs/                  # RBAC, Authentication & Sessions
│   ├── collections/                   # Encapsulated domain collections
│   ├── intelligence/                  # Gemini AI Agent & message builders
│   └── exceptions/                    # Custom domain exceptions
├── service/                           # Background Services & API Clients
│   ├── ServiceMeteoAPI.java
│   ├── SmartHomeChatbot.java
│   └── SynchronisationAppareilsService.java
└── vue/                               # JavaFX UI, Windows & Components
    ├── DashboardPrincipal.java
    ├── FenetreAppareils.java
    ├── FenetrePieces.java
    ├── FenetreConnexion.java
    ├── FenetreConseilsIA.java
    └── composants/WidgetMeteo.java
```

---

## 🧩 Design Patterns & OOP Principles

- **Model-View-Controller (MVC):** Clean separation between business models (`modele/`), UI presentation (`vue/`), and user event handlers (`controleur/`).
- **Data Access Object (DAO):** Abstraction layer isolating relational SQL queries from business logic.
- **Polymorphism & Inheritance:** Abstract `Appareil` and `Piece` base classes specialized into distinct device and room types.
- **Adapter Pattern:** `DatabaseAuthAdapter` providing dual persistence capabilities (relational SQLite + binary serialization fallback).
- **Observer / Listener Pattern:** JavaFX Property bindings and UI event listeners for reactive interface updates.

---

## 💾 Database Schema & Persistence

The application uses **SQLite** for embedded relational storage. Tables are automatically created and initialized on first launch:

- `utilisateurs`: User accounts, hashed passwords, and assigned roles (`PARENT`, `ENFANT`).
- `pieces`: Rooms with unique ID, name, type, and surface area.
- `appareils`: Appliances linked to rooms, storing power ratings, current state, and operational parameters.
- `statistiques`: Historical snapshots of energy metrics and active appliance counts.
- `historique_appareils`: Complete audit log of state modifications and mode switches.
- `historique_ia`: Query and advice history for AI interactions.

> ℹ️ **Self-Healing Storage:** The database file (`smarthome.db`) and auth store (`data/auth_data.ser`) are automatically generated and pre-populated with initial demonstration data if not found on disk.

---

## 🌐 Weather Data & AI Integration

### Weather API Client
The `ServiceMeteoAPI` component fetches weather telemetry asynchronously using Java's `java.net.http.HttpClient`, enabling intelligent HVAC suggestions according to outdoor conditions.

### Google Gemini API Integration
The `IAAgent` uses Java's `HttpClient` to communicate with the Google Gemini API. Contextual prompts are generated with live telemetry (active appliances, operational mode, ambient weather) to deliver targeted energy optimization tips.

### Resilient Fallback Engine
When no API key is provided or in offline environments, the system seamlessly activates an internal heuristic rule engine, ensuring uninterrupted UI flow and zero crashes.

---

## ⚙️ Installation & Getting Started

### Prerequisites
- **JDK 21 (LTS)** or higher configured on your `PATH`.
- **Apache Maven 3.8+** (or your IDE's embedded Maven runner).

### Build & Package
```bash
git clone https://github.com/islemfarhat1/SmartHome-JavaFX.git
cd SmartHome-JavaFX
mvn clean package
```

### Run the Application
Via Maven:
```bash
mvn javafx:run
```
Or run the main class `SystemeMaisonIntelligente` directly from your IDE (IntelliJ IDEA, Eclipse, VS Code).

---

## 🔐 Environment Configuration

External services (Google Gemini API & OpenWeatherMap) are optional and read from environment variables:

| Variable | Description | Required | Default Fallback |
| :--- | :--- | :---: | :--- |
| `GEMINI_API_KEY` | Google Gemini API key | Optional | Heuristic rule-based suggestions |
| `WEATHER_API_KEY` | OpenWeatherMap API key | Optional | Fallback weather simulation |

#### Setting Environment Variables in IntelliJ IDEA:
1. Open **Run** > **Edit Configurations...**
2. Select `SystemeMaisonIntelligente`.
3. In the **Environment variables** field, add:
   ```env
   GEMINI_API_KEY=your_gemini_key;WEATHER_API_KEY=your_weather_key
   ```
4. Save and run.

---

## 🔑 Demo Credentials — For Local Evaluation Only

> ⚠️ **Notice:** These credentials are intended **only for the local demonstration environment** and should not be used in production.

| Username | Password | Role | Permissions |
| :--- | :--- | :--- | :--- |
| `admin` | `admin123` | `PARENT` (Admin) | Full access: device controls, mode switching, room management |
| `enfant` | `enfant123` | `ENFANT` (Restricted) | Limited access: view states and restricted appliance actions |

---

## 🗺️ Roadmap & Future Enhancements

- [ ] MQTT bridge for integration with physical IoT microcontrollers (ESP32 / Raspberry Pi).
- [ ] Exportable energy consumption summaries (PDF & CSV).
- [ ] Customizable scene builder (time-based scheduling & custom triggers).
- [ ] Dark / Light adaptive UI theme switcher.

---

## 👨‍💻 Author

Developed as an academic software engineering project demonstrating modern Java design patterns, clean architecture, and desktop application development.
