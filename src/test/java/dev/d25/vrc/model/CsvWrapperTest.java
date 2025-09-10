package dev.d25.vrc.model;

import dev.d25.vrc.config.ConfigService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

// TODO: base class for File
class CsvWrapperTest {
    @BeforeAll
    static void initConfig() {
        ConfigService.initialize();
    }

    @Test
    void shouldLoadCsvFileWithoutLookupValue() {
        try {
            File testFile = File.createTempFile("test", ".csv");
            testFile.deleteOnExit();

            StringBuilder sb = new StringBuilder();

            String header = "Тип;RuleUid;RuleId;ObjectUid;ObjectId;ClassName;ObjName;Text;Groups;MAName;ODUName";

            UUID randomRuleUid1 = UUID.randomUUID();
            UUID randomObjectUid1 = UUID.randomUUID();
            String row1 = String.format("Предупреждение;%s;1;%s;1;cl;n;t;g;m;o", randomRuleUid1, randomObjectUid1);

            UUID randomRuleUid2 = UUID.randomUUID();
            UUID randomObjectUid2 = UUID.randomUUID();
            String row2 = String.format("Ошибка;%s;2;%s;2;cl;n;t;g;m;o", randomRuleUid2, randomObjectUid2);

            sb.append(header).append("\n");
            sb.append(row1).append("\n");
            sb.append(row2).append("\n");

            try (Writer writer = new FileWriter(testFile, StandardCharsets.UTF_8)) {
                writer.write(sb.toString());
            }

            Set<DataRow> dataRowSet = new HashSet<>();
            dataRowSet.add(new DataRow(null, 1,
                    new CompositeKey<>(randomObjectUid1, "t"), null));
            dataRowSet.add(new DataRow(null, 2,
                    new CompositeKey<>(randomObjectUid2, "t"), null));

            CsvWrapper csv = new CsvWrapper(testFile.getPath(), false);

            assertIterableEquals(dataRowSet, csv.getData(), "Коллекции не равны");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}