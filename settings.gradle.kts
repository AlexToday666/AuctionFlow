rootProject.name = "realtime-auction"

include(
    "libs:events",
    "services:gateway",
    "services:auction-service",
    "services:bidding-service",
    "services:notification-service",
    "services:read-model-service"
)

