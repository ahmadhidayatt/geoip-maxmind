# Spring Boot GeoIP Service

This is a complete Spring Boot project scaffold that provides:
- Endpoint to "find my IP" + geolocation: `GET /api/geo` (uses request IP)
- Endpoint to lookup any IP: `GET /api/geo/{ip}`
- Automatic MaxMind GeoLite2-City database downloader + weekly scheduler
- Fallback to external API if local DB missing
- Dockerfile and README with run instructions
