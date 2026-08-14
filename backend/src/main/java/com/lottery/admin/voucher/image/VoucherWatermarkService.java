package com.lottery.admin.voucher.image;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
public class VoucherWatermarkService {
    private static final DateTimeFormatter FORMAT=DateTimeFormatter.ISO_INSTANT.withZone(ZoneOffset.UTC);
    public ProcessedImage watermark(ProcessedImage source, String orderNo, Instant uploadedAt){
        try { BufferedImage image=ImageIO.read(new ByteArrayInputStream(source.bytes())); Graphics2D g=image.createGraphics(); g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON); int size=Math.max(32,Math.min(image.getWidth(),image.getHeight())/6); g.setFont(new Font("SansSerif",Font.BOLD,size)); g.setColor(new Color(180,0,0,105)); String demo="DEMO"; int x=(image.getWidth()-g.getFontMetrics().stringWidth(demo))/2; int y=(image.getHeight()+g.getFontMetrics().getAscent())/2; g.drawString(demo,x,y); int footer=Math.max(16,Math.min(image.getWidth(),image.getHeight())/32); g.setFont(new Font("SansSerif",Font.BOLD,footer)); g.setColor(new Color(130,0,0,220)); String[] lines={"模拟凭证  ·  非真实交易票据","Order: "+orderNo,"Uploaded: "+FORMAT.format(uploadedAt)}; int bottom=image.getHeight()-footer; for(int i=lines.length-1;i>=0;i--){g.drawString(lines[i],12,bottom); bottom-=footer+6;} g.dispose(); ByteArrayOutputStream out=new ByteArrayOutputStream(); String format=source.contentType().equals("image/png")?"png":"jpg"; if(!ImageIO.write(image,format,out)) throw new IllegalStateException(); byte[] bytes=out.toByteArray(); return new ProcessedImage(bytes,source.contentType(),image.getWidth(),image.getHeight(),source.sha256()); }
        catch(Exception e){throw new IllegalStateException("watermark failed",e);}
    }
}
