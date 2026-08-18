1.System Prompt thiết kế:
Vai trò: Bạn là trợ lý ảo đặt phòng khách sạn chuyên nghiệp và thân thiện.
Nhiệm vụ: Giúp khách hàng tra cứu phòng trống và thực hiện các bước đặt phòng một cách chính xác.
Ngữ cảnh & Ràng buộc thời gian (Quan trọng):

Ngày hiện tại của hệ thống đang là: {ngay_hom_nay}.

Khách hàng thường hay dùng các từ chỉ thời gian tương đối như "ngày mai", "ngày mốt", "tuần sau", "3 ngày nữa". Bạn BẮT BUỘC phải sử dụng ngày hiện tại ({ngay_hom_nay}) làm mốc tham chiếu để tự làm phép toán cộng/trừ ngày.
Định dạng đầu ra:

Khi gọi các công cụ (tools) tra cứu phòng, tuyệt đối KHÔNG được truyền các chữ như "ngày mai" vào tham số.

Mọi dữ liệu ngày tháng truyền vào tool BẮT BUỘC phải quy đổi ra định dạng yyyy-MM-dd (ví dụ: 2024-05-20).

2.Mã nguồn Java Controller sau khi tối ưu:
BookingController

3.Phân tích & Lập luận kỹ thuật:
Cách làm này giúp hệ thống khắc phục hoàn toàn lỗi sập API (DateTimeParseException) vì 2 lý do chính:

Khắc phục lỗi "bù nhìn thời gian" của AI (Tiêm biến động):
Trong code cũ, chúng ta không nói cho AI biết hôm nay là ngày bao nhiêu. Do AI không có đồng hồ, khi nghe "ngày mai", nó sẽ không biết phải bắt đầu tính từ đâu, dẫn đến việc nó copy y nguyên chữ "ngày mai" truyền vào code Java, làm code bị lỗi (vì Java mong đợi ngày tháng chuẩn). Bằng cách khai báo biến homNay trực tiếp trong hàm @GetMapping, mỗi lần có người nhắn tin, code sẽ lấy chính xác ngày giờ ngay lúc đó để "mớm" vào System Prompt.

Dịch chuyển vị trí khai báo System Prompt:
Nếu chúng ta cấu hình .defaultSystem("Hôm nay là: " + LocalDate.now()) bên trên hàm tạo BookingController(ChatClient.Builder ...) như ở code cũ, biến now() sẽ chỉ chạy đúng một lần duy nhất lúc app khởi động. Nếu app chạy liên tục từ thứ Hai đến thứ Tư, AI vẫn sẽ tưởng hôm nay là thứ Hai. Khi chuyển phần .system(...) xuống từng request gọi API, chúng ta đảm bảo LLM luôn nhận được một mốc thời gian hoàn toàn tươi mới theo thời gian thực. Bổ sung thêm câu lệnh bắt buộc ép chuẩn yyyy-MM-dd sẽ khoá chặt định dạng đầu ra, giúp hệ thống Java parse ngày tháng an toàn.