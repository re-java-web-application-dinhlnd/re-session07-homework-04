package com.re.bai4.repository;

import com.re.bai4.model.Food;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class FoodRepository {
    private final List<Food> foods;

    public FoodRepository() {
        this.foods = new ArrayList<>();
    }

    public List<Food> findAllFoods(){
        return foods;
    }

    public Food findFoodById(int targetId){
        return foods.stream()
                .filter(food -> food.getId() == targetId)
                .findFirst()
                .orElse(null);
    }

    public void addFood(Food food) {
        food.setId(foods.size() + 1);
        foods.add(food);
    }
}
