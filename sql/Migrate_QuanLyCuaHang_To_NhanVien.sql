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
