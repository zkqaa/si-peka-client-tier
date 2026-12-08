# si-peka-client-tier

Penerapan **3-Tier Architecture Pattern** (Client Tier, Application Tier, Data Tier) dan **Layered Architecture Pattern** (Presentation Layer, Business Logic Layer, Data Access Layer, Data Source Layer) pada studi kasus Aplikasi Desktop **SI-PEKA (Sistem Pengelolaan Kompetisi Esports dan Kas)** berbasis Java Swing menggunakan pustaka MigLayout dan FlatLaf, yang terhubung ke REST API PHP serta WebSocket Server untuk pembaruan data secara *real-time*, serta mendukung eksekusi *background* menggunakan `SwingWorker` sehingga UI tetap interaktif (tidak mengalami *UI Freezing*).

## 3-Tier Architecture Pattern

1. **Client-Tier (Java Swing)** https://github.com/zkqaa/si-peka-client-tier
   * **Presentation Layer** (MVC Pattern)
     * `model`
     * `view`
     * `controller`
     * `service`
     * `api` (HTTP REST Client & WebSocket Client)
     * `worker` (background thread)
     * `util`

2. **Application-Tier (PHP REST API)** https://github.com/zkqaa/si-peka-application-tier
   * **Business Logic Layer**
     * `public` (entry point & routing)
     * `Controller`
     * `Service`
     * `Core` (database connection, response helper & core utilities)
   * **Data Access Layer**
     * `Dao`
   * **Realtime Service (WebSocket Server)** https://github.com/zkqaa/si-peka-realtime-server

3. **Data-Tier (DBMS MySQL)** https://github.com/zkqaa/si-peka-data-tier
   * **Data Source Layer**
     * Database Engine (`db_sipeka`)
     * `sql`
       * `01_schema.sql` (DDL struktur tabel & relasi)
       * `02_seed_sample.sql` (data awal / sample)
       * `db_sipeka_500k.sql` (bulk data 500.000 baris untuk pengujian performa)
