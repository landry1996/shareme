package net.landry.sharemebackend.share.service.impl;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageConfig;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.landry.sharemebackend.common.exception.BadRequestException;
import net.landry.sharemebackend.common.exception.ResourceNotFoundException;
import net.landry.sharemebackend.share.domain.entity.ShareToken;
import net.landry.sharemebackend.share.domain.enums.QrCodeFormat;
import net.landry.sharemebackend.share.domain.enums.ShareTokenStatus;
import net.landry.sharemebackend.share.dto.QrCodeGenerateRequest;
import net.landry.sharemebackend.share.dto.QrCodeResponse;
import net.landry.sharemebackend.share.repository.ShareTokenRepository;
import net.landry.sharemebackend.share.service.QrCodeService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

/**
 * Implémentation du service de génération de QR codes avec ZXing.
 * Supporte PNG et SVG avec signature cryptographique HMAC-SHA256.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class QrCodeServiceImpl implements QrCodeService {

    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final int DEFAULT_SIZE = 300;
    private static final int DEFAULT_MARGIN = 2;

    private final ShareTokenRepository shareTokenRepository;

    @Value("${application.qrcode.base-url:https://shareme.app/s/}")
    private String baseUrl;

    @Value("${application.qrcode.signing-secret:${application.security.jwt.secret-key:default-secret-key-change-in-production}}")
    private String signingSecret;

    @Override
    public QrCodeResponse generateQrCode(UUID ownerUserId, UUID tokenId, QrCodeFormat format, Integer size) {
        QrCodeGenerateRequest request = new QrCodeGenerateRequest(
                format,
                size != null ? size : DEFAULT_SIZE,
                "#000000",
                "#FFFFFF",
                DEFAULT_MARGIN,
                "M",
                null
        );
        return generateQrCodeWithOptions(ownerUserId, tokenId, request);
    }

    @Override
    public QrCodeResponse generateQrCodeWithOptions(UUID ownerUserId, UUID tokenId, QrCodeGenerateRequest request) {
        ShareToken token = getValidatedToken(ownerUserId, tokenId);
        String scanUrl = buildScanUrl(token.getToken());
        String signature = signToken(token.getToken());

        try {
            String imageData;
            String contentType;

            if (request.format() == QrCodeFormat.SVG) {
                imageData = generateSvgQrCode(scanUrl, request);
                contentType = "image/svg+xml";
            } else {
                byte[] pngBytes = generatePngQrCode(scanUrl, request);
                imageData = Base64.getEncoder().encodeToString(pngBytes);
                contentType = "image/png";
            }

            log.info("QR code generated: tokenId={}, format={}, size={}",
                    tokenId, request.format(), request.size());

            return new QrCodeResponse(
                    token.getId(),
                    token.getToken(),
                    request.format(),
                    imageData,
                    contentType,
                    token.getExpiresAt(),
                    scanUrl,
                    signature,
                    LocalDateTime.now()
            );
        } catch (WriterException | IOException e) {
            log.error("Failed to generate QR code for tokenId={}", tokenId, e);
            throw new BadRequestException("Failed to generate QR code: " + e.getMessage());
        }
    }

    @Override
    public byte[] generateQrCodeBytes(UUID ownerUserId, UUID tokenId, QrCodeFormat format, Integer size) {
        ShareToken token = getValidatedToken(ownerUserId, tokenId);
        String scanUrl = buildScanUrl(token.getToken());

        QrCodeGenerateRequest request = new QrCodeGenerateRequest(
                format,
                size != null ? size : DEFAULT_SIZE,
                "#000000",
                "#FFFFFF",
                DEFAULT_MARGIN,
                "M",
                null
        );

        try {
            if (format == QrCodeFormat.SVG) {
                return generateSvgQrCode(scanUrl, request).getBytes(StandardCharsets.UTF_8);
            } else {
                return generatePngQrCode(scanUrl, request);
            }
        } catch (WriterException | IOException e) {
            log.error("Failed to generate QR code bytes for tokenId={}", tokenId, e);
            throw new BadRequestException("Failed to generate QR code: " + e.getMessage());
        }
    }

    @Override
    public boolean verifyTokenSignature(String token, String signature) {
        if (token == null || signature == null) {
            return false;
        }
        String expectedSignature = signToken(token);
        return expectedSignature.equals(signature);
    }

    @Override
    public String signToken(String token) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            SecretKeySpec secretKeySpec = new SecretKeySpec(
                    signingSecret.getBytes(StandardCharsets.UTF_8),
                    HMAC_ALGORITHM
            );
            mac.init(secretKeySpec);
            byte[] hmacBytes = mac.doFinal(token.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hmacBytes);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            log.error("Failed to sign token", e);
            throw new RuntimeException("Failed to sign token", e);
        }
    }

    private ShareToken getValidatedToken(UUID ownerUserId, UUID tokenId) {
        ShareToken token = shareTokenRepository.findById(tokenId)
                .orElseThrow(() -> new ResourceNotFoundException("Share token not found"));

        if (!token.getOwnerUserId().equals(ownerUserId)) {
            throw new ResourceNotFoundException("Share token not found for this user");
        }

        if (token.getStatus() != ShareTokenStatus.ACTIVE) {
            throw new BadRequestException("Cannot generate QR code for inactive token");
        }

        if (token.getExpiresAt() != null && token.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Cannot generate QR code for expired token");
        }

        return token;
    }

    private String buildScanUrl(String token) {
        return baseUrl + token;
    }

    private byte[] generatePngQrCode(String content, QrCodeGenerateRequest request)
            throws WriterException, IOException {

        BitMatrix bitMatrix = createBitMatrix(content, request);

        int foregroundColor = parseColor(request.foregroundColor());
        int backgroundColor = parseColor(request.backgroundColor());
        MatrixToImageConfig config = new MatrixToImageConfig(foregroundColor, backgroundColor);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(bitMatrix, "PNG", outputStream, config);

        return outputStream.toByteArray();
    }

    private String generateSvgQrCode(String content, QrCodeGenerateRequest request)
            throws WriterException {

        BitMatrix bitMatrix = createBitMatrix(content, request);
        return convertBitMatrixToSvg(bitMatrix, request);
    }

    private BitMatrix createBitMatrix(String content, QrCodeGenerateRequest request)
            throws WriterException {

        Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        hints.put(EncodeHintType.MARGIN, request.margin());
        hints.put(EncodeHintType.ERROR_CORRECTION, parseErrorCorrection(request.errorCorrection()));

        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        return qrCodeWriter.encode(content, BarcodeFormat.QR_CODE, request.size(), request.size(), hints);
    }

    private String convertBitMatrixToSvg(BitMatrix matrix, QrCodeGenerateRequest request) {
        int width = matrix.getWidth();
        int height = matrix.getHeight();

        StringBuilder svg = new StringBuilder();
        svg.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        svg.append(String.format(
                "<svg xmlns=\"http://www.w3.org/2000/svg\" version=\"1.1\" viewBox=\"0 0 %d %d\" width=\"%d\" height=\"%d\">\n",
                width, height, request.size(), request.size()
        ));

        // Background
        svg.append(String.format(
                "<rect width=\"100%%\" height=\"100%%\" fill=\"%s\"/>\n",
                request.backgroundColor()
        ));

        // QR Code modules
        svg.append(String.format("<path fill=\"%s\" d=\"", request.foregroundColor()));

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (matrix.get(x, y)) {
                    svg.append(String.format("M%d,%dh1v1h-1z", x, y));
                }
            }
        }

        svg.append("\"/>\n");
        svg.append("</svg>");

        return svg.toString();
    }

    private int parseColor(String hexColor) {
        // Remove # prefix if present
        String color = hexColor.startsWith("#") ? hexColor.substring(1) : hexColor;
        // Parse as RGB and add full opacity
        return 0xFF000000 | Integer.parseInt(color, 16);
    }

    private ErrorCorrectionLevel parseErrorCorrection(String level) {
        return switch (level.toUpperCase()) {
            case "L" -> ErrorCorrectionLevel.L;  // 7% recovery
            case "Q" -> ErrorCorrectionLevel.Q;  // 25% recovery
            case "H" -> ErrorCorrectionLevel.H;  // 30% recovery
            default -> ErrorCorrectionLevel.M;   // 15% recovery (default)
        };
    }
}
