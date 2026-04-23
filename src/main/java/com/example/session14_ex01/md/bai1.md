# Trace code hiện tại:
1. Mở Session nhưng không mở Transaction
2. Lấy Order từ database và set status = "PAID"
3. Gọi session.update(order) - lệnh này chỉ đánh dấu object cần cập nhật, nhưng do không có transaction, Hibernate vẫn tự động flush xuống database ngay lập tức (auto-commit mode)
4. Xảy ra lỗi RuntimeException trước khi trừ tiền ví
5. Catch exception nhưng chỉ in log, không rollback
6. Session close - dữ liệu đã bị ghi xuống database từ bước 3

# Nguyên nhân đơn hàng bị cập nhật sai:
- Thiếu transaction -> Hibernate mặc định auto-commit, mỗi session.update() tự động commit ngay lập tức
- Không có rollback -> Dù lỗi xảy ra, thay đổi của Order đã được ghi xuống DB trước đó
- Order commit trước Wallet -> Hai thao tác không nằm trong cùng một atomic unit

# Vòng đời transaction bị thiếu:
- beginTransaction()
- commit()
- rollback()

