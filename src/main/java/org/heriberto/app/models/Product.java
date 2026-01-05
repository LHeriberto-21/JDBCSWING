package org.heriberto.app.models;

public class Product {
    private Long id;
    private String nombre;
    private int price;
    private int quantity;

    public Product() {
    }

    public Product(Long id, String nombre, int price, int quantity) {
        this.id = id;
        this.nombre = nombre;
        this.price = price;
        this.quantity = quantity;
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    @Override
    public String toString() {
        return id + " | " + nombre + " | " + price + " | " + quantity;
    }
}
