
import {
    Clock,
    RefreshCw,
    MapPin
} from 'lucide-react'

import { useTodayTimetable } from '../hooks/useTodayTimetable'


interface TodayTimetableProps {

    academicYearId: number | null

    summaryLoading: boolean

}


function formatTime(time: string) {

    const [hours, minutes] = time.split(':')

    const hour = Number(hours)

    const period = hour >= 12 ? 'PM' : 'AM'

    return `${hour % 12 || 12}:${minutes} ${period}`

}


function TodayTimetable({

                            academicYearId,

                            summaryLoading

                        }: TodayTimetableProps) {

    const {

        entries,
        totalClasses,
        day,
        isPending,
        isError,
        isFetching,
        refetch

    } = useTodayTimetable(academicYearId)


    if (summaryLoading) {

        return (

            <p className="py-16 text-center
                          text-xs text-slate-400">

                Loading academic year...

            </p>

        )

    }


    if (academicYearId === null) {

        return (

            <p className="py-16 text-center
                          text-xs text-slate-400">

                Active academic year unavailable

            </p>

        )

    }


    if (isPending) {

        return (

            <div className="flex min-h-44
                            items-center justify-center
                            gap-2 text-xs text-slate-400">

                <RefreshCw
                    size={17}
                    className="animate-spin"
                />

                Loading timetable...

            </div>

        )

    }


    if (isError) {

        return (

            <div className="flex min-h-44
                            flex-col items-center
                            justify-center gap-3">

                <p className="text-xs text-red-400">

                    Unable to load timetable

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


    if (entries.length === 0) {

        return (

            <div className="flex min-h-44
                            flex-col items-center
                            justify-center gap-3
                            text-center">

                <Clock
                    size={38}
                    className="text-slate-500"
                />

                <p className="text-xs text-slate-400">

                    No classes scheduled today

                </p>

                <p className="text-[11px]
                              capitalize text-slate-500">

                    {day.toLowerCase()}

                </p>

            </div>

        )

    }


    return (

        <div className="space-y-3">

            <p className="text-[11px]
                          capitalize text-slate-400">

                {day.toLowerCase()} · {totalClasses} classes

            </p>

            {entries.map(entry => (

                <div
                    key={entry.id}
                    className="rounded-lg
                               border-l-2
                               border-violet-400
                               bg-white/[0.03]
                               px-3 py-2"
                >

                    <p className="text-[10px]
                                  font-medium
                                  text-violet-300">

                        {formatTime(entry.startTime)}

                        {' – '}

                        {formatTime(entry.endTime)}

                    </p>

                    <p className="mt-1 truncate
                                  text-xs font-semibold
                                  text-white"
                       title={entry.subjectName}>

                        {entry.subjectName}

                    </p>

                    <p className="mt-1 text-[11px]
                                  text-slate-400">

                        {entry.studentGroupName}

                        {' · '}

                        {entry.sectionName}

                    </p>

                    <p className="mt-1 text-[10px]
                                  text-slate-400">

                        {entry.facultyName}

                    </p>

                    {entry.room && (

                        <div className="mt-1 flex
                                        items-center gap-1">

                            <MapPin
                                size={11}
                                className="text-slate-500"
                            />

                            <p className="text-[10px]
                                          text-slate-400">

                                {entry.room}

                            </p>

                        </div>

                    )}

                </div>

            ))}

            {totalClasses > entries.length && (

                <p className="text-center text-[11px]
                              text-slate-500">

                    +{totalClasses - entries.length} more classes

                </p>

            )}

        </div>

    )

}

export default TodayTimetable
