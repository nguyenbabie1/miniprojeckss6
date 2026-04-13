# EDU-PATH - He thong quan ly khoa hoc

Mini project mo phong phan he quan ly khoa hoc tieng Anh cho nhan vien hoc vu, duoc xay dung bang Spring MVC + Thymeleaf, chay tren Tomcat 10 va JDK 17.

## 1) Muc tieu

Ung dung cho phep:
- Tra cuu danh sach khoa hoc theo `Level` va `Hoc phi toi da`.
- Xem chi tiet lo trinh hoc theo `Course Code`.
- Cap nhat hoc phi va ngay khai giang cua khoa hoc.
- Huy khoa hoc co rang buoc nghiep vu (chi huy khi chua co hoc vien).

## 2) Cong nghe su dung

- Java 17
- Spring Web MVC 6
- Thymeleaf + Thymeleaf Layout Dialect
- Gradle (dong goi WAR)
- Tomcat 10 (Servlet/Jakarta EE 10)

## 3) Cau truc du an

```
src/main/java/org/example/btth
├── config
│   ├── WebAppInitializer.java
│   └── WebConfig.java
├── controller
│   ├── CourseController.java
│   └── HomeController.java
├── model
│   └── Course.java
├── repository
│   └── CourseRepository.java
└── service
    └── CourseService.java

src/main/webapp
├── assets/css/style.css
└── WEB-INF/templates
    ├── layout/main-layout.html
    └── course
        ├── list.html
        ├── detail.html
        ├── edit.html
        └── consult.html
```

## 4) Mo ta chuc nang theo SRS

### Chuc nang 1 - Layout he thong
- Layout goc tai `layout/main-layout.html`.
- Gom `Header`, `Navbar`, va vung `layout:fragment="content"`.
- Tat ca trang con (`list`, `detail`, `edit`, `consult`) deu ke thua layout qua `layout:decorate`.

### Chuc nang 2 - Danh sach va loc khoa hoc
- Endpoint: `GET /course/list`
- Input:
  - `level` (`ALL`, `Beginner`, `Intermediate`, `Advanced`)
  - `maxFee` (hoc phi toi da)
- Controller dung `@RequestParam(defaultValue = ...)`.
- Neu khong co ket qua, hien thong bao:
  - `Hien chua co lop hoc phu hop voi trinh do nay`
- Hoc phi hien thi bang `#numbers.formatDecimal(... ) + ' VNĐ'`.

### Chuc nang 3 - Chi tiet lo trinh
- Endpoint: `GET /course/detail/{code}`
- Nhan `code` bang `@PathVariable`.
- Hien thi day du: ten khoa, lo trinh, giang vien, thoi luong, hoc phi.
- Neu khoa hoc da day (`isFull()`), hien nhan `HET CHO` bang `th:if`.

### Chuc nang 4 - Cap nhat khoa hoc
- Form binding voi `th:object="${course}"`.
- Cho phep sua:
  - `fee`
  - `startDate`
- Endpoint:
  - Form: `GET /course/edit/{id}`
  - Submit: `POST /course/edit`
- Sau khi luu thanh cong redirect ve danh sach theo PRG:
  - `redirect:/course/list`

### Chuc nang 5 - Huy khoa hoc
- Nut huy tai tung dong trong trang danh sach.
- Endpoint: `POST /course/delete/{id}`
- Rang buoc:
  - Chi huy khi `studentCount == 0`
  - Neu da co hoc vien: `Khong the huy khoa hoc da co hoc vien dang ky`

## 5) Mock data

Repository khoi tao san danh sach khoa hoc tinh (5 khoa):
- IELTS-6.5
- ENG-BASIC
- TOEIC-750
- SPEAK-B1
- KID-START

## 6) Huong dan chay du an

### Cach 1: Build WAR bang Gradle

```bash
./gradlew clean build
```

File WAR sau build:
- `build/libs/btth-1.0-SNAPSHOT.war`

### Cach 2: Deploy len Tomcat 10

1. Cai dat JDK 17 va dat `JAVA_HOME`.
2. Cai dat Tomcat 10.
3. Copy file `btth-1.0-SNAPSHOT.war` vao thu muc `tomcat/webapps/`.
4. Start Tomcat:
   - Windows: `tomcat/bin/startup.bat`
   - Linux/Mac: `tomcat/bin/startup.sh`
5. Truy cap:
   - `http://localhost:8080/btth-1.0-SNAPSHOT/`
   - Hoac:
   - `http://localhost:8080/btth-1.0-SNAPSHOT/course/list`

## 7) PlantUML luong nghiep vu (1-5)

### Flow 1 - Tra cuu theo Level

```plantuml
@startuml
participant "Hoc vien (Browser)" as User
participant "CourseController" as Ctrl
participant "CourseService" as Svc
participant "CourseList (Thymeleaf)" as View

User -> View : Chon Level = Intermediate
View -> Ctrl : GET /course/list?level=Intermediate
Ctrl -> Svc : filterCourses("Intermediate", defaultMaxFee)
Svc --> Ctrl : List<Course>
Ctrl -> View : model.addAttribute("courses", list)
View --> User : Hien thi danh sach khoa phu hop
@enduml
```

### Flow 2 - Xem chi tiet khoa hoc

```plantuml
@startuml
participant "Hoc vien" as User
participant "CourseController" as Ctrl
participant "CourseService" as Svc
participant "CourseDetail (Thymeleaf)" as View

User -> Ctrl : GET /course/detail/IELTS-6.5
Ctrl -> Svc : getByCode("IELTS-6.5")
Svc --> Ctrl : Optional<Course>
Ctrl -> View : model.addAttribute("course", course)
View --> User : Hien thi thong tin + nhan HET CHO (neu day)
@enduml
```

### Flow 3 - Cap nhat khoa hoc (PRG)

```plantuml
@startuml
participant "Hoc vu" as Admin
participant "EditForm" as Form
participant "CourseController" as Ctrl
participant "CourseService" as Svc

Admin -> Ctrl : GET /course/edit/{id}
Ctrl -> Svc : getById(id)
Svc --> Ctrl : Course
Ctrl -> Form : Render form voi th:object
Admin -> Ctrl : POST /course/edit (fee, startDate)
Ctrl -> Svc : updateCourse(course)
Svc --> Ctrl : saved
Ctrl --> Admin : redirect:/course/list
@enduml
```

### Flow 4 - Huy khoa hoc thanh cong

```plantuml
@startuml
participant "Hoc vu" as Admin
participant "CourseController" as Ctrl
participant "CourseService" as Svc
participant "CourseRepository" as Repo

Admin -> Ctrl : POST /course/delete/2
Ctrl -> Svc : deleteCourse(2)
Svc -> Repo : findById(2)
Repo --> Svc : Course(studentCount=0)
Svc -> Repo : deleteById(2)
Repo --> Svc : true
Svc --> Ctrl : true
Ctrl --> Admin : redirect:/course/list + successMessage
@enduml
```

### Flow 5 - Huy khoa hoc that bai (da co hoc vien)

```plantuml
@startuml
participant "Hoc vu" as Admin
participant "CourseController" as Ctrl
participant "CourseService" as Svc
participant "CourseRepository" as Repo

Admin -> Ctrl : POST /course/delete/1
Ctrl -> Svc : deleteCourse(1)
Svc -> Repo : findById(1)
Repo --> Svc : Course(studentCount>0)
Svc --> Ctrl : false
Ctrl --> Admin : redirect:/course/list + errorMessage
@enduml
```

## 8) Mo rong de xuat

- Bo sung validation chi tiet cho form update (`@Valid`, `BindingResult`).
- Responsive UI tot hon cho mobile.
- Them phan quyen don gian theo role trong memory.
- Them trang quan ly thong bao redirect theo tung tinh huong.

