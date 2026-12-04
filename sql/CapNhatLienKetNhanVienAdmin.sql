USE SALALA;
GO

SET XACT_ABORT ON;
BEGIN TRY
    BEGIN TRANSACTION;

    DECLARE @maTK VARCHAR(20);
    SELECT @maTK = maTK
    FROM TaiKhoan
    WHERE LOWER(tenDangNhap) = 'admin';

    IF @maTK IS NULL
        THROW 50001, N'Không tìm thấy tài khoản Admin (tenDangNhap = admin).', 1;

    IF NOT EXISTS (SELECT 1 FROM NhanVien WHERE maTK = @maTK)
    BEGIN
        DECLARE @nextId INT;
        DECLARE @maNhanVien VARCHAR(20);
        DECLARE @nextText VARCHAR(10);

        SELECT @nextId = ISNULL(MAX(TRY_CONVERT(INT, SUBSTRING(maNhanVien, 3, 18))), 0) + 1
        FROM NhanVien
        WHERE maNhanVien LIKE 'NV%';

        SET @nextText = CONVERT(VARCHAR(10), @nextId);
        SET @maNhanVien = 'NV' + CASE
            WHEN LEN(@nextText) < 3 THEN RIGHT('000' + @nextText, 3)
            ELSE @nextText
        END;

        INSERT INTO NhanVien (maNhanVien, maTK, hoTen, chucVu, sdt, diaChi, ngaySinh, gioiTinh, luongCoBan)
        VALUES (@maNhanVien, @maTK, N'Quản trị hệ thống', N'Quản lý',
                '0900000000', N'SALALA', NULL, NULL, 0);
    END;

    COMMIT TRANSACTION;
END TRY
BEGIN CATCH
    IF @@TRANCOUNT > 0
        ROLLBACK TRANSACTION;
    THROW;
END CATCH;
GO
