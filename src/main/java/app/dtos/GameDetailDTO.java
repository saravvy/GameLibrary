package app.dtos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GameDetailDTO(
        int id,
        String name,
        String released,
        @JsonProperty("description_raw")
        String descriptionRaw,
        @JsonProperty("background_image")
        String backgroundImage,
        List<DeveloperDTO> developers

) {}