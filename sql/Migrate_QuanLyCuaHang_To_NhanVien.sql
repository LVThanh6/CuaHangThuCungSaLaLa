-- Run once on an existing database before deploying the updated application.
SET XACT_ABORT ON;

BEGIN TRANSACTION;

ALTER TABLE TaiKhoan
ADD maNhanVienQuanLy VARCHAR(20) NULL;

INSERT INTO NhanVien
    (maNhanVien, maTK, hoTen, chucVu, sdt, diaChi, ngaySinh, gioiTinh, luongCoBan)
SELECT
    ql.maQuanLy, ql.maTK, ql.hoTenQuanLy, N'Quản lý',
    ql.sdt, ql.diaChi, ql.ngaySinh, ql.gioiTinh, ql.luongCoBan
FROM QuanLyCuaHang ql;

UPDATE TaiKhoan
SET maNhanVienQuanLy = maQuanLy
WHERE maQuanLy IS NOT NULL;

ALTER TABLE TaiKhoan
ADD CONSTRAINT FK_TaiKhoan_NhanVienQuanLy
    FOREIGN KEY (maNhanVienQuanLy) REFERENCES NhanVien(maNhanVien);

ALTER TABLE TaiKhoan
DROP CONSTRAINT FK_TaiKhoan_QuanLy;

ALTER TABLE TaiKhoan
DROP COLUMN maQuanLy;

DROP TABLE QuanLyCuaHang;

COMMIT TRANSACTION;
GO

-- Bổ sung loại dịch vụ và phân loại người phụ trách lịch hẹn
IF COL_LENGTH('DichVu', 'loaiDV') IS NULL
BEGIN
    ALTER TABLE DichVu
    ADD loaiDV NVARCHAR(20) NOT NULL
        CONSTRAINT DF_DichVu_LoaiDV_Migrate DEFAULT N'Dịch vụ';
END;
GO

UPDATE DichVu
SET loaiDV = CASE
    WHEN loaiDV IN (N'Khám', N'Dịch vụ') THEN loaiDV
    WHEN LOWER(tenDV) LIKE N'%khám%'
      OR LOWER(tenDV) LIKE N'%siêu âm%'
      OR LOWER(tenDV) LIKE N'%xét nghiệm%'
      OR LOWER(tenDV) LIKE N'%tiêm%'
      OR LOWER(tenDV) LIKE N'%tẩy giun%'
      OR LOWER(tenDV) LIKE N'%da liễu%'
      OR LOWER(tenDV) LIKE N'%dinh dưỡng%'
    THEN N'Khám'
    ELSE N'Dịch vụ'
END;
GO

IF NOT EXISTS (
    SELECT 1 FROM sys.check_constraints
    WHERE name = 'CK_DichVu_Loai' AND parent_object_id = OBJECT_ID('DichVu')
)
BEGIN
    ALTER TABLE DichVu
    ADD CONSTRAINT CK_DichVu_Loai CHECK (loaiDV IN (N'Khám', N'Dịch vụ'));
END;
GO

IF COL_LENGTH('LichHen', 'maBacSi') IS NULL
BEGIN
    ALTER TABLE LichHen ADD maBacSi VARCHAR(20) NULL;
    ALTER TABLE LichHen
    ADD CONSTRAINT FK_LichHen_BacSi FOREIGN KEY (maBacSi) REFERENCES BacSyThuY(maBacSi);
END;
GO

ALTER TABLE LichHen ALTER COLUMN maNhanVien VARCHAR(20) NULL;
GO

UPDATE LichHen
SET loaiHen = CASE
    WHEN loaiHen LIKE N'%Khám%' THEN N'Khám'
    ELSE N'Dịch vụ'
END;
GO

UPDATE lh
SET lh.maNhanVien = NULL,
    lh.maBacSi = COALESCE((SELECT TOP 1 bs.maBacSi FROM BacSyThuY bs ORDER BY bs.maBacSi), lh.maBacSi)
FROM LichHen lh
WHERE lh.loaiHen = N'Khám';
GO

UPDATE lh
SET lh.maBacSi = NULL,
    lh.maNhanVien = COALESCE((SELECT TOP 1 nv.maNhanVien FROM NhanVien nv ORDER BY nv.maNhanVien), lh.maNhanVien)
FROM LichHen lh
WHERE lh.loaiHen = N'Dịch vụ';
GO

IF NOT EXISTS (
    SELECT 1 FROM sys.check_constraints
    WHERE name = 'CK_LichHen_Loai' AND parent_object_id = OBJECT_ID('LichHen')
)
BEGIN
    ALTER TABLE LichHen
    ADD CONSTRAINT CK_LichHen_Loai CHECK (loaiHen IN (N'Khám', N'Dịch vụ'));
END;
GO

IF NOT EXISTS (
    SELECT 1 FROM sys.check_constraints
    WHERE name = 'CK_LichHen_NguoiPhuTrach' AND parent_object_id = OBJECT_ID('LichHen')
)
BEGIN
    ALTER TABLE LichHen
    ADD CONSTRAINT CK_LichHen_NguoiPhuTrach CHECK (
        (loaiHen = N'Dịch vụ' AND maNhanVien IS NOT NULL AND maBacSi IS NULL)
        OR (loaiHen = N'Khám' AND maNhanVien IS NULL AND maBacSi IS NOT NULL)
    );
END;
GO

IF OBJECT_ID('trg_LichHen_DichVuPhuHopLoai', 'TR') IS NULL
BEGIN
    EXEC('
    CREATE TRIGGER trg_LichHen_DichVuPhuHopLoai
    ON LichHen
    AFTER INSERT, UPDATE
    AS
    BEGIN
        SET NOCOUNT ON;
        IF EXISTS (
            SELECT 1
            FROM inserted i
            LEFT JOIN DichVu dv ON dv.maDV = i.maDV
            WHERE i.maDV IS NULL
               OR dv.maDV IS NULL
               OR dv.loaiDV <> i.loaiHen
        )
        BEGIN
            THROW 51021, N''Lịch hẹn phải chọn dịch vụ có loại phù hợp: Khám hoặc Dịch vụ.'', 1;
        END;
    END;
    ');
END;
GO

-- Chuẩn hóa giờ làm việc sang kiểu TIME để tránh lỗi datetime/time khi tạo lịch
IF EXISTS (
    SELECT 1
    FROM sys.columns c
    JOIN sys.types t ON t.user_type_id = c.user_type_id
    WHERE c.object_id = OBJECT_ID('LichLamViec')
      AND c.name = 'gioBatDau'
      AND t.name <> 'time'
)
BEGIN
    ALTER TABLE LichLamViec ALTER COLUMN gioBatDau TIME NULL;
END;
GO

IF EXISTS (
    SELECT 1
    FROM sys.columns c
    JOIN sys.types t ON t.user_type_id = c.user_type_id
    WHERE c.object_id = OBJECT_ID('LichLamViec')
      AND c.name = 'gioKetThuc'
      AND t.name <> 'time'
)
BEGIN
    ALTER TABLE LichLamViec ALTER COLUMN gioKetThuc TIME NULL;
END;
GO
