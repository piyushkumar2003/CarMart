package com.carmart;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CarService {

    private final CarRepository carRepository;
    private static final double FIVE_LAKHS = 500_000.0;

    public CarService(CarRepository carRepository) {
        this.carRepository = carRepository;
        seedDataIfEmpty(); //  Only inserts if DB is empty
    }

    public List<Car> getAllCars() {
        return carRepository.findAll(); //  Always fetch live data
    }

    public List<String> getAllBrands() {
        return carRepository.findDistinctBrands(); //  Unique brands from DB
    }

    public List<Car> getCarsByBrand(String brand) {
        return carRepository.findByBrandIgnoreCase(brand); //  Dynamic fetch
    }

    /**
     * If lessThanFive = true => price <= 500000
     * else => price > 500000
     */
    public List<Car> getCarsByPriceRange(boolean lessThanFive) {
        if (lessThanFive) {
            return carRepository.findByPriceLessThanEqual(FIVE_LAKHS);
        } else {
            return carRepository.findByPriceGreaterThan(FIVE_LAKHS);
        }
    }

    public Car saveCar(Car car) {
        return carRepository.save(car); //  Works for add & update (if id exists)
    }

    public Optional<Car> getCarById(Long id) {
        return carRepository.findById(id);
    }

    public void deleteCar(Long id) {
        carRepository.deleteById(id);
    }

    //  Seeds only once if database is empty
    private void seedDataIfEmpty() {
        if (carRepository.count() == 0) {
            carRepository.save(new Car("Hyundai", "i10", 2019, 10000, 300000.0, "Petrol"));
            carRepository.save(new Car("Hyundai", "i20", 2018, 20000, 200000.0, "Diesel"));
            carRepository.save(new Car("Hyundai", "Verna", 2019, 15000, 250000.0, "Petrol"));
            carRepository.save(new Car("Tata", "Bolt", 2019, 15000, 250000.0, "Petrol"));
            carRepository.save(new Car("Maruti Suzuki", "Ciaz", 2019, 5000, 600000.0, "Petrol"));
            carRepository.save(new Car("Honda", "Jazz", 2018, 20000, 200000.0, "Diesel"));
            carRepository.save(new Car("Honda", "City", 2019, 15000, 300000.0, "Petrol"));
            carRepository.save(new Car("Maruti Suzuki", "Ertiga", 2018, 10000, 550000.0, "Petrol"));
            carRepository.save(new Car("Tata", "Nexon", 2019, 5000, 600000.0, "Petrol"));
        }
    }
}
