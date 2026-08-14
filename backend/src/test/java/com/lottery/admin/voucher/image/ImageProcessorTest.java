package com.lottery.admin.voucher.image;

import org.junit.jupiter.api.Test;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import javax.imageio.ImageIO;
import static org.assertj.core.api.Assertions.*;

class ImageProcessorTest {
    @Test void decodesReencodesAndWatermarksPng() throws Exception {
        BufferedImage source=new BufferedImage(160,100,BufferedImage.TYPE_INT_RGB); Graphics2D g=source.createGraphics(); g.setColor(Color.WHITE); g.fillRect(0,0,160,100); g.setColor(Color.BLUE); g.fillRect(20,20,50,40); g.dispose(); ByteArrayOutputStream out=new ByteArrayOutputStream(); ImageIO.write(source,"png",out);
        ProcessedImage safe=new ImageProcessor().process(out.toByteArray(),"image/png"); ProcessedImage demo=new VoucherWatermarkService().watermark(safe,"DM123",java.time.Instant.parse("2026-08-10T00:00:00Z"));
        assertThat(ImageIO.read(new java.io.ByteArrayInputStream(demo.bytes()))).isNotNull(); assertThat(demo.width()).isEqualTo(160); assertThat(demo.height()).isEqualTo(100); assertThat(demo.bytes()).isNotEqualTo(safe.bytes());
    }

    @Test void rejectsInvalidImageBytes() { assertThatThrownBy(() -> new ImageProcessor().process(new byte[]{1,2,3},"image/png")).isInstanceOf(RuntimeException.class); }
}
