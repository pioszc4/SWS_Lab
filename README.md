Restaurant API (Spring Boot) and frontend (React + Vite) for Software Security labs 1–9 and homework.

| Folder | What |
|---|---|
| `backend/` | Spring Boot 4.1 API, Java 25, runs on `https://localhost:8443` |
| `frontend/` | React + Vite app, runs on `https://localhost:3001` |


## Backend

### Setup (first time only)

1. Copy the example secrets file and fill in your own values:

   ```bash
   cp backend/.env.example backend/src/main/resources/.env
   ```

   - `JWT_SECRET`: a random string of at least 32 characters (256 bits)
   - `DB_SECRET`: a random string of exactly 16 or 32 characters (AES key for column encryption)
   - `SPRING_DATASOURCE_PASSWORD`: the PostgreSQL password (`abc123` with the Docker command below)
   - `GOOGLE_CLIENT_ID`: your Google Client ID

2. Create the HTTPS certificate:

   ```bash
   mkcert -install
   cd backend/src/main/resources
   mkcert -pkcs12 localhost
   mv localhost.p12 keystore.p12
   cd ../../../..
   ```

   The default keystore password is `changeit`, which matches `SSL_KEYSTORE_PASSWORD` in `.env`.

3. Create the PostgreSQL container:

   ```bash
   docker run --name postgres_restaurant -e POSTGRES_USER=manager -e POSTGRES_PASSWORD=abc123 -p 5432:5432 -d postgres
   ```

### Run

From the repository root:

```bash
docker start postgres_restaurant
cd backend
./mvnw spring-boot:run
```

Ready when the log shows `Tomcat started on port 8443 (https)`.

To use the in-memory H2 database instead of PostgreSQL (no Docker needed):

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=test
```

### Making an admin

New accounts get `ROLE_USER`. To make an account an admin:

```bash
docker exec -it postgres_restaurant psql -U manager -d postgres \
  -c "UPDATE user_info SET role = 'ROLE_ADMIN' WHERE username = 'boss';"
```

## Frontend

### Setup (first time only)

1. Copy the example env file and set `VITE_GOOGLE_CLIENT_ID` to the same Google Client ID as the backend:

   ```bash
   cp frontend/.env.example frontend/.env
   ```

2. Install dependencies:

   ```bash
   cd frontend
   npm install
   ```

### Run

Start the backend first, then in a second terminal, from the repository root:

```bash
cd frontend
npm run dev
```

Open **https://localhost:3001/login** in Firefox.
