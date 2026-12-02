package model;

import java.time.LocalDateTime;

public class Comanda {

    private int id;
    private int clientId;
    private LocalDateTime data;
    private double total;

    public Comanda() {
    }

    public Comanda(int id, int clientId, LocalDateTime data, double total) {
        this.id = id;
        this.clientId = clientId;
        this.data = data;
        this.total = total;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getClientId() {
        return clientId;
    }

    public void setClientId(int clientId) {
        this.clientId = clientId;
    }

    public LocalDateTime getData() {
        return data;
    }

    public void setData(LocalDateTime data) {
        this.data = data;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    @Override
    public String toString() {
        return String.format("#%d client: %d  %s  total: %.2f €", id, clientId, data, total);
    }
}
