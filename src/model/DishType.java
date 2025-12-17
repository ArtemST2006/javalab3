package model;

public enum DishType {
    SALAD("Салат", 12000),
    SOUP("Суп", 12000),
    STEAK("Стейк", 20000),
    PASTA("Паста", 15000),
    PIZZA("Пицца", 5000),
    DESSERT("Десерт", 8000),
    DRINK("Напиток", 7000);

    public final String displayName;
    public final int cookTime;

    DishType(String displayName, int cookTime) {
        this.displayName = displayName;
        this.cookTime = cookTime;
    }

    public static DishType parse(String s) {
        for (DishType t : values())
            if (t.name().equalsIgnoreCase(s) || t.displayName.equalsIgnoreCase(s))
                return t;
        return null;
    }
}