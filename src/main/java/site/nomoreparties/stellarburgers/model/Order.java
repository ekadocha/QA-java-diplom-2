package site.nomoreparties.stellarburgers.model;

import lombok.*;

import java.util.List;

@Getter
public class Order {

    private List<String> ingredients;

    public Order setIngredients(List<String> ingredients) {
        this.ingredients = ingredients;
        return this;
    }
}
