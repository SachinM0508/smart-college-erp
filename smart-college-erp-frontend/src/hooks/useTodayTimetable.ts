import { useState, useEffect } from 'react'

import { useQuery } from '@tanstack/react-query'

import { getTimetableByDay } from '../api/dashboardService'


function getToday() {

    return new Intl.DateTimeFormat('en-US', {

        weekday: 'long',

        timeZone: 'Asia/Kolkata'

    }).format(new Date()).toUpperCase()

}


export function useTodayTimetable(
    academicYearId: number | null
) {

    const [day, setDay] = useState(getToday)

    useEffect(() => {

        const interval = window.setInterval(() => {

            setDay(getToday())

        }, 30_000)

        return () => window.clearInterval(interval)

    }, [])


    const query = useQuery({

        queryKey: [
            'admin',
            'dashboard',
            'timetable',
            academicYearId,
            day
        ],

        queryFn: ({ signal }) =>
            getTimetableByDay(day, signal),

        enabled: academicYearId !== null,

        staleTime: 30_000,

        refetchInterval: 60_000,

        refetchOnWindowFocus: true,

        retry: false

    })


    const entries = (query.data ?? [])

        .filter(entry =>
            entry.academicYearId === academicYearId
        )

        .sort((a, b) =>
            a.startTime.localeCompare(b.startTime)
        )

    return {

        ...query,

        day,

        entries: entries.slice(0, 3),

        totalClasses: entries.length

    }

}