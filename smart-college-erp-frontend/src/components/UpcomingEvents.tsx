
import {
    CalendarDays,
    MapPin,
    RefreshCw
} from 'lucide-react'

import { useUpcomingEvents } from '../hooks/useUpcomingEvents'


function UpcomingEvents() {

    const {
        events,
        isPending,
        isError,
        isFetching,
        refetch
    } = useUpcomingEvents()


    if (isPending) {

        return (

            <div className="flex min-h-44
                            items-center justify-center
                            gap-2 text-xs text-slate-400">

                <RefreshCw
                    size={17}
                    className="animate-spin"
                />

                Loading events...

            </div>

        )

    }


    if (isError) {

        return (

            <div className="flex min-h-44
                            flex-col items-center
                            justify-center gap-3">

                <p className="text-xs text-red-400">

                    Unable to load events

                </p>

                <button
                    onClick={() => refetch()}
                    disabled={isFetching}
                    className="rounded-lg bg-white/10
                               px-3 py-2 text-xs
                               hover:bg-white/20
                               disabled:opacity-50"
                >

                    Retry

                </button>

            </div>

        )

    }


    if (events.length === 0) {

        return (

            <div className="flex min-h-44
                            flex-col items-center
                            justify-center gap-3
                            text-center">

                <CalendarDays
                    size={38}
                    className="text-slate-500"
                />

                <p className="text-xs text-slate-400">

                    No upcoming events

                </p>

            </div>

        )

    }


    return (

        <div className="space-y-3">

            {events.map(event => {

                const date = new Date(
                    `${event.startDateTime}+05:30`
                )

                const day = date.toLocaleDateString(
                    'en-IN',
                    {
                        day: '2-digit',
                        timeZone: 'Asia/Kolkata'
                    }
                )

                const month = date.toLocaleDateString(
                    'en-IN',
                    {
                        month: 'short',
                        timeZone: 'Asia/Kolkata'
                    }
                )

                const time = date.toLocaleTimeString(
                    'en-IN',
                    {
                        hour: 'numeric',
                        minute: '2-digit',
                        hour12: true,
                        timeZone: 'Asia/Kolkata'
                    }
                )

                return (

                    <div
                        key={event.id}
                        className="flex items-center
                                   gap-3 rounded-lg
                                   border border-white/5
                                   bg-white/[0.03] p-3"
                    >

                        <div className="flex h-12 w-12
                                        shrink-0 flex-col
                                        items-center
                                        justify-center
                                        rounded-lg
                                        bg-blue-500/15">

                            <p className="text-lg
                                          font-bold
                                          text-blue-300">

                                {day}

                            </p>

                            <p className="text-[10px]
                                          uppercase
                                          text-blue-400">

                                {month}

                            </p>

                        </div>


                        <div className="min-w-0 flex-1">

                            <p className="truncate
                                          text-xs font-semibold
                                          text-white"
                               title={event.eventName}>

                                {event.eventName}

                            </p>

                            <p className="mt-1 text-[11px]
                                          text-slate-400">

                                {time}

                            </p>

                            <div className="mt-1 flex
                                            items-center
                                            gap-1">

                                <MapPin
                                    size={11}
                                    className="shrink-0
                                               text-slate-500"
                                />

                                <p className="truncate
                                              text-[10px]
                                              text-slate-400">

                                    {event.venue || 'Venue not specified'}

                                </p>

                            </div>

                        </div>

                    </div>

                )

            })}

        </div>

    )

}

export default UpcomingEvents
