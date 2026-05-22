# PHÂN TÍCH BÀI 2 - CHẶN HÀNH ĐỘNG BẰNG NGOẠI LỆ

## 1. Vì sao chỉ in log trong `@Before` Advice KHÔNG thể ngăn chặn phương thức gốc thực thi?

### 1.1. Bản chất của `@Before` Advice trong Spring AOP

- `@Before` là một loại Advice được Spring AOP gọi **trước** khi phương thức gốc (target method) được thực thi.
- Sau khi `@Before` chạy xong **một cách bình thường** (return void, không ném exception), proxy của Spring sẽ **tiếp tục gọi** phương thức gốc theo đúng luồng đã được thiết kế.
- Nói cách khác, `@Before` không có quyền "quyết định có chạy phương thức gốc hay không" thông qua giá trị trả về (vì nó là `void`). Cách duy nhất để chặn luồng chạy là **ném ra một Exception**.

### 1.2. Vì sao `System.out.println` không có tác dụng chặn?

- `System.out.println(...)` chỉ là một lệnh **ghi chuỗi ra luồng standard output**. Đây là một thao tác I/O thông thường, hoàn toàn không liên quan gì tới control-flow của JVM hay tới Spring AOP proxy.
- Khi câu lệnh `System.out.println` chạy xong, JVM tiếp tục thực thi câu lệnh kế tiếp trong Advice. Khi Advice kết thúc bình thường, proxy sẽ gọi tiếp `productService.addProduct(...)` như chưa có chuyện gì xảy ra.
- Vì vậy, dù màn hình có hiện ra dòng chữ "TRUY CẬP BỊ TỪ CHỐI", thì sản phẩm vẫn được thêm vào hệ thống một cách bình thường. Đây chính là lỗ hổng nghiệp vụ.

### 1.3. Cách duy nhất để chặn luồng chạy từ `@Before`

- Phải **ném ra một `RuntimeException`** (hoặc một custom exception kế thừa `RuntimeException`, ví dụ `AccessDeniedException`).
- Khi Advice ném exception:
  1. Proxy của Spring sẽ **không gọi tiếp** phương thức gốc.
  2. Exception được lan truyền ngược về phía gọi (caller), khiến toàn bộ giao dịch nghiệp vụ bị huỷ bỏ.
  3. Caller có thể bắt exception này để xử lý (trả lỗi 403 cho client, log, rollback transaction, v.v.).
- Đây là điểm khác biệt cốt lõi giữa "thông báo lỗi" (chỉ là log) và "chặn lỗi" (cắt đứt luồng chạy bằng exception).

## 2. Tóm gọn

| Hành động trong `@Before`              | Phương thức gốc có chạy? | Có chặn được nghiệp vụ? |
| -------------------------------------- | ------------------------ | ----------------------- |
| `System.out.println("...")`            | CÓ chạy                  | KHÔNG                   |
| `log.warn("...")`                      | CÓ chạy                  | KHÔNG                   |
| `throw new RuntimeException(...)`      | KHÔNG chạy               | CÓ                      |
| `throw new AccessDeniedException(...)` | KHÔNG chạy               | CÓ                      |

## 3. Kết luận

Để bảo vệ tài nguyên nghiệp vụ (như chức năng `addProduct`), `@Before` Advice **bắt buộc phải ném ra Exception** khi phát hiện vi phạm quyền. In log chỉ phục vụ mục đích quan sát, không phải mục đích bảo mật.
