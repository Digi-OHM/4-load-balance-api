# โปรเจกต์ Load-Balance API ด้วย Spring Boot

โปรเจกต์นี้เป็นตัวอย่างการรันหลาย Spring Boot API instances ด้วย Docker และ Docker Compose เพื่อรองรับ load balancing สำหรับการพัฒนาและ production

---

## เทคโนโลยีที่ใช้

- **Spring Boot**: 3.5.3
- **Java**: 24/26 (Amazon Corretto/OpenJDK)
- **Maven**: 3.9.11
- **MySQL**: 8.0.x
- **Docker**: เวอร์ชันล่าสุด
- **Docker Compose**: เวอร์ชันล่าสุด
- **OS**: Windows (win32 x64)

---

## โครงสร้างโปรเจกต์

```
.
├── Dockerfile
├── docker-compose-office.yml
├── docker-restart.bat
├── pom.xml
├── README.md
├── src/
├── target/
└── .env
```

- `Dockerfile`: Multi-stage Dockerfile สำหรับ build และ package Spring Boot API
- `docker-compose-office.yml`: กำหนดสอง Spring Boot API instances (`load-balance-api-1` และ `load-balance-api-2`) บน port ต่างกัน
- `docker-restart.bat`: สคริปต์ Windows สำหรับ rebuild, restart container, ตรวจสอบ IP และแสดง URL สำหรับทดสอบ
- `.env`: ไฟล์ตั้งค่าสภาพแวดล้อมของโปรเจกต์

---

## การตั้งค่าสภาพแวดล้อม (`.env`)

สร้างหรือแก้ไขไฟล์ `.env` ที่ root ของโปรเจกต์:

```env
TAG=0.1.0
EXTERNAL_IP_1=http://172.17.48.16:8081
EXTERNAL_IP_2=http://172.17.48.16:8082
EXTERNAL_IP_3=http://load-balance-dev.local:8080
MINIO_IP=http://172.17.48.16:9000

# Profile สามารถเลือก: local, prod
PROFILE_ACTIVE=local
```

- `TAG`: Docker image tag
- `EXTERNAL_IP_1`, `EXTERNAL_IP_2`, `EXTERNAL_IP_3`: URL สำหรับเรียกแต่ละ instance
- `MINIO_IP`: URL สำหรับ MinIO server
- `PROFILE_ACTIVE`: โปรไฟล์ Spring Boot (`local` หรือ `prod`)

---

## การใช้งาน Docker

### 1. Build และรัน containers

รันสคริปต์ batch เพื่อหยุด container เดิม, rebuild และเริ่ม container ใหม่:

```bat
./docker-restart.bat
```

สคริปต์นี้จะทำงานดังนี้:

1. หยุดและลบ container, network, และ volume เดิม
2. Build และ start containers ใน detached mode
3. แสดง container ที่กำลังรันอยู่
4. ตรวจสอบ IP ของเครื่องและแสดง URL สำหรับทดสอบ

### 2. การเข้าถึง API instances

หลังจากรันสคริปต์แล้ว เปิดเบราว์เซอร์หรือ Postman ทดสอบ API:

- Instance 1: `http://<YOUR_IP>:8081/api/process/1`
- Instance 2: `http://<YOUR_IP>:8082/api/process/2`
- Load-balanced proxy (ถ้ามี): `http://load-balance-dev.local:8080/api/process/3`

---

## รายละเอียด Docker Compose

- **Network**: `app-net` (bridge network)
- **Containers**:
  - `load-balance-api-1`: Port `8081` → container port `8080`
  - `load-balance-api-2`: Port `8082` → container port `8080`
- **Restart Policy**: `always` (container จะ restart อัตโนมัติถ้าหยุด)

---

## การ Build ด้วย Maven

- ใช้ Maven เพื่อ build package jar:

```bash
mvn clean package -DskipTests -Dapp.version=<VERSION>
```

- Dockerfile ใช้ multi-stage build:
  - Stage 1: ใช้ Maven builder image สำหรับ compile และ package
  - Stage 2: ใช้ OpenJDK slim image สำหรับ run production jar

---

## หมายเหตุ

- ต้องให้ Docker Desktop รันอยู่บน Windows
- สคริปต์ batch เป็นแบบ Windows; Linux/Mac ต้องปรับเป็น shell script
- Java version 24+ และ Maven 3.9+ เป็น requirement สำหรับ build
- เหมาะสำหรับพัฒนาและทดสอบ Spring Boot API หลาย instance

---

## License

MIT License
