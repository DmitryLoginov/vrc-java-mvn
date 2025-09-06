package dev.d25.vrc.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class Config {
    @JsonProperty("objectUidHeaders")
    private String[] objectUidHeaders;

    @JsonProperty("warningHeaders")
    private String[] warningHeaders;

    @JsonProperty("justificationHeaders")
    private String[] justificationHeaders;
}
