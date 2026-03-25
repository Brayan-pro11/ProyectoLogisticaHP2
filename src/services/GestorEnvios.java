package services;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import models.*;

public class GestorEnvios {
    private List<Envio> listaEnvios;
    private static final String CARPETA_DATOS = "datos";
    private static final String ARCHIVO_DATOS = "envios.txt";
    private static final String RUTA_DATOS = CARPETA_DATOS + File.separator + ARCHIVO_DATOS;

    public GestorEnvios() {
        listaEnvios = new ArrayList<>();
        cargarDatos();
    }

    public void agregarEnvio(Envio envio) {
        listaEnvios.add(envio);
        guardarDatos();
    }

    public void eliminarEnvio(int indice) {
        if (indice >= 0 && indice < listaEnvios.size()) {
            listaEnvios.remove(indice);
            guardarDatos();
        }
    }

    public List<Envio> getEnvios() {
        return listaEnvios;
    }

    public void limpiarEnvios() {
        listaEnvios.clear();
        guardarDatos();
    }

    public void guardarDatos() {
        try {
            Files.createDirectories(Paths.get(CARPETA_DATOS));
        } catch (IOException e) {
            System.err.println("Error al crear la carpeta de datos: " + e.getMessage());
            return;
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(RUTA_DATOS))) {
            for (Envio envio : listaEnvios) {
                String linea = envio.getTipo() + "," + envio.getCodigo() + "," +
                               envio.getCliente() + "," + envio.getPeso() + "," +
                               envio.getDistancia();
                writer.write(linea);
                writer.newLine();
            }
            System.out.println("Datos guardados en: " + RUTA_DATOS);
        } catch (IOException e) {
            System.err.println("Error al guardar datos: " + e.getMessage());
        }
    }

    public void cargarDatos() {
        File archivo = new File(RUTA_DATOS);
        if (!archivo.exists()) {
            System.out.println("El archivo de datos no existe. Se creará uno nuevo al guardar.");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(archivo))) {
            String linea;
            listaEnvios.clear();
            while ((linea = reader.readLine()) != null) {
                String[] datos = linea.split(",");
                if (datos.length == 5) {
                    int codigo = Integer.parseInt(datos[1]);
                    String cliente = datos[2];
                    double peso = Double.parseDouble(datos[3]);
                    double distancia = Double.parseDouble(datos[4]);

                    Envio envio;
                    switch (datos[0]) {
                        case "Terrestre":
                            envio = new Terrestre(codigo, cliente, peso, distancia);
                            break;
                        case "Aéreo":
                            envio = new Aereo(codigo, cliente, peso, distancia);
                            break;
                        case "Maritimo":
                            envio = new Maritimo(codigo, cliente, peso, distancia);
                            break;
                        default:
                            continue;
                    }
                    listaEnvios.add(envio);
                }
            }
            System.out.println("Datos cargados desde: " + RUTA_DATOS);
        } catch (IOException | NumberFormatException e) {
            System.err.println("Error al cargar datos: " + e.getMessage());
        }
    }
}