import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MainTest {

    @TempDir
    Path tempDir;


    @Test
    void parseCSV_validCsv_returnsCorrectEmployeeList() throws IOException {
        // given:
        String csvContent = "1,John,Smith,USA,25\n2,Ivan,Petrov,RU,23";
        Path csvFile = tempDir.resolve("test.csv");
        Files.write(csvFile, csvContent.getBytes());

        String[] columnMapping = {"id", "firstName", "lastName", "country", "age"};


        List<Employee> employees = Main.parseCSV(columnMapping, csvFile.toString());


        assertNotNull(employees);
        assertEquals(2, employees.size());

        Employee emp1 = employees.get(0);
        assertEquals(1L, emp1.id);
        assertEquals("John", emp1.firstName);
        assertEquals("Smith", emp1.lastName);
        assertEquals("USA", emp1.country);
        assertEquals(25, emp1.age);

        Employee emp2 = employees.get(1);
        assertEquals(2L, emp2.id);
        assertEquals("Ivan", emp2.firstName);
        assertEquals("Petrov", emp2.lastName);
        assertEquals("RU", emp2.country);
        assertEquals(23, emp2.age);
    }


    @Test
    void listToJson_validList_returnsPrettyJsonString() {
        // given:
        List<Employee> employees = List.of(
                new Employee(1L, "Alice", "Brown", "UK", 30),
                new Employee(2L, "Bob", "White", "CA", 28)
        );


        String json = Main.listToJson(employees);


        assertNotNull(json);
        assertTrue(json.contains("\"id\": 1"));
        assertTrue(json.contains("\"firstName\": \"Alice\""));
        assertTrue(json.contains("\"country\": \"CA\""));
        assertTrue(json.startsWith("[\n  {"));
        assertTrue(json.endsWith("}\n]"));
    }


    @Test
    void writeString_writesContentToFile_correctlyReadBack() throws IOException {

        String content = "{\n  \"test\": true\n}";
        Path jsonFile = tempDir.resolve("output.json");


        Main.writeString(content, jsonFile.toString());


        assertTrue(Files.exists(jsonFile));
        String readContent = Files.readString(jsonFile);
        assertEquals(content, readContent);
    }


    @Test
    void fullCsvToJsonWorkflow_createsCorrectJsonFile() throws IOException {

        String csvContent = "10,Eva,Green,DE,29";
        Path csvFile = tempDir.resolve("input.csv");
        Path jsonFile = tempDir.resolve("result.json");
        Files.write(csvFile, csvContent.getBytes());

        String[] columnMapping = {"id", "firstName", "lastName", "country", "age"};


        List<Employee> list = Main.parseCSV(columnMapping, csvFile.toString());
        String json = Main.listToJson(list);
        Main.writeString(json, jsonFile.toString());


        assertTrue(Files.exists(jsonFile));
        String resultJson = Files.readString(jsonFile);

        Gson gson = new Gson();
        Type listType = new TypeToken<List<Employee>>() {
        }.getType();
        List<Employee> parsedFromJson = gson.fromJson(resultJson, listType);

        assertEquals(1, parsedFromJson.size());
        Employee emp = parsedFromJson.get(0);
        assertEquals(10L, emp.id);
        assertEquals("Eva", emp.firstName);
        assertEquals("Green", emp.lastName);
        assertEquals("DE", emp.country);
        assertEquals(29, emp.age);
    }
}