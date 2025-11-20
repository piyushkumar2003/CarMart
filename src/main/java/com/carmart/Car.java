package com.carmart;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "cars")
public class Car {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Brand is required")
    private String brand;

    @NotBlank(message = "Model is required")
    private String model;

    @Min(value = 1900, message = "Year must be valid")
    private int manufacturingyear;

    @Min(value = 0, message = "No. of Kms must be >= 0")
    private int noOfKms;

    @NotNull(message = "Price is required")
    @Min(value = 1, message = "Price must be positive")
    private Double price;

    @NotBlank(message = "Fuel type is required")
    private String fuel;

    public Car() {}

    // Constructor without id (useful when creating new entities)
    public Car(String brand, String model, int year, int noOfKms, Double price, String fuel) {
        this.brand = brand;
        this.model = model;
        this.manufacturingyear = year;
        this.noOfKms = noOfKms;
        this.price = price;
        this.fuel = fuel;
    }

    // Full constructor (including id) - useful for hardcoded data or tests
    public Car(Long id, String brand, String model, int year, int noOfKms, Double price, String fuel) {
        this.id = id;
        this.brand = brand;
        this.model = model;
        this.manufacturingyear = year;
        this.noOfKms = noOfKms;
        this.price = price;
        this.fuel = fuel;
    }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public int getYear() { return manufacturingyear; }
    public void setYear(int year) { this.manufacturingyear = year; }

    public int getNoOfKms() { return noOfKms; }
    public void setNoOfKms(int noOfKms) { this.noOfKms = noOfKms; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public String getFuel() { return fuel; }
    public void setFuel(String fuel) { this.fuel = fuel; }

    @Override
    public String toString() {
        return "Car{" +
                "id=" + id +
                ", brand='" + brand + '\'' +
                ", model='" + model + '\'' +
                ", year=" + manufacturingyear +
                ", noOfKms=" + noOfKms +
                ", price=" + price +
                ", fuel='" + fuel + '\'' +
                '}';
    }
}
