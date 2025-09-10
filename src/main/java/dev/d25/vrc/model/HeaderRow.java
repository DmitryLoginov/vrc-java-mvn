package dev.d25.vrc.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Класс для хранения строки с заголовком.
 */
@Getter
@AllArgsConstructor
public class HeaderRow {
    private String[] originalData;
    private long originalRowIndex;
}
