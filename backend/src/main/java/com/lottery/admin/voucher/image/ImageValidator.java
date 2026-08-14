package com.lottery.admin.voucher.image;

import com.lottery.admin.common.exception.BusinessException;
import com.lottery.admin.common.exception.ErrorCode;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.Locale;

public class ImageValidator {
    public static final long MAX_FILE_SIZE = 10L * 1024 * 1024;
    private ImageValidator() { }
    public static byte[] readAndValidate(MultipartFile file) {
        if (file == null || file.isEmpty()) throw invalid();
        if (file.getSize() > MAX_FILE_SIZE) throw new BusinessException(ErrorCode.VOUCHER_FILE_TOO_LARGE, "模拟凭证不能超过 10MB");
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase(Locale.ROOT);
        if (!(name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png"))) throw invalid();
        String type = file.getContentType();
        if (!("image/jpeg".equalsIgnoreCase(type) || "image/png".equalsIgnoreCase(type))) throw invalid();
        try {
            byte[] bytes = file.getBytes();
            boolean jpeg = bytes.length >= 3 && (bytes[0]&255)==0xff && (bytes[1]&255)==0xd8 && (bytes[2]&255)==0xff;
            boolean png = bytes.length >= 8 && (bytes[0]&255)==0x89 && bytes[1]==0x50 && bytes[2]==0x4e && bytes[3]==0x47 && bytes[4]==0x0d && bytes[5]==0x0a && bytes[6]==0x1a && bytes[7]==0x0a;
            if (!(jpeg || png) || (jpeg && !type.equalsIgnoreCase("image/jpeg")) || (png && !type.equalsIgnoreCase("image/png"))) throw invalid();
            return bytes;
        } catch (IOException e) { throw invalid(); }
    }
    private static BusinessException invalid(){return new BusinessException(ErrorCode.VOUCHER_FILE_INVALID, "模拟凭证文件无效，仅支持真实 JPEG 或 PNG 图片");}
}
