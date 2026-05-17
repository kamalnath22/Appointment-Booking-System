#!/bin/bash

echo "Starting Application Environment..."

# Start the Spring Boot backend in the background
echo "Starting Backend (Spring Boot)..."
mvn spring-boot:run &
BACKEND_PID=$!

# Wait for backend to start up
sleep 5

# Start the Vite React frontend
echo "Starting Frontend (React + Tailwind)..."
cd frontend
npm run dev &
FRONTEND_PID=$!

echo "Both systems are running."
echo "Backend API: http://localhost:8080/api"
echo "Swagger UI: http://localhost:8080/swagger-ui/index.html"
echo "Frontend UI: http://localhost:5173"
echo "Press CTRL+C to stop both."

# Wait indefinitely
wait $BACKEND_PID $FRONTEND_PID
