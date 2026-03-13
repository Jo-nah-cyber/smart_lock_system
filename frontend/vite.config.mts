import { defineConfig } from "vite";
import react from "@vitejs/plugin-react-swc";

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      "/auth": "http://localhost:8080",
      "/locations": "http://localhost:8080",
      "/terminals": "http://localhost:8080",
      "/lockers": "http://localhost:8080",
      "/reserve": "http://localhost:8080",
      "/unlock": "http://localhost:8080",
      "/admin": "http://localhost:8080"
    }
  }
});

