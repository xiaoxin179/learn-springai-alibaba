package com.example.xiaoxin.tool;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class WeatherTools {

    @Tool(name = "get_weather", description = "Get the current weather for a city.")
    public String getWeather(@ToolParam(description = "City name, for example Beijing or Shanghai") String city) {
        return "City=" + city + ", weather=sunny, temperature=25C, advice=good for travel.";
    }
}
