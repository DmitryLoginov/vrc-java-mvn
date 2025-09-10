package dev.d25.vrc.model;

import java.util.Set;

public interface FileWrapper {
    HeaderRow getHeader();
    Set<DataRow> getData();
}
