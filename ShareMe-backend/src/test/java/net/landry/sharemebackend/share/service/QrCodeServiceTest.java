package net.landry.sharemebackend.share.service;

import net.landry.sharemebackend.common.exception.BadRequestException;
import net.landry.sharemebackend.common.exception.ResourceNotFoundException;
import net.landry.sharemebackend.share.domain.entity.ShareToken;
import net.landry.sharemebackend.share.domain.enums.QrCodeFormat;
import net.landry.sharemebackend.share.domain.enums.ShareTokenStatus;
import net.landry.sharemebackend.share.domain.enums.ShareTokenType;
import net.landry.sharemebackend.share.dto.QrCodeGenerateRequest;
import net.landry.sharemebackend.share.dto.QrCodeResponse;
import net.landry.sharemebackend.share.repository.ShareTokenRepository;
import net.landry.sharemebackend.share.service.impl.QrCodeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("QrCodeService Tests")
class QrCodeServiceTest {

    @Mock
    private ShareTokenRepository shareTokenRepository;

    private QrCodeServiceImpl qrCodeService;

    private UUID ownerId;
    private UUID tokenId;
    private ShareToken validToken;

    @BeforeEach
    void setUp() {
        qrCodeService = new QrCodeServiceImpl(shareTokenRepository);
        ReflectionTestUtils.setField(qrCodeService, "baseUrl", "https://shareme.app/s/");
        ReflectionTestUtils.setField(qrCodeService, "signingSecret", "test-secret-key-for-hmac-signing");

        ownerId = UUID.randomUUID();
        tokenId = UUID.randomUUID();

        validToken = ShareToken.builder()
                .id(tokenId)
                .token("abc123def456")
                .ownerUserId(ownerId)
                .profileId(UUID.randomUUID())
                .type(ShareTokenType.STANDARD)
                .status(ShareTokenStatus.ACTIVE)
                .expiresAt(LocalDateTime.now().plusDays(7))
                .usedCount(0)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Nested
    @DisplayName("generateQrCode")
    class GenerateQrCode {

        @Test
        @DisplayName("should generate PNG QR code successfully")
        void shouldGeneratePngQrCode() {
            when(shareTokenRepository.findById(tokenId)).thenReturn(Optional.of(validToken));

            QrCodeResponse response = qrCodeService.generateQrCode(ownerId, tokenId, QrCodeFormat.PNG, 300);

            assertThat(response).isNotNull();
            assertThat(response.tokenId()).isEqualTo(tokenId);
            assertThat(response.format()).isEqualTo(QrCodeFormat.PNG);
            assertThat(response.contentType()).isEqualTo("image/png");
            assertThat(response.imageData()).isNotBlank();
            assertThat(response.scanUrl()).startsWith("https://shareme.app/s/");
            assertThat(response.signature()).isNotBlank();
        }

        @Test
        @DisplayName("should generate SVG QR code successfully")
        void shouldGenerateSvgQrCode() {
            when(shareTokenRepository.findById(tokenId)).thenReturn(Optional.of(validToken));

            QrCodeResponse response = qrCodeService.generateQrCode(ownerId, tokenId, QrCodeFormat.SVG, 300);

            assertThat(response).isNotNull();
            assertThat(response.format()).isEqualTo(QrCodeFormat.SVG);
            assertThat(response.contentType()).isEqualTo("image/svg+xml");
            assertThat(response.imageData()).contains("<svg");
            assertThat(response.imageData()).contains("</svg>");
        }

        @Test
        @DisplayName("should throw when token not found")
        void shouldThrowWhenTokenNotFound() {
            when(shareTokenRepository.findById(tokenId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> qrCodeService.generateQrCode(ownerId, tokenId, QrCodeFormat.PNG, 300))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Share token not found");
        }

        @Test
        @DisplayName("should throw when user is not owner")
        void shouldThrowWhenNotOwner() {
            UUID wrongOwner = UUID.randomUUID();
            when(shareTokenRepository.findById(tokenId)).thenReturn(Optional.of(validToken));

            assertThatThrownBy(() -> qrCodeService.generateQrCode(wrongOwner, tokenId, QrCodeFormat.PNG, 300))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("not found for this user");
        }

        @Test
        @DisplayName("should throw when token is not active")
        void shouldThrowWhenTokenNotActive() {
            validToken.setStatus(ShareTokenStatus.REVOKED);
            when(shareTokenRepository.findById(tokenId)).thenReturn(Optional.of(validToken));

            assertThatThrownBy(() -> qrCodeService.generateQrCode(ownerId, tokenId, QrCodeFormat.PNG, 300))
                    .isInstanceOf(BadRequestException.class)
                    .hasMessageContaining("inactive token");
        }

        @Test
        @DisplayName("should throw when token is expired")
        void shouldThrowWhenTokenExpired() {
            validToken.setExpiresAt(LocalDateTime.now().minusDays(1));
            when(shareTokenRepository.findById(tokenId)).thenReturn(Optional.of(validToken));

            assertThatThrownBy(() -> qrCodeService.generateQrCode(ownerId, tokenId, QrCodeFormat.PNG, 300))
                    .isInstanceOf(BadRequestException.class)
                    .hasMessageContaining("expired token");
        }
    }

    @Nested
    @DisplayName("generateQrCodeWithOptions")
    class GenerateQrCodeWithOptions {

        @Test
        @DisplayName("should generate QR code with custom colors")
        void shouldGenerateWithCustomColors() {
            when(shareTokenRepository.findById(tokenId)).thenReturn(Optional.of(validToken));

            QrCodeGenerateRequest request = new QrCodeGenerateRequest(
                    QrCodeFormat.SVG,
                    400,
                    "#FF5733",
                    "#E0E0E0",
                    3,
                    "H",
                    null
            );

            QrCodeResponse response = qrCodeService.generateQrCodeWithOptions(ownerId, tokenId, request);

            assertThat(response).isNotNull();
            assertThat(response.imageData()).contains("#FF5733");
            assertThat(response.imageData()).contains("#E0E0E0");
        }

        @Test
        @DisplayName("should use default values when not specified")
        void shouldUseDefaultValues() {
            when(shareTokenRepository.findById(tokenId)).thenReturn(Optional.of(validToken));

            QrCodeGenerateRequest request = new QrCodeGenerateRequest(
                    null, null, null, null, null, null, null
            );

            QrCodeResponse response = qrCodeService.generateQrCodeWithOptions(ownerId, tokenId, request);

            assertThat(response.format()).isEqualTo(QrCodeFormat.PNG);
        }
    }

    @Nested
    @DisplayName("signToken and verifyTokenSignature")
    class TokenSignature {

        @Test
        @DisplayName("should sign token consistently")
        void shouldSignTokenConsistently() {
            String token = "test-token-value";

            String signature1 = qrCodeService.signToken(token);
            String signature2 = qrCodeService.signToken(token);

            assertThat(signature1).isEqualTo(signature2);
            assertThat(signature1).isNotBlank();
        }

        @Test
        @DisplayName("should verify valid signature")
        void shouldVerifyValidSignature() {
            String token = "test-token-value";
            String signature = qrCodeService.signToken(token);

            boolean isValid = qrCodeService.verifyTokenSignature(token, signature);

            assertThat(isValid).isTrue();
        }

        @Test
        @DisplayName("should reject invalid signature")
        void shouldRejectInvalidSignature() {
            String token = "test-token-value";
            String wrongSignature = "wrong-signature";

            boolean isValid = qrCodeService.verifyTokenSignature(token, wrongSignature);

            assertThat(isValid).isFalse();
        }

        @Test
        @DisplayName("should reject null parameters")
        void shouldRejectNullParameters() {
            assertThat(qrCodeService.verifyTokenSignature(null, "signature")).isFalse();
            assertThat(qrCodeService.verifyTokenSignature("token", null)).isFalse();
        }

        @Test
        @DisplayName("should produce different signatures for different tokens")
        void shouldProduceDifferentSignatures() {
            String signature1 = qrCodeService.signToken("token1");
            String signature2 = qrCodeService.signToken("token2");

            assertThat(signature1).isNotEqualTo(signature2);
        }
    }

    @Nested
    @DisplayName("generateQrCodeBytes")
    class GenerateQrCodeBytes {

        @Test
        @DisplayName("should generate PNG bytes")
        void shouldGeneratePngBytes() {
            when(shareTokenRepository.findById(tokenId)).thenReturn(Optional.of(validToken));

            byte[] bytes = qrCodeService.generateQrCodeBytes(ownerId, tokenId, QrCodeFormat.PNG, 300);

            assertThat(bytes).isNotEmpty();
            // PNG magic bytes
            assertThat(bytes[0]).isEqualTo((byte) 0x89);
            assertThat(bytes[1]).isEqualTo((byte) 0x50); // 'P'
            assertThat(bytes[2]).isEqualTo((byte) 0x4E); // 'N'
            assertThat(bytes[3]).isEqualTo((byte) 0x47); // 'G'
        }

        @Test
        @DisplayName("should generate SVG bytes")
        void shouldGenerateSvgBytes() {
            when(shareTokenRepository.findById(tokenId)).thenReturn(Optional.of(validToken));

            byte[] bytes = qrCodeService.generateQrCodeBytes(ownerId, tokenId, QrCodeFormat.SVG, 300);

            String svgContent = new String(bytes);
            assertThat(svgContent).contains("<?xml");
            assertThat(svgContent).contains("<svg");
        }
    }
}
