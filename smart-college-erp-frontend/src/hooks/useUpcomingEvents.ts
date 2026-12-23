import { useQuery } from '@tanstack/react-query'

import { getPublishedEvents } from '../api/dashboardService'


export function useUpcomingEvents() {

    const query = useQuery({

        queryKey: ['admin', 'dashboard', 'events'],

        queryFn: ({ signal }) =>
            getPublishedEvents(signal),

        staleTime: 30_000,

        refetchInterval: 60_000,

        refetchOnWindowFocus: true,

        retry: false

    })

    const now = Date.now()

    const getEventTime = (date: string) =>
        new Date(`${date}+05:30`).getTime()

    const events = (query.data ?? [])

        .filter(event =>
            event.status === 'PUBLISHED' &&
            getEventTime(event.startDateTime) > now
        )

        .sort((a, b) =>
            getEventTime(a.startDateTime) -
            getEventTime(b.startDateTime)
        )

        .slice(0, 3)

    return {
        ...query,
        events
    }

}