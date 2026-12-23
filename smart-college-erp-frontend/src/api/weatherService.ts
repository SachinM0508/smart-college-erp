import axios from 'axios'

export interface WeatherData {
    temperature: number
    weatherCode: number
    isDay: boolean
}

export async function getWeather(): Promise<WeatherData> {

    const response = await axios.get(
        'https://api.open-meteo.com/v1/forecast',
        {
            params: {
                latitude: 16.18,
                longitude: 75.69,
                current: 'temperature_2m,weather_code,is_day',
                timezone: 'Asia/Kolkata'
            },
            timeout: 10000
        }
    )

    const current = response.data.current

    return {
        temperature: Math.round(current.temperature_2m),
        weatherCode: current.weather_code,
        isDay: current.is_day === 1
    }
}