package dev.d25.vrc.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class HeaderRow {
    private String[] originalData;
    private long originalRowIndex;
}
