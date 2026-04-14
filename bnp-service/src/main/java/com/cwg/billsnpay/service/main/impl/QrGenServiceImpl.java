package com.cwg.billsnpay.service.main.impl;

import com.cwg.billsnpay.domain.xtras.ID;
import com.cwg.billsnpay.dto.service.QrCode;
import com.cwg.billsnpay.service.main.QrGenService;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;

import static com.google.zxing.BarcodeFormat.QR_CODE;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 4/25/17 5:35 PM
 */
@Service
public class QrGenServiceImpl implements QrGenService {

    private static Logger LOGGER = LoggerFactory.getLogger(QrGenServiceImpl.class);

    @Value("${external.resources}")
    private String workingDirectory;

    @Override
    public QrCode generateCodeForUrl(String url) {
        LOGGER.debug("about to generate Qrcode for url  {} ",url);


        String fileName =  "generated"+ ID.generateRandomCharacters(3)+".png";
        String filePath = this.workingDirectory + fileName;

        int size = 400;
        String fileType = "png";

        File generatedQrPng = new File(filePath);
        LOGGER.debug("after generating the file path for the code");
        try {

            LOGGER.debug("in the try catch");

            Map<EncodeHintType, Object> hintMap = new EnumMap<EncodeHintType, Object>(EncodeHintType.class);
            hintMap.put(EncodeHintType.CHARACTER_SET, "UTF-8");

            // Now with zxing version 3.2.1 you could change border size (white border size to just 1)
            hintMap.put(EncodeHintType.MARGIN, 1); /* default = 4 */
            hintMap.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.L);

            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            BitMatrix byteMatrix = qrCodeWriter.encode(url, QR_CODE, size,
                    size, hintMap);
            int CrunchifyWidth = byteMatrix.getWidth();
            BufferedImage image = new BufferedImage(CrunchifyWidth, CrunchifyWidth,
                    BufferedImage.TYPE_INT_RGB);
            image.createGraphics();

            Graphics2D graphics = (Graphics2D) image.getGraphics();
            graphics.setColor(Color.WHITE);
            graphics.fillRect(0, 0, CrunchifyWidth, CrunchifyWidth);
            graphics.setColor(Color.BLACK);

            for (int i = 0; i < CrunchifyWidth; i++) {
                for (int j = 0; j < CrunchifyWidth; j++) {
                    if (byteMatrix.get(i, j)) {
                        graphics.fillRect(i, j, 1, 1);
                    }
                }
            }
            ImageIO.write(image, fileType, generatedQrPng);

            LOGGER.debug("finished generating code");
            return QrCode.builder()
                    .generatedQrCode(generatedQrPng)
                    .fileName(fileName)
                    .build();


        } catch (WriterException e) {
            e.printStackTrace();
            LOGGER.error(e.getMessage());
        } catch (IOException e) {
            e.printStackTrace();
            LOGGER.error(e.getMessage());
        }
        LOGGER.debug("You have successfully created QR Code.");

        return null;
    }
}
