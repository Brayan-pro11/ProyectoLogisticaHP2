package models;

public class Maritimo extends Envio {
    public Maritimo(int codigo, String cliente, double peso, double distancia) {
        super(codigo, cliente, peso, distancia);
    }

    @Override
    public double calcularTarifa() {
        return getPeso() * 1000 + getDistancia() * 800;
    }

    @Override
    public String getTipo() {
        return "Maritimo";
    }
}