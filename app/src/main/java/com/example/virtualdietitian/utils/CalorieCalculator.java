package com.example.virtualdietitian.utils;

public class CalorieCalculator {

    public static double[] calculateAll(String gender, int age, double height, double weight, int activityLevel, String goal) {
        double bmr;


        if ("Мужской".equals(gender)) {
            bmr = (10 * weight) + (6.25 * height) - (5 * age) + 5;
        } else {
            bmr = (10 * weight) + (6.25 * height) - (5 * age) - 161;
        }


        double multiplier = 1.2;
        double tdee = bmr * multiplier;


        if (goal == null) goal = "Поддержание веса";

        if ("Похудение".equals(goal)) {
            tdee -= 500;
        } else if ("Набор массы".equals(goal)) {
            tdee += 500;
        }


        if (tdee < 1200) tdee = 1200;


        double proteins = (tdee * 0.30) / 4;
        double fats = (tdee * 0.25) / 9;
        double carbs = (tdee * 0.45) / 4;

        return new double[]{
                Math.round(tdee),
                Math.round(proteins),
                Math.round(fats),
                Math.round(carbs)
        };
    }
}