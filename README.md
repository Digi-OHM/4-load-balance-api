# 📌 load-balance-api API

โปรเจกต์ **load-balance-api API** คือระบบ Backend พัฒนาด้วย **Spring Boot 3.5.x (Java 24)**  
มีการออกแบบระบบยืนยันตัวตน (Authentication & Authorization) ผ่าน **JWT** และรองรับการตรวจสอบผู้ใช้งานกับ **ฐานข้อมูล** และ **LDAP**

---

## 🚀 คุณสมบัติหลัก

- ✅ ระบบ Login และ Refresh Token ด้วย **JWT**
- ✅ รองรับการตรวจสอบผู้ใช้งานทั้ง Database (JPA) และ **LDAP Authentication**
- ✅ ใช้ **Spring Security** ป้องกัน API และกำหนดสิทธิ์การเข้าถึง
- ✅ มีการจัดการ Dependency ด้วย **Maven**
- ✅ รองรับการ Deploy ผ่าน **Docker + Docker Compose**
- ✅ มี **Swagger UI** สำหรับเอกสาร API

---

## 🛠️ เทคโนโลยีที่ใช้

- **Java 24**
- **Spring Boot 3.5.3**
- **Spring Security + JWT (jjwt)**
- **Spring Data JPA (Hibernate)**
- **PostgreSQL**
- **Lombok**
- **Springdoc OpenAPI (Swagger UI)**
- **Docker / Docker Compose**
- **spring-dotenv** (โหลด config จาก `.env`)

---

## ⚙️ การติดตั้งและการใช้งาน

### 1. Clone โปรเจกต์
