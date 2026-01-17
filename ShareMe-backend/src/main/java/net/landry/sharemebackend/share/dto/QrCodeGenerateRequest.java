package net.landry.sharemebackend.share.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import net.landry.sharemebackend.share.domain.enums.QrCodeFormat;

/**
 * Options de personnalisation pour la génération de QR codes.
 *
 * @param format          Format de sortie (PNG ou SVG), défaut: PNG
 * @param size            Taille en pixels (100-2000), défaut: 300
 * @param foregroundColor Couleur de premier plan en hex (#RRGGBB), défaut: #000000
 * @param backgroundColor Couleur d'arrière-plan en hex (#RRGGBB), défaut: #FFFFFF
 * @param margin          Marge en modules QR (0-10), défaut: 2
 * @param errorCorrection Niveau de correction d'erreur (L, M, Q, H), défaut: M
 * @param includeLogoUrl  URL du logo à intégrer au centre (optionnel, PRO uniquement)
 */
public record QrCodeGenerateRequest(
        QrCodeFormat format,

        @Min(value = 100, message = "La taille minimale est de 100 pixels")
        @Max(value = 2000, message = "La taille maximale est de 2000 pixels")
        Integer size,

        @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Couleur invalide, format attendu: #RRGGBB")
        String foregroundColor,

        @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Couleur invalide, format attendu: #RRGGBB")
        String backgroundColor,

        @Min(value = 0, message = "La marge minimale est 0")
        @Max(value = 10, message = "La marge maximale est 10")
        Integer margin,

        @Pattern(regexp = "^[LMQH]$", message = "Niveau de correction invalide, valeurs acceptées: L, M, Q, H")
        String errorCorrection,

        String includeLogoUrl
) {
    // Valeurs par défaut
    public QrCodeGenerateRequest {
        if (format == null) format = QrCodeFormat.PNG;
        if (size == null) size = 300;
        if (foregroundColor == null) foregroundColor = "#000000";
        if (backgroundColor == null) backgroundColor = "#FFFFFF";
        if (margin == null) margin = 2;
        if (errorCorrection == null) errorCorrection = "M";
    }
}
