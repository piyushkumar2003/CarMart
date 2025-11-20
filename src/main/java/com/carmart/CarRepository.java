package com.carmart;

import com.carmart.Car;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CarRepository extends JpaRepository<Car, Long> {

    List<Car> findByBrandIgnoreCase(String brand);

    List<Car> findByPriceLessThanEqual(Double price);

    List<Car> findByPriceGreaterThan(Double price);

    @Query("select distinct c.brand from Car c order by c.brand")
    List<String> findDistinctBrands();
}
