
import { useState, useEffect } from 'react'

import {
    CalendarDays,
    Clock,
    Sun,
    Moon,
    Cloud,
    CloudSun,
    CloudRain,
    CloudLightning,
    CloudFog,
    CloudSnow
} from 'lucide-react'

import { getWeather } from '../api/weatherService'
import type { WeatherData } from '../api/weatherService'
import { getWeatherDescription } from '../utils/weatherUtils'

function CampusInfo() {

    const [now, setNow] = useState(new Date())

    const [weather, setWeather] =
        useState<WeatherData | null>(null)

    const [weatherError, setWeatherError] =
        useState(false)

    // Live clock

    useEffect(() => {

        const timer = window.setInterval(() => {
            setNow(new Date())
        }, 1000)

        return () => window.clearInterval(timer)

    }, [])

    // Weather refresh every 15 minutes

    useEffect(() => {

        let active = true

        const loadWeather = async () => {

            try {

                const data = await getWeather()

                if (active) {
                    setWeather(data)
                    setWeatherError(false)
                }

            } catch {

                if (active) {
                    setWeather(null)
                    setWeatherError(true)
                }

            }
        }

        void loadWeather()

        const timer = window.setInterval(
            loadWeather,
            15 * 60 * 1000
        )

        return () => {
            active = false
            window.clearInterval(timer)
        }

    }, [])

    const date = now.toLocaleDateString('en-IN', {
        day: 'numeric',
        month: 'short',
        year: 'numeric',
        timeZone: 'Asia/Kolkata'
    })

    const day = now.toLocaleDateString('en-IN', {
        weekday: 'long',
        timeZone: 'Asia/Kolkata'
    })

    const time = now.toLocaleTimeString('en-IN', {
        hour: '2-digit',
        minute: '2-digit',
        hour12: true,
        timeZone: 'Asia/Kolkata'
    })

    const getWeatherIcon = () => {

        if (!weather) return Cloud

        const code = weather.weatherCode

        if (code === 0 || code === 1) {
            return weather.isDay ? Sun : Moon
        }

        if (code === 2) return CloudSun

        if (code === 3) return Cloud

        if ([45, 48].includes(code)) {
            return CloudFog
        }

        if ([95, 96, 99].includes(code)) {
            return CloudLightning
        }

        if ([71, 73, 75, 77, 85, 86].includes(code)) {
            return CloudSnow
        }

        return CloudRain
    }

    const WeatherIcon = getWeatherIcon()

    const cardClass =
        'flex items-center gap-3 rounded-xl ' +
        'border border-white/15 bg-[#102330]/70 ' +
        'px-4 py-4 backdrop-blur-xl'

    return (

        <div className="grid grid-cols-1 gap-3
                        sm:grid-cols-3">

            {/* Date */}

            <div className={cardClass}>

                <CalendarDays
                    size={27}
                    className="shrink-0 text-indigo-300"
                />

                <div>

                    <p className="text-sm font-semibold
                                  text-white">
                        {date}
                    </p>

                    <p className="mt-1 text-xs
                                  text-slate-300">
                        {day}
                    </p>

                </div>

            </div>

            {/* Time */}

            <div className={cardClass}>

                <Clock
                    size={27}
                    className="shrink-0 text-blue-300"
                />

                <div>

                    <p className="text-sm font-semibold
                                  text-white">
                        {time}
                    </p>

                    <p className="mt-1 text-xs
                                  text-slate-300">
                        Current Time · IST
                    </p>

                </div>

            </div>

            {/* Weather */}

            <div className={cardClass}>

                <WeatherIcon
                    size={30}
                    className="shrink-0 text-amber-300"
                />

                <div>

                    <p className="text-sm font-semibold
                                  text-white">

                        {weather
                            ? `${weather.temperature}°C`
                            : '—'}

                    </p>

                    <p className="mt-1 text-xs
                                  text-slate-300">

                        {weather
                            ? getWeatherDescription(
                                weather.weatherCode
                            )
                            : weatherError
                                ? 'Weather unavailable'
                                : 'Loading weather...'}

                    </p>

                    <p className="mt-1 text-xs
                                  text-slate-400">
                        Bagalkot
                    </p>

                </div>

            </div>

        </div>

    )
}

export default CampusInfo
