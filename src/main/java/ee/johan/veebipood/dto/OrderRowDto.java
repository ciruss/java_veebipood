package ee.johan.veebipood.dto;

public record OrderRowDto(
        int quantity,
        Long productId
) {
}
