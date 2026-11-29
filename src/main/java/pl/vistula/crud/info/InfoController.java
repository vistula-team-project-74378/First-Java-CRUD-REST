package pl.vistula.crud.info;

import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/info")
public class InfoController {

    private final String studentId;
    private final String applicationName;
    private final String version;

    public InfoController(
            @Value("${app.student-id}") String studentId,
            @Value("${spring.application.name}") String applicationName,
            @Value("${app.version}") String version) {
        this.studentId = studentId;
        this.applicationName = applicationName;
        this.version = version;
    }

    @GetMapping
    public ResponseEntity<Map<String, String>> getInfo() {
        return ResponseEntity.ok(Map.of(
                "studentId", studentId,
                "applicationName", applicationName,
                "version", version
        ));
    }
}
