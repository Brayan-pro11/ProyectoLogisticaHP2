package models;

public class Aereo extends Envio {
    public Aereo(int codigo, String cliente, double peso, double distancia) {
        super(codigo, cliente, peso, distancia);
    }

    @Override
    public double calcularTarifa() {
        return getPeso() * 4000 + getDistancia() * 5000;
    }

    @Override
    public String getTipo() {
        return "Aéreo";
    }
}