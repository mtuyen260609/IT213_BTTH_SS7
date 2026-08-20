# LapTech RAG Chatbot

Dự án này xây dựng một hệ thống RAG (Retrieval-Augmented Generation) cho cửa hàng LapTech bằng cách sử dụng Spring AI, Supabase (pgvector), và OpenAI.

## Yêu cầu hệ thống
- Java 21
- Gradle
- Supabase (PostgreSQL with pgvector enabled)
- OpenAI API Key

## Cài đặt và cấu hình
1. Clone project.
2. Tạo file `.env` từ `.env.example` và điền các thông tin kết nối Supabase, OpenAI API Key của bạn.
   ```properties
   SUPABASE_DB_URL=jdbc:postgresql://<your-supabase-host>:6543/postgres
   SUPABASE_DB_USERNAME=postgres.<your-project-id>
   SUPABASE_DB_PASSWORD=<your-password>
   OPENAI_API_KEY=<your-openai-api-key>
   ```
3. Chạy project:
   ```bash
   ./gradlew bootRun
   ```

## Chiến lược Chunking
Trong dự án này, chúng tôi sử dụng `TokenTextSplitter` với cấu hình mặc định (chunk size khoảng 800 token) để an toàn biên dịch và phù hợp với mô hình OpenAI:
- **Kích thước chunk (Chunk size):** Mặc định (800 token) hoặc tuỳ chỉnh xuống 500 token. Lý do: 500-800 token (khoảng 350-600 từ) là độ dài đủ để chứa một đoạn thông tin hoàn chỉnh (như chính sách bảo hành, giờ làm việc), giúp vector embedding giữ được ngữ cảnh tốt mà không bị loãng.
- **Độ chồng lấn (Overlap / Min chunk size):** Mặc định khoảng 350 token (minChunkSize). Lý do: Để đảm bảo không bị cắt ngang một ý quan trọng hoặc một câu dài giữa 2 chunk. Overlap giúp các chunk liên kết ngữ nghĩa với nhau, cải thiện độ chính xác khi truy vấn. Mặc dù `TokenTextSplitter` có thể không dùng thuật ngữ overlap rõ ràng, cơ chế min size của nó giúp giữ các token liền kề.

## Các API
### 1. Nạp dữ liệu (Ingest)
**Endpoint:** `POST /api/v1/admin/ingest-store-info`
**Mô tả:** Đọc file `store-info.txt` trong thư mục `resources/docs`, cắt thành các chunk và lưu vào Supabase. Cơ chế chống trùng lặp sẽ kiểm tra xem bảng `vector_store` đã có dữ liệu chưa.

### 2. Chatbot tra cứu thông tin
**Endpoint:** `POST /api/v1/chat`
**Body:**
```json
{
  "sessionId": "user-123",
  "message": "Cửa hàng có chi nhánh ở Đà Nẵng không?"
}
```
**Mô tả:** Truy vấn thông tin từ Vector DB dựa vào câu hỏi và trả về câu trả lời chính xác, kết hợp Chat Memory (ghi nhớ ngữ cảnh qua `sessionId`).
