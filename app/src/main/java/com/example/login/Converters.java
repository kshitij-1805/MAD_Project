package com.example.login;

import androidx.room.TypeConverter;

import java.util.Arrays;
import java.util.List;

public class Converters {
    @TypeConverter
    public String fromList(List<String> days) {
        return String.join(",", days);
    }

    @TypeConverter
    public List<String> toList(String daysString) {
        return Arrays.asList(daysString.split(","));
    }
}
