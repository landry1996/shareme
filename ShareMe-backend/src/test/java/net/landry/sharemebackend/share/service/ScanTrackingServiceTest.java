package net.landry.sharemebackend.share.service;

import net.landry.sharemebackend.audit.domain.entity.ScanEvent;
import net.landry.sharemebackend.audit.repository.ScanEventRepository;
import net.landry.sharemebackend.common.exception.ResourceNotFoundException;
import net.landry.sharemebackend.device.domain.enums.DevicePlatform;
import net.landry.sharemebackend.device.domain.enums.DeviceType;
import net.landry.sharemebackend.share.domain.entity.ShareToken;
import net.landry.sharemebackend.share.domain.enums.ShareTokenStatus;
import net.landry.sharemebackend.share.domain.enums.ShareTokenType;
import net.landry.sharemebackend.share.dto.ScanRequest;
import net.landry.sharemebackend.share.dto.ScanValidationResult;
import net.landry.sharemebackend.share.repository.ShareTokenRepository;
import net.landry.sharemebackend.share.service.impl.ScanTrackingServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ScanTrackingService Tests")
class ScanTrackingServiceTest {

    @Mock
    private ScanEventRepository scanEventRepository;

    @Mock
    private ShareTokenRepository shareTokenRepository;

    @Mock
    private QrCodeService qrCodeService;

    private ScanTrackingServiceImpl scanTrackingService;

    private ShareToken validToken;
    private String tokenValue;
    private String clientIp;

    @BeforeEach
    void setUp() {
        scanTrackingService = new ScanTrackingServiceImpl(
                scanEventRepository,
                shareTokenRepository,
                qrCodeService
        );
        ReflectionTestUtils.setField(scanTrackingService, "blockSuspiciousScans", true);
        ReflectionTestUtils.setField(scanTrackingService, "requireSignature", false);

        tokenValue = "abc123def456";
        clientIp = "192.168.1.100";

        validToken = ShareToken.builder()
                .id(UUID.randomUUID())
                .token(tokenValue)
                .ownerUserId(UUID.randomUUID())
                .profileId(UUID.randomUUID())
                .type(ShareTokenType.STANDARD)
                .status(ShareTokenStatus.ACTIVE)
                .expiresAt(LocalDateTime.now().plusDays(7))
                .usedCount(0)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Nested
    @DisplayName("validateAndTrackScan")
    class ValidateAndTrackScan {

        @Test
        @DisplayName("should successfully validate and track a scan")
        void shouldValidateAndTrackScan() {
            when(shareTokenRepository.findByToken(tokenValue)).thenReturn(Optional.of(validToken));
            when(scanEventRepository.countByShareTokenIdAndIpAddressAndScannedAtAfter(any(), any(), any()))
                    .thenReturn(0L);
            when(scanEventRepository.countDistinctIpsByShareTokenIdAndScannedAtAfter(any(), any()))
                    .thenReturn(5L);
            when(scanEventRepository.save(any(ScanEvent.class))).thenAnswer(inv -> {
                ScanEvent event = inv.getArgument(0);
                ReflectionTestUtils.setField(event, "id", UUID.randomUUID());
                return event;
            });

            ScanRequest request = createScanRequest();
            ScanValidationResult result = scanTrackingService.validateAndTrackScan(tokenValue, request, clientIp);

            assertThat(result.valid()).isTrue();
            assertThat(result.blocked()).isFalse();
            assertThat(result.suspicious()).isFalse();
            assertThat(result.scanId()).isNotNull();

            verify(scanEventRepository).save(any(ScanEvent.class));
        }

        @Test
        @DisplayName("should capture device information in scan event")
        void shouldCaptureDeviceInfo() {
            when(shareTokenRepository.findByToken(tokenValue)).thenReturn(Optional.of(validToken));
            when(scanEventRepository.countByShareTokenIdAndIpAddressAndScannedAtAfter(any(), any(), any()))
                    .thenReturn(0L);
            when(scanEventRepository.countDistinctIpsByShareTokenIdAndScannedAtAfter(any(), any()))
                    .thenReturn(5L);
            when(scanEventRepository.save(any(ScanEvent.class))).thenAnswer(inv -> {
                ScanEvent event = inv.getArgument(0);
                ReflectionTestUtils.setField(event, "id", UUID.randomUUID());
                return event;
            });

            ScanRequest request = createScanRequest();
            scanTrackingService.validateAndTrackScan(tokenValue, request, clientIp);

            ArgumentCaptor<ScanEvent> captor = ArgumentCaptor.forClass(ScanEvent.class);
            verify(scanEventRepository).save(captor.capture());

            ScanEvent savedEvent = captor.getValue();
            assertThat(savedEvent.getScannerDeviceId()).isEqualTo("device-123");
            assertThat(savedEvent.getScannerPlatform()).isEqualTo(DevicePlatform.ANDROID);
            assertThat(savedEvent.getIpAddress()).isEqualTo(clientIp);
            assertThat(savedEvent.getDeviceFingerprint()).isEqualTo("fp-abc123");
        }

        @Test
        @DisplayName("should return invalid for non-existent token")
        void shouldReturnInvalidForNonExistentToken() {
            when(shareTokenRepository.findByToken(tokenValue)).thenReturn(Optional.empty());

            ScanRequest request = createScanRequest();

            assertThatThrownBy(() -> scanTrackingService.validateAndTrackScan(tokenValue, request, clientIp))
                    .isInstanceOf(ResourceNotFoundException.class);
        }

        @Test
        @DisplayName("should return invalid for revoked token")
        void shouldReturnInvalidForRevokedToken() {
            validToken.setStatus(ShareTokenStatus.REVOKED);
            when(shareTokenRepository.findByToken(tokenValue)).thenReturn(Optional.of(validToken));

            ScanRequest request = createScanRequest();
            ScanValidationResult result = scanTrackingService.validateAndTrackScan(tokenValue, request, clientIp);

            assertThat(result.valid()).isFalse();
            assertThat(result.blockReason()).contains("no longer active");
        }

        @Test
        @DisplayName("should return invalid for expired token")
        void shouldReturnInvalidForExpiredToken() {
            validToken.setExpiresAt(LocalDateTime.now().minusHours(1));
            when(shareTokenRepository.findByToken(tokenValue)).thenReturn(Optional.of(validToken));

            ScanRequest request = createScanRequest();
            ScanValidationResult result = scanTrackingService.validateAndTrackScan(tokenValue, request, clientIp);

            assertThat(result.valid()).isFalse();
            assertThat(result.blockReason()).contains("expired");
        }

        @Test
        @DisplayName("should block when too many scans from same IP")
        void shouldBlockTooManyScansFromIp() {
            when(shareTokenRepository.findByToken(tokenValue)).thenReturn(Optional.of(validToken));
            when(scanEventRepository.countByShareTokenIdAndIpAddressAndScannedAtAfter(any(), any(), any()))
                    .thenReturn(15L); // Above the limit

            ScanRequest request = createScanRequest();
            ScanValidationResult result = scanTrackingService.validateAndTrackScan(tokenValue, request, clientIp);

            assertThat(result.valid()).isFalse();
            assertThat(result.blocked()).isTrue();
            assertThat(result.blockReason()).contains("Too many scans");
        }

        @Test
        @DisplayName("should verify signature when provided")
        void shouldVerifySignatureWhenProvided() {
            when(shareTokenRepository.findByToken(tokenValue)).thenReturn(Optional.of(validToken));
            when(qrCodeService.verifyTokenSignature(tokenValue, "valid-sig")).thenReturn(true);
            when(scanEventRepository.countByShareTokenIdAndIpAddressAndScannedAtAfter(any(), any(), any()))
                    .thenReturn(0L);
            when(scanEventRepository.countDistinctIpsByShareTokenIdAndScannedAtAfter(any(), any()))
                    .thenReturn(5L);
            when(scanEventRepository.save(any(ScanEvent.class))).thenAnswer(inv -> {
                ScanEvent event = inv.getArgument(0);
                ReflectionTestUtils.setField(event, "id", UUID.randomUUID());
                return event;
            });

            ScanRequest request = new ScanRequest(
                    "valid-sig", "device-123", DeviceType.PHONE, DevicePlatform.ANDROID,
                    "1.0.0", "fr", null, null, null, null, "fp-abc123", "Europe/Paris", "1080x2340"
            );

            ScanValidationResult result = scanTrackingService.validateAndTrackScan(tokenValue, request, clientIp);

            assertThat(result.signatureVerified()).isTrue();
        }
    }

    @Nested
    @DisplayName("isSuspiciousScan")
    class IsSuspiciousScan {

        @Test
        @DisplayName("should detect suspicious scan from high IP rate")
        void shouldDetectSuspiciousFromHighIpRate() {
            when(scanEventRepository.countByShareTokenIdAndIpAddressAndScannedAtAfter(any(), any(), any()))
                    .thenReturn(15L);

            boolean suspicious = scanTrackingService.isSuspiciousScan(
                    validToken.getId(), "fingerprint", clientIp);

            assertThat(suspicious).isTrue();
        }

        @Test
        @DisplayName("should not flag normal usage as suspicious")
        void shouldNotFlagNormalUsage() {
            when(scanEventRepository.countByShareTokenIdAndIpAddressAndScannedAtAfter(any(), any(), any()))
                    .thenReturn(1L);
            when(scanEventRepository.countByShareTokenIdAndDeviceFingerprintAndScannedAtAfter(any(), any(), any()))
                    .thenReturn(5L);

            boolean suspicious = scanTrackingService.isSuspiciousScan(
                    validToken.getId(), "fingerprint", clientIp);

            assertThat(suspicious).isFalse();
        }
    }

    @Nested
    @DisplayName("countRecentScans")
    class CountRecentScans {

        @Test
        @DisplayName("should count recent scans from IP")
        void shouldCountRecentScansFromIp() {
            when(scanEventRepository.countByShareTokenIdAndIpAddressAndScannedAtAfter(any(), any(), any()))
                    .thenReturn(5L);

            long count = scanTrackingService.countRecentScansFromIp(validToken.getId(), clientIp, 5);

            assertThat(count).isEqualTo(5L);
        }

        @Test
        @DisplayName("should return 0 for null IP")
        void shouldReturnZeroForNullIp() {
            long count = scanTrackingService.countRecentScansFromIp(validToken.getId(), null, 5);

            assertThat(count).isZero();
        }

        @Test
        @DisplayName("should count recent scans from fingerprint")
        void shouldCountRecentScansFromFingerprint() {
            when(scanEventRepository.countByShareTokenIdAndDeviceFingerprintAndScannedAtAfter(any(), any(), any()))
                    .thenReturn(10L);

            long count = scanTrackingService.countRecentScansFromFingerprint(
                    validToken.getId(), "fingerprint", 60);

            assertThat(count).isEqualTo(10L);
        }
    }

    private ScanRequest createScanRequest() {
        return new ScanRequest(
                null,
                "device-123",
                DeviceType.PHONE,
                DevicePlatform.ANDROID,
                "1.0.0",
                "fr",
                48.8566,
                2.3522,
                "Mozilla/5.0",
                null,
                "fp-abc123",
                "Europe/Paris",
                "1080x2340"
        );
    }
}
