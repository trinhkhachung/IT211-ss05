# [Bài tập 1]: Nguyên tắc cơ bản của REST

## I. Mục tiêu
Nắm được các nguyên tắc chính khi thiết kế REST API.

## II. Yêu cầu & Đáp án

### 1. Quy tắc đặt tên URL (Naming Convention)
* **Câu hỏi:** REST yêu cầu dùng danh từ (số nhiều) cho đường dẫn (URL), không dùng động từ. Đúng hay sai? Cho ví dụ đúng và sai.
    * **Trả lời:** **Đúng**. Trong REST, URL đại diện cho một tài nguyên (resource) nên bắt buộc phải sử dụng danh từ. Các hành động thao tác (thêm, sửa, xóa, lấy dữ liệu) sẽ được thể hiện thông qua các phương thức HTTP (HTTP Methods) thay vì đưa vào URL.
    * **Ví dụ đúng:** `/products` (Lấy danh sách sản phẩm).
    * **Ví dụ sai:** `/getProducts` (Chứa động từ `get` trong đường dẫn).

* **Câu hỏi:** Hãy tự cho 2 ví dụ đúng và 2 ví dụ sai cho API quản lý sinh viên.
    * **2 ví dụ đúng:**
        1. `GET /students` (Lấy toàn bộ danh sách sinh viên).
        2. `GET /students/B24DTCN159` (Lấy thông tin chi tiết của một sinh viên cụ thể qua mã ID).
    * **2 ví dụ sai:**
        1. `POST /createNewStudent` (Sử dụng động từ hành động `createNew`).
        2. `POST /students/delete/123` (Sử dụng động từ `delete` trong cấu trúc đường dẫn).

---

### 2. Các phương thức HTTP (HTTP Methods)

| Method | Mục đích chính | Có body không? (thường) |
| :--- | :--- | :--- |
| **GET** | Lấy hoặc đọc thông tin tài nguyên từ server. | Không |
| **POST** | Tạo mới một tài nguyên trên server. | Có |
| **PUT** | Cập nhật hoặc thay thế/ghi đè toàn bộ tài nguyên. | Có |
| **PATCH** | Cập nhật một phần (cục bộ) các trường của tài nguyên. | Có |
| **DELETE** | Xóa một tài nguyên cụ thể khỏi server. | Không |

---

### 3. Phân biệt PUT và PATCH qua ví dụ nhỏ
* **Giả sử có một sản phẩm gốc:** `{ "id": 1, "name": "Bút bi", "price": 5000 }`
* **Nếu dùng `PUT /products/1` với body `{ "name": "Bút mực" }`:**
    * **Kết quả:** Sản phẩm sẽ bị ghi đè hoàn toàn thành `{ "id": 1, "name": "Bút mực", "price": null }` (Trường `price` không được gửi lên sẽ bị ghi đè thành `null` hoặc mất hoàn toàn dữ liệu cũ tùy vào cấu hình server).
* **Nếu dùng `PATCH /products/1` với cùng body dữ liệu đó:**
    * **Kết quả:** Sản phẩm sau cập nhật sẽ là `{ "id": 1, "name": "Bút mực", "price": 5000 }` (Chỉ thay đổi giá trị của trường `name`, giữ nguyên vẹn giá trị hiện tại của trường `price`).
* **Giải thích sự khác biệt:** `PUT` hoạt động theo cơ chế **thay thế hoàn toàn** (Replace/Ghi đè), yêu cầu client gửi toàn bộ object lên. Trong khi đó, `PATCH` hoạt động theo cơ chế **cập nhật cục bộ** (Partial Update), chỉ chỉnh sửa những trường cụ thể được truyền trong request body và bảo toàn các dữ liệu còn lại.

---

### 4. Mã trạng thái HTTP (Status Codes)

| Mã | Ý nghĩa | Tình huống ví dụ |
| :--- | :--- | :--- |
| **200** | **OK:** Yêu cầu xử lý thành công và dữ liệu được trả về. | Gửi `GET /students` thành công, server trả về danh sách các sinh viên trong hệ thống. |
| **201** | **Created:** Tài nguyên mới đã được khởi tạo thành công. | Gửi `POST /students` hợp lệ, hệ thống tạo và lưu thành công một bản ghi sinh viên mới vào Database. |
| **204** | **No Content:** Xử lý thành công nhưng không có nội dung trả về trong phần body. | Gửi `DELETE /students/123` để xóa sinh viên, hệ thống xóa thành công và không cần trả về thông tin đối tượng nào. |
| **400** | **Bad Request:** Lỗi từ phía client do dữ liệu gửi lên không đúng định dạng. | Gửi `POST /students` tạo mới sinh viên nhưng cấu trúc JSON bị sai cú pháp hoặc thiếu trường bắt buộc. |
| **404** | **Not Found:** Không tìm thấy tài nguyên yêu cầu trên máy chủ. | Gửi `GET /students/999` nhưng mã sinh viên `999` không hề tồn tại trong cơ sở dữ liệu. |
| **500** | **Internal Server Error:** Lỗi không mong muốn phát sinh từ phía hệ thống/máy chủ. | Mã nguồn xử lý trên server bị crash (ví dụ: lỗi `NullPointerException`) hoặc server bị mất kết nối tới Database. |