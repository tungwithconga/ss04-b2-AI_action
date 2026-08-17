# Bài 2 — Thiết kế lớp cấu trúc dữ liệu bóc tách phòng thủ

## Kết luận lựa chọn

Phương án tối ưu là **Phương án 2: BeanOutputConverter -> IncidentExtraction record DTO -> validation/mapping -> IncidentReport JPA Entity**.

LLM là nguồn dữ liệu không đáng tin tuyệt đối. Dữ liệu AI tạo ra phải được coi là dữ liệu đầu vào bên ngoài, vì vậy không nên cho AI ghi trực tiếp vào object đại diện cho trạng thái persistence của hệ thống.

## So sánh hai phương án

### Phương án 1 — bóc tách trực tiếp vào JPA Entity

**Ưu điểm**

- Ít class hơn.
- Ít code mapping hơn.
- Luồng xử lý ngắn: LLM -> Entity -> Repository.
- Có thể phù hợp với prototype rất nhỏ.

**Nhược điểm dưới góc nhìn Defensive Programming**

1. **LLM được quyền tác động trực tiếp vào persistence model.**  
   Nếu schema Entity chứa các trường như `id`, `reportedAt`, `status`, `approved`, `createdBy`..., những trường này có nguy cơ xuất hiện trong schema mà AI nhìn thấy hoặc bị deserialize không đúng mục đích.

2. **Ranh giới tin cậy bị phá vỡ.**  
   Entity là dữ liệu đã được hệ thống chấp nhận; output từ AI chỉ là dữ liệu đề xuất. Gộp hai vai trò làm một khiến hệ thống khó xác định thời điểm dữ liệu đã được kiểm tra.

3. **ID auto-generated không thuộc trách nhiệm của AI.**  
   Trường `@Id @GeneratedValue` phải do persistence provider/database quản lý. Đưa Entity trực tiếp cho converter tạo ra coupling không cần thiết giữa schema AI và schema DB.

4. **Nullable của LLM và nullable của Database khác nhau.**  
   LLM có thể bỏ trường, trả `null`, chuỗi rỗng hoặc giá trị sai enum. Trong khi cột DB có thể `nullable=false`. Nếu lưu thẳng, lỗi chỉ xuất hiện muộn ở tầng Hibernate/Database.

5. **Entity bị phụ thuộc vào format đầu ra AI.**  
   Thay prompt hoặc đổi tên field AI có thể buộc phải sửa persistence model hoặc annotation.

6. **Khó kiểm soát invariant.**  
   Entity có thể rơi vào trạng thái không hợp lệ trong khoảng thời gian từ deserialize tới lúc Hibernate flush.

7. **Yêu cầu của JPA/Hibernate.**  
   Entity phải tuân thủ quy tắc persistence như no-arg constructor public/protected, identity, lifecycle và proxy. Những yêu cầu này không liên quan tới bài toán bóc tách AI nhưng lại bị kéo sang serialization/deserialization.

### Phương án 2 — Record DTO trung gian

**Ưu điểm**

1. **Tạo trust boundary rõ ràng.**  
   `IncidentExtraction` là dữ liệu chưa tin cậy. `IncidentReport` là domain/persistence state đã qua kiểm tra.

2. **Record phù hợp với structured output.**  
   DTO record ngắn, immutable theo cấu trúc, không cần setter và thể hiện rõ schema AI phải trả.

3. **Không expose ID và trường hệ thống cho AI.**  
   `id`, `reportedAt` và các trường nội bộ chỉ tồn tại ở Entity.

4. **Có chỗ để normalize dữ liệu.**  
   Ví dụ biển số được uppercase, loại sự cố được mapping sang enum, severity được whitelist.

5. **Fail fast trước persistence.**  
   Dữ liệu rỗng/sai format bị từ chối tại mapper thay vì chờ lỗi constraint DB.

6. **Giảm coupling.**  
   Schema AI có thể thay đổi độc lập hơn với schema database.

7. **Dễ audit/test.**  
   Có thể test riêng extraction, validation, mapping và persistence.

**Nhược điểm**

- Tăng số class.
- Có thêm code mapping.
- Nếu DTO và Entity có hàng chục trường giống nhau, cần quản lý mapper cẩn thận.
- Có thể dùng MapStruct trong hệ thống lớn, nhưng validation nghiệp vụ vẫn nên viết rõ ràng.

## Tại sao Entity cần constructor mặc định?

JPA yêu cầu Entity có constructor không tham số `public` hoặc `protected`. Hibernate cần constructor này để tạo instance khi hydrate dữ liệu từ database.

Trong project:

```java
protected IncidentReport() {
}
```

Constructor nghiệp vụ riêng bắt buộc các invariant hợp lệ trước khi tạo Entity.

## ID auto-generated

```java
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;
```

`id` không xuất hiện trong `IncidentExtraction`. AI không được phép quyết định primary key.

## Nullable

Các field nghiệp vụ quan trọng được khai báo:

```java
@Column(nullable = false)
```

Nhưng không chỉ dựa vào DB constraint. Mapper và constructor kiểm tra trước để **fail fast**, giúp lỗi gần nguồn hơn và dễ debug hơn.

## Luồng đề xuất

```text
Tin nhắn tài xế
       |
       v
      LLM
       |
       v
BeanOutputConverter<IncidentExtraction>
       |
       v
IncidentExtraction (UNTRUSTED)
       |
       v
Validate / Normalize / Map
       |
       v
IncidentReport (TRUSTED DOMAIN STATE)
       |
       v
JpaRepository.save()
       |
       v
Database
```

## Chạy project

```bash
mvn clean spring-boot:run
```

Ứng dụng dùng H2 in-memory nên không cần cài database ngoài.

Log dự kiến:

```text
... Started DefensiveExtractionApplication ...
IncidentExtraction record initialized successfully: IncidentExtraction[driverName=Nguyen Van A, vehicleCode=29H-12345, incidentType=DELIVERY_DELAY, description=Xe gặp sự cố lốp trên cao tốc, location=Km 25 - Cao tốc, severity=MEDIUM]
IncidentReport entity persisted successfully with id: 1
Defensive mapping completed successfully.
```

Ba dòng cuối là minh chứng rằng:

- `BeanOutputConverter` tạo được Java Record.
- Mapper tạo được JPA Entity hợp lệ.
- Hibernate persist Entity thành công và sinh ID.

## Cấu trúc project

```text
src/main/java/com/rikkei/incident/
├── DefensiveExtractionApplication.java
├── dto/
│   └── IncidentExtraction.java
├── entity/
│   └── IncidentReport.java
├── mapper/
│   └── IncidentMapper.java
└── repository/
    └── IncidentReportRepository.java
```
