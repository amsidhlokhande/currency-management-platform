# ⚙️ Config Server (Spring Cloud Config)

Centralized profile-aware Configuration Server with native search locations.

* **Port**: `:8888`
* **Health Check**: `http://localhost:8888/actuator/health`
* **Configuration Search Location**: `classpath:/shared-configs`
* **Dynamic Property Refresh**: Supported via `/actuator/refresh`
