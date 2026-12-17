package com.bellafrodita.TiendaBellaAfrodita.media;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class FileUploadIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private ObjectMapper objectMapper;

    private final List<String> archivosLimpieza = new ArrayList<>();

    @AfterEach
    public void cleanup() {
        Path location = fileStorageService.getFileStorageLocation();
        for (String filename : archivosLimpieza) {
            try {
                Files.deleteIfExists(location.resolve(filename));
            } catch (IOException ignored) {}
        }
        archivosLimpieza.clear();
    }

    @Test
    @DisplayName("Seguridad: POST /api/upload sin autenticación ROLE_ADMIN es rechazado con 401")
    public void testUploadRequiereAdmin() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "prenda.jpg", "image/jpeg", "dummy image content".getBytes()
        );

        mockMvc.perform(multipart("/api/upload").file(file))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Validación: Subida de archivo vacío es rechazada con 400 Bad Request")
    @WithMockUser(username = "admin@bellafrodita.com", roles = {"ADMIN"})
    public void testUploadArchivoVacioRechazado() throws Exception {
        MockMultipartFile emptyFile = new MockMultipartFile(
                "file", "vacio.jpg", "image/jpeg", new byte[0]
        );

        mockMvc.perform(multipart("/api/upload").file(emptyFile))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", containsString("vacío")));
    }

    @Test
    @DisplayName("Validación: Extensiones peligrosas (.exe, .php, .html) son bloqueadas con 400 Bad Request")
    @WithMockUser(username = "admin@bellafrodita.com", roles = {"ADMIN"})
    public void testUploadExtensionProhibidaRechazada() throws Exception {
        String[] archivosPeligrosos = {"exploit.exe", "backdoor.php", "phishing.html", "script.sh"};

        for (String nombre : archivosPeligrosos) {
            MockMultipartFile file = new MockMultipartFile(
                    "file", nombre, "application/octet-stream", "malicious payload".getBytes()
            );

            mockMvc.perform(multipart("/api/upload").file(file))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", containsString("no admitida")));
        }
    }

    @Test
    @DisplayName("Admin: Subida exitosa de imagen válida (.jpg / .png) almacena con UUID en target/test-uploads")
    @WithMockUser(username = "admin@bellafrodita.com", roles = {"ADMIN"})
    public void testUploadImagenValidaExitosa() throws Exception {
        MockMultipartFile validImage = new MockMultipartFile(
                "file", "conjunto_rojo.jpg", "image/jpeg", "contenido simulado de foto de prenda".getBytes()
        );

        String res = mockMvc.perform(multipart("/api/upload").file(validImage))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.filename").exists())
                .andExpect(jsonPath("$.url", containsString("/uploads/")))
                .andExpect(jsonPath("$.relativePath", containsString("/uploads/")))
                .andReturn().getResponse().getContentAsString();

        String filenameGenerado = objectMapper.readTree(res).get("filename").asText();
        archivosLimpieza.add(filenameGenerado);

        Path archivoFisico = fileStorageService.getFileStorageLocation().resolve(filenameGenerado);
        Assertions.assertTrue(Files.exists(archivoFisico), "El archivo de imagen debe existir en target/test-uploads");
        Assertions.assertTrue(filenameGenerado.endsWith(".jpg"), "El archivo debe conservar la extensión permitida");
    }

    @Test
    @DisplayName("Admin: Subida múltiple de imágenes válidas en POST /api/upload/multiple")
    @WithMockUser(username = "admin@bellafrodita.com", roles = {"ADMIN"})
    public void testUploadMultipleImagenes() throws Exception {
        MockMultipartFile f1 = new MockMultipartFile("files", "foto1.png", "image/png", "img1".getBytes());
        MockMultipartFile f2 = new MockMultipartFile("files", "foto2.webp", "image/webp", "img2".getBytes());

        String res = mockMvc.perform(multipart("/api/upload/multiple").file(f1).file(f2))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andReturn().getResponse().getContentAsString();

        for (int i = 0; i < 2; i++) {
            String fname = objectMapper.readTree(res).get(i).get("filename").asText();
            archivosLimpieza.add(fname);
            Assertions.assertTrue(Files.exists(fileStorageService.getFileStorageLocation().resolve(fname)));
        }
    }

    @Test
    @DisplayName("Seguridad: Archivo con extensión .jpg pero MIME falsificado (text/html) es rechazado con 400")
    @WithMockUser(username = "admin@bellafrodita.com", roles = {"ADMIN"})
    public void testUploadMimeSpoofingRechazado() throws Exception {
        MockMultipartFile spoofed = new MockMultipartFile(
                "file", "falsa_imagen.jpg", "text/html", "<script>alert(1)</script>".getBytes()
        );

        mockMvc.perform(multipart("/api/upload").file(spoofed))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", containsString("MIME")));
    }
}
