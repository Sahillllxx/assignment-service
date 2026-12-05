package com.indigo.model.crew;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request body for the AIMS allCrewDataByCrewId API. The API names the crew
 * identifier field "iga".
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrewDataByCrewIdRequest {

    private String periodStart;
    private String periodEnd;
    private String iga;
}
