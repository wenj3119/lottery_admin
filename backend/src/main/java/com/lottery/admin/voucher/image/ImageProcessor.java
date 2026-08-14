package com.lottery.admin.voucher.image;

import com.lottery.admin.common.exception.BusinessException;
import com.lottery.admin.common.exception.ErrorCode;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.security.MessageDigest;

public class ImageProcessor {
    public static final int MAX_WIDTH=6000, MAX_HEIGHT=6000, MAX_PIXELS=20_000_000;
    public ProcessedImage process(byte[] input, String contentType) {
        try {
            BufferedImage image=ImageIO.read(new ByteArrayInputStream(input));
            if(image==null) throw invalid();
            if(image.getWidth()>MAX_WIDTH || image.getHeight()>MAX_HEIGHT || (long)image.getWidth()*image.getHeight()>MAX_PIXELS) throw new BusinessException(ErrorCode.VOUCHER_IMAGE_DIMENSION_EXCEEDED,"模拟凭证图片尺寸超过限制");
            String outputType="image/png".equalsIgnoreCase(contentType)?"image/png":"image/jpeg";
            BufferedImage safe = outputType.equals("image/jpeg") ? flatten(image) : image;
            ByteArrayOutputStream out=new ByteArrayOutputStream(Math.min(input.length, 1024*1024));
            if(!ImageIO.write(safe, outputType.substring(outputType.indexOf('/')+1), out)) throw invalid();
            byte[] bytes=out.toByteArray();
            return new ProcessedImage(bytes, outputType, safe.getWidth(), safe.getHeight(), sha256(bytes));
        } catch (BusinessException e){throw e;} catch(Exception e){throw invalid();}
    }
    private BufferedImage flatten(BufferedImage source){ if(!source.getColorModel().hasAlpha()) return source; BufferedImage target=new BufferedImage(source.getWidth(),source.getHeight(),BufferedImage.TYPE_INT_RGB); var g=target.createGraphics(); g.setColor(java.awt.Color.WHITE); g.fillRect(0,0,target.getWidth(),target.getHeight()); g.drawImage(source,0,0,null); g.dispose(); return target; }
    private String sha256(byte[] bytes) throws Exception { byte[] digest=MessageDigest.getInstance("SHA-256").digest(bytes); StringBuilder s=new StringBuilder(); for(byte b:digest)s.append(String.format("%02x",b)); return s.toString(); }
    private BusinessException invalid(){return new BusinessException(ErrorCode.VOUCHER_FILE_INVALID,"模拟凭证图片无法解码或重新编码");}
}
