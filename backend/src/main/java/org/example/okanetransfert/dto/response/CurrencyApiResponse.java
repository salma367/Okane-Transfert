package org.example.okanetransfert.dto.response;

import lombok.*;

import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CurrencyApiResponse {

    private String date;

    private Map<String, Object> rawData;
}
