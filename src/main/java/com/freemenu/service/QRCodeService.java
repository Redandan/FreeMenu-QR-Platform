package com.freemenu.service;

import com.freemenu.config.AppConfig;
import com.freemenu.dto.QRCodeDTO;
import com.freemenu.entity.QRCode;
import com.freemenu.entity.Restaurant;
import com.freemenu.repository.QRCodeRepository;
import com.freemenu.repository.RestaurantRepository;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class QRCodeService {
    private final QRCodeRepository qrCodeRepository;
    private final RestaurantRepository restaurantRepository;
    private final AppConfig appConfig;

    @Transactional
    public QRCodeDTO generateQRCode(Long restaurantId) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RuntimeException("店家不存在"));

        // 檢查是否已有 QR Code
        QRCode existingQR = qrCodeRepository.findByRestaurantId(restaurantId).orElse(null);
        if (existingQR != null) {
            return toDTO(existingQR);
        }

        // 生成唯一 code
        String code = UUID.randomUUID().toString().replace("-", "");
        String url = appConfig.getBaseUrl() + appConfig.getQrPathPrefix() + "/" + restaurant.getSlug();

        QRCode qrCode = new QRCode();
        qrCode.setRestaurant(restaurant);
        qrCode.setCode(code);
        qrCode.setUrl(url);

        // 生成 QR 碼圖片
        String imageUrl = generateQRCodeImage(url);
        qrCode.setImageUrl(imageUrl);

        qrCode = qrCodeRepository.save(qrCode);
        return toDTO(qrCode);
    }

    public QRCodeDTO getQRCodeByRestaurantId(Long restaurantId) {
        QRCode qrCode = qrCodeRepository.findByRestaurantId(restaurantId)
                .orElseThrow(() -> new RuntimeException("QR Code 不存在"));
        return toDTO(qrCode);
    }

    private String generateQRCodeImage(String content) {
        try {
            int width = 300;
            int height = 300;

            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(EncodeHintType.MARGIN, 1);

            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            BitMatrix bitMatrix = qrCodeWriter.encode(content, BarcodeFormat.QR_CODE, width, height, hints);

            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            Graphics2D graphics = image.createGraphics();
            graphics.setColor(Color.WHITE);
            graphics.fillRect(0, 0, width, height);
            graphics.setColor(Color.BLACK);

            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    if (bitMatrix.get(x, y)) {
                        graphics.fillRect(x, y, 1, 1);
                    }
                }
            }

            graphics.dispose();

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(image, "PNG", baos);
            byte[] imageBytes = baos.toByteArray();

            return "data:image/png;base64," + Base64.getEncoder().encodeToString(imageBytes);
        } catch (WriterException | IOException e) {
            throw new RuntimeException("生成 QR Code 失敗", e);
        }
    }

    private QRCodeDTO toDTO(QRCode qrCode) {
        QRCodeDTO dto = new QRCodeDTO();
        dto.setCode(qrCode.getCode());
        dto.setUrl(qrCode.getUrl());
        dto.setImageUrl(qrCode.getImageUrl());
        return dto;
    }
}
