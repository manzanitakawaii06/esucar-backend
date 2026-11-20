package cl.esucar.esucar_backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class AlmacenArchivos {

    private final Path carpeta;

    public AlmacenArchivos(@Value("${app.uploads-dir:uploads}") String ruta) throws IOException {
        this.carpeta = Paths.get(ruta).toAbsolutePath().normalize();
        Files.createDirectories(this.carpeta);
    }

    public String guardarPdf(MultipartFile archivo) throws IOException {
        String original = archivo.getOriginalFilename();
        if (original == null || !original.toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException("El archivo debe ser un PDF");
        }

        byte[] cabecera;
        try (InputStream in = archivo.getInputStream()) {
            cabecera = in.readNBytes(5);
        }
        if (!new String(cabecera, StandardCharsets.US_ASCII).equals("%PDF-")) {
            throw new IllegalArgumentException("El contenido del archivo no es un PDF válido");
        }

        String nombreGuardado = UUID.randomUUID() + ".pdf";
        try (InputStream in = archivo.getInputStream()) {
            Files.copy(in, carpeta.resolve(nombreGuardado));
        }
        return nombreGuardado;
    }

    public Resource cargar(String nombreGuardado) {
        Path ruta = carpeta.resolve(nombreGuardado).normalize();
        if (!ruta.startsWith(carpeta) || !Files.exists(ruta)) {
            return null;
        }
        return new FileSystemResource(ruta);
    }
}