package ee.johan.veebipood.dto;

import lombok.Data;

// @Data -> Getter, Setter, Constructor
@Data
public class AuthToken {
    private String token;
    private Long expiration;
}
