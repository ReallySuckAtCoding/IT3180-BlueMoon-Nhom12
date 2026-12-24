-- =====================================================================
-- BlueMoon Nhóm 12 – Sprint 5 – Phần 03 (chống trùng kỳ thu): LG-22
-- Chạy sau schema_sprint5_02_dot_tam_vang.sql.
-- Thêm can_ho_id vào bang_ke_thu (chụp căn của hộ lúc lập) và UNIQUE (can_ho_id, ky): một căn chỉ có một thông báo
-- phí mỗi kỳ, CSDL chặn kể cả khi dữ liệu cư trú cũ bị chồng lấn (LG-10).
-- Nếu bước kiểm tra bên dưới trả về dòng nào thì CSDL đã có căn bị phát hành 2 thông báo cùng kỳ: xử lý tay
-- (giữ bảng kê đúng, chuyển bảng kê sai về hộ đúng hoặc xóa dự thảo) rồi mới chạy phần ALTER … UNIQUE.
-- =====================================================================
USE bluemoon_db;

ALTER TABLE bang_ke_thu ADD COLUMN can_ho_id BIGINT NULL AFTER ho_dan_id;
UPDATE bang_ke_thu b JOIN ho_dan h ON h.id = b.ho_dan_id SET b.can_ho_id = h.can_ho_id;

-- Kiểm tra trước: căn có hơn 1 bảng kê trong cùng kỳ (kết quả rỗng là đạt)
SELECT b.can_ho_id, c.ma_can_ho, b.ky, COUNT(*) AS so_bang_ke, GROUP_CONCAT(h.ma_ho) AS cac_ho
FROM bang_ke_thu b JOIN ho_dan h ON h.id = b.ho_dan_id JOIN can_ho c ON c.id = b.can_ho_id
GROUP BY b.can_ho_id, c.ma_can_ho, b.ky HAVING COUNT(*) > 1;

ALTER TABLE bang_ke_thu MODIFY can_ho_id BIGINT NOT NULL;
ALTER TABLE bang_ke_thu ADD CONSTRAINT fk_bkt_can_ho FOREIGN KEY (can_ho_id) REFERENCES can_ho(id) ON DELETE RESTRICT ON UPDATE CASCADE;
ALTER TABLE bang_ke_thu ADD CONSTRAINT uq_bang_ke_thu_can_ky UNIQUE (can_ho_id, ky);
