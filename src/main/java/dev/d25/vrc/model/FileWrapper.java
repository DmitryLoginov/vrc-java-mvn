package dev.d25.vrc.model;

import java.util.Set;

/**
 * Интерфейс-обёртка для файлов.
 */
public interface FileWrapper {
    HeaderRow getHeader();
    Set<DataRow> getData();
}
